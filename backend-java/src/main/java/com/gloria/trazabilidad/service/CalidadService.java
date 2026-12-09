package com.gloria.trazabilidad.service;

import com.gloria.trazabilidad.dao.DictamenDAO;
import com.gloria.trazabilidad.model.DictamenCalidad;
import com.gloria.trazabilidad.model.SolicitudInspeccion;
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
public class CalidadService {

    private final DictamenDAO dictamenDAO;
    private final AuditoriaService auditoriaService;

    public CalidadService(DictamenDAO dictamenDAO, AuditoriaService auditoriaService) {
        this.dictamenDAO = dictamenDAO;
        this.auditoriaService = auditoriaService;
    }

    public List<SolicitudInspeccion> listarSolicitudes() throws SQLException {
        return dictamenDAO.listarSolicitudesInspeccion();
    }

    public List<DictamenCalidad> listarDictamenes() throws SQLException {
        return dictamenDAO.listarDictamenes();
    }

    public DictamenCalidad emitirDictamen(DictamenCalidad input, UUID analistaId, String ipOrigen) throws Exception {
        SolicitudInspeccion sol = dictamenDAO.buscarSolicitudPorId(input.getIdSolicitud())
            .orElseThrow(() -> new IllegalArgumentException("Solicitud de inspeccion no encontrada"));

        boolean parametrosEnRango = input.getAcidezDornic() >= 18.00 && input.getAcidezDornic() <= 22.00
            && input.getValorPh() >= 6.50 && input.getValorPh() <= 6.80
            && input.getRecuentoPetrifilm() <= 100
            && input.isHermeticidadConforme()
            && input.isAspectoOrganolepticoConforme();

        if ("APTO_PARA_DONACION".equals(input.getResultadoAptitud()) && !parametrosEnRango) {
            throw new IllegalArgumentException(
                "No se puede dictaminar APTO_PARA_DONACION fuera de rangos DIGESA (Acidez 18-22 °D, pH 6.50-6.80, Petrifilm <= 100 UFC/ml, hermeticidad y aspecto conformes)."
            );
        }

        input.setAnalistaId(analistaId);
        String payloadFirma = sol.getIdLote() + "|" + analistaId + "|" + input.getResultadoAptitud() + "|" + Instant.now();
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String hashFirma = HexFormat.of().formatHex(digest.digest(payloadFirma.getBytes(StandardCharsets.UTF_8)));
        input.setTokenFirmaDigital("SHA256:" + hashFirma);

        UUID idDictamen = dictamenDAO.registrarDictamen(input, sol.getIdLote());
        input.setIdDictamen(idDictamen);

        auditoriaService.registrar(
            "dictamen_calidad",
            "INSERT",
            idDictamen,
            analistaId,
            ipOrigen,
            Map.of("estado_lote", "BLOQUEADO_CUARENTENA"),
            Map.of(
                "resultado_aptitud", input.getResultadoAptitud(),
                "acidez_dornic", input.getAcidezDornic(),
                "valor_ph", input.getValorPh(),
                "petrifilm", input.getRecuentoPetrifilm(),
                "token_firma", input.getTokenFirmaDigital()
            )
        );
        return input;
    }
}
