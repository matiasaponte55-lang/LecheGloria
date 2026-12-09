package com.gloria.trazabilidad.service;

import com.gloria.trazabilidad.dao.ActaDespachoDAO;
import com.gloria.trazabilidad.dao.ExpedienteDAO;
import com.gloria.trazabilidad.model.ActaDespacho;
import com.gloria.trazabilidad.model.ExpedienteDonacion;
import com.gloria.trazabilidad.model.IncidenciaMerma;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DespachoService {

    private final ActaDespachoDAO actaDespachoDAO;
    private final ExpedienteDAO expedienteDAO;
    private final AuditoriaService auditoriaService;

    public DespachoService(
        ActaDespachoDAO actaDespachoDAO,
        ExpedienteDAO expedienteDAO,
        AuditoriaService auditoriaService
    ) {
        this.actaDespachoDAO = actaDespachoDAO;
        this.expedienteDAO = expedienteDAO;
        this.auditoriaService = auditoriaService;
    }

    public List<ExpedienteDonacion> listarDespachosPendientesYCompletados() throws SQLException {
        return expedienteDAO.listarExpedientes();
    }

    public List<ActaDespacho> listarActas() throws SQLException {
        return actaDespachoDAO.listarActasDespacho();
    }

    public UUID confirmarEntregaEnRampa(
        UUID idExpediente,
        String firmaOperadorBase64,
        String firmaTransportistaBase64,
        String firmaReceptorBase64,
        List<IncidenciaMerma> incidencias,
        UUID operadorId,
        String ipOrigen
    ) throws Exception {
        ExpedienteDonacion exp = expedienteDAO.listarExpedientes().stream()
            .filter(e -> e.getIdExpediente().equals(idExpediente))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Expediente no encontrado"));

        if ("CERRADO_CON_FIRMAS".equals(exp.getEstadoExpediente())) {
            throw new IllegalStateException("Este expediente ya fue despachado y cerrado en rampa.");
        }
        if (isBlank(firmaOperadorBase64) || isBlank(firmaTransportistaBase64) || isBlank(firmaReceptorBase64)) {
            throw new IllegalArgumentException("Se requieren las 3 firmas electronicas (Operador, Transportista y Receptor).");
        }

        String raw = idExpediente + "|" + operadorId + "|" + Instant.now() + "|" + exp.getNroActaDonacion();
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        String hashIntegridad = HexFormat.of().formatHex(md.digest(raw.getBytes(StandardCharsets.UTF_8)));

        ActaDespacho acta = new ActaDespacho();
        acta.setIdExpediente(idExpediente);
        acta.setOperadorAlmacenId(operadorId);
        acta.setFirmaOperadorBase64(firmaOperadorBase64);
        acta.setFirmaTransportistaBase64(firmaTransportistaBase64);
        acta.setFirmaReceptorBase64(firmaReceptorBase64);
        acta.setHashIntegridadActa(hashIntegridad);
        acta.setEstadoDespacho((incidencias != null && !incidencias.isEmpty()) ? "OBSERVADO" : "FINALIZADO");

        UUID idActa = actaDespachoDAO.registrarDespachoYDescargo(
            acta,
            exp.getIdAsignacion(),
            exp.getIdLote(),
            exp.getCantidadCajasAsignadas(),
            incidencias
        );

        auditoriaService.registrar(
            "acta_despacho",
            "INSERT",
            idActa,
            operadorId,
            ipOrigen,
            Map.of("estado_expediente", exp.getEstadoExpediente(), "cajas_despachadas", exp.getCantidadCajasAsignadas()),
            Map.of("estado_expediente", "CERRADO_CON_FIRMAS", "hash_integridad", hashIntegridad, "incidencias", incidencias == null ? 0 : incidencias.size())
        );

        return idActa;
    }

    private boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }
}
