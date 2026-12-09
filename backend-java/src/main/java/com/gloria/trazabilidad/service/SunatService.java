package com.gloria.trazabilidad.service;

import com.gloria.trazabilidad.dao.ExpedienteDAO;
import com.gloria.trazabilidad.model.AsignacionDonacion;
import com.gloria.trazabilidad.model.ExpedienteDonacion;
import com.gloria.trazabilidad.model.GuiaRemision;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SunatService {

    private final ExpedienteDAO expedienteDAO;
    private final AuditoriaService auditoriaService;

    public SunatService(ExpedienteDAO expedienteDAO, AuditoriaService auditoriaService) {
        this.expedienteDAO = expedienteDAO;
        this.auditoriaService = auditoriaService;
    }

    public List<ExpedienteDonacion> listarExpedientes() throws SQLException {
        return expedienteDAO.listarExpedientes();
    }

    public ExpedienteDonacion generarExpedienteLey30498(
        UUID idAsignacion,
        GuiaRemision datosGuia,
        UUID usuarioId,
        String ipOrigen
    ) throws Exception {
        AsignacionDonacion asig = expedienteDAO.buscarAsignacionPorId(idAsignacion)
            .orElseThrow(() -> new IllegalArgumentException("Asignacion de donacion no encontrada"));

        double valorTotal = Math.round(asig.getCantidadCajasAsignadas() * asig.getCostoUnitarioProduccion() * 100.0) / 100.0;
        String sufijo = idAsignacion.toString().substring(0, 6).toUpperCase();
        String nroActa = "ACTA-L30498-" + LocalDate.now().getYear() + "-" + sufijo;
        String nroGuia = "T001-" + String.format("%06d", Math.abs(idAsignacion.hashCode() % 999999));

        String rawHash = "20100190797|" + nroActa + "|" + nroGuia + "|" + valorTotal + "|" + asig.getRucEntidad();
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String hashSunat = HexFormat.of().formatHex(digest.digest(rawHash.getBytes(StandardCharsets.UTF_8)));

        String qrFiscal = String.format(
            "20100190797|09|T001|%s|%.2f|%s|6|%s|%s|",
            nroGuia.substring(5),
            valorTotal,
            LocalDate.now(),
            asig.getRucEntidad(),
            hashSunat.substring(0, 16)
        );

        ExpedienteDonacion exp = new ExpedienteDonacion();
        exp.setIdAsignacion(idAsignacion);
        exp.setNroActaDonacion(nroActa);
        exp.setValorTotalCosto(valorTotal);
        exp.setHashCertificadoSunat(hashSunat);
        exp.setCodigoQrFiscal(qrFiscal);

        datosGuia.setNroGuiaRemitente(nroGuia);
        datosGuia.setTicketSunatCdr("CDR-SUNAT-OK-" + sufijo);

        UUID idExpediente = expedienteDAO.generarExpedienteYGuia(exp, datosGuia);
        exp.setIdExpediente(idExpediente);
        exp.setEstadoExpediente("TIMBRADO_SUNAT");
        exp.setNroGuiaRemitente(nroGuia);
        exp.setTicketSunatCdr(datosGuia.getTicketSunatCdr());

        auditoriaService.registrar(
            "expediente_donacion",
            "INSERT",
            idExpediente,
            usuarioId,
            ipOrigen,
            Map.of("estado_asignacion", "RESERVADO"),
            Map.of(
                "nro_acta", nroActa,
                "nro_guia", nroGuia,
                "valor_total_costo", valorTotal,
                "estado_expediente", "TIMBRADO_SUNAT"
            )
        );

        return exp;
    }
}
