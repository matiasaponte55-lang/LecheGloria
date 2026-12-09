package com.gloria.trazabilidad.service;

import com.gloria.trazabilidad.dao.EntidadBeneficaDAO;
import com.gloria.trazabilidad.dao.ExpedienteDAO;
import com.gloria.trazabilidad.dao.LoteDAO;
import com.gloria.trazabilidad.model.AsignacionDonacion;
import com.gloria.trazabilidad.model.EntidadBenefica;
import com.gloria.trazabilidad.model.LoteProducto;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MatchingService {

    public record MatchSugerencia(
        EntidadBenefica entidad,
        int puntajeCompatibilidad,
        String tipoAlmacenamientoRequerido,
        int capacidadDisponible,
        String motivoSugerencia
    ) {}

    private final LoteDAO loteDAO;
    private final EntidadBeneficaDAO entidadDAO;
    private final ExpedienteDAO expedienteDAO;
    private final AuditoriaService auditoriaService;

    public MatchingService(
        LoteDAO loteDAO,
        EntidadBeneficaDAO entidadDAO,
        ExpedienteDAO expedienteDAO,
        AuditoriaService auditoriaService
    ) {
        this.loteDAO = loteDAO;
        this.entidadDAO = entidadDAO;
        this.expedienteDAO = expedienteDAO;
        this.auditoriaService = auditoriaService;
    }

    public List<LoteProducto> listarLotesAptos() throws SQLException {
        List<LoteProducto> lotes = loteDAO.listarLotesAptosDonacion();
        LocalDate hoy = LocalDate.now();
        for (LoteProducto l : lotes) {
            if (l.getFechaVencimiento() != null) {
                l.setDiasRestantes(ChronoUnit.DAYS.between(hoy, l.getFechaVencimiento()));
                l.setColorSemaforo("ROJO");
            }
        }
        return lotes;
    }

    public List<EntidadBenefica> listarEntidadesAcreditadas() throws SQLException {
        return entidadDAO.listarEntidadesAcreditadas();
    }

    public List<MatchSugerencia> sugerirEntidadesParaLote(UUID idLote) throws SQLException {
        LoteProducto lote = loteDAO.buscarPorId(idLote)
            .orElseThrow(() -> new IllegalArgumentException("Lote no encontrado"));
        List<EntidadBenefica> entidades = entidadDAO.listarEntidadesAcreditadas();

        boolean requiereFrio = "YOGUR".equalsIgnoreCase(lote.getLineaLactea())
            || "QUESOS".equalsIgnoreCase(lote.getLineaLactea());
        String tipo = requiereFrio ? "CADENA_FRIO" : "ALMACEN_SECO";

        return entidades.stream().map(e -> {
            int cap = requiereFrio ? e.getCapacidadAlmacenFrioCajas() : e.getCapacidadAlmacenSecoCajas();
            int score = 40;
            if (cap >= lote.getCantidadCajasActual()) {
                score += 45;
            } else if (cap > 0) {
                score += 20;
            }
            if (e.getDireccionFiscal() != null && e.getDireccionFiscal().toLowerCase().contains("arequipa")) {
                score += 15;
            }
            String motivo = cap >= lote.getCantidadCajasActual()
                ? String.format("Capacidad suficiente (%d cajas en %s) y cobertura en Arequipa.", cap, tipo)
                : String.format("Capacidad parcial (%d cajas en %s).", cap, tipo);
            return new MatchSugerencia(e, Math.min(100, score), tipo, cap, motivo);
        }).sorted(Comparator.comparingInt(MatchSugerencia::puntajeCompatibilidad).reversed()).toList();
    }

    public UUID asignarDonacion(AsignacionDonacion asignacion, UUID usuarioRscId, String ipOrigen) throws SQLException {
        LoteProducto lote = loteDAO.buscarPorId(asignacion.getIdLote())
            .orElseThrow(() -> new IllegalArgumentException("Lote no encontrado"));
        if (!"APTO_DONACION".equals(lote.getEstadoLote())) {
            throw new IllegalStateException("Solo se pueden asignar lotes con dictamen APTO_DONACION.");
        }
        if (asignacion.getCantidadCajasAsignadas() <= 0 || asignacion.getCantidadCajasAsignadas() > lote.getCantidadCajasActual()) {
            throw new IllegalArgumentException("Cantidad de cajas invalida respecto al stock disponible.");
        }

        asignacion.setUsuarioRscId(usuarioRscId);
        UUID id = expedienteDAO.crearAsignacion(asignacion);
        auditoriaService.registrar(
            "asignacion_donacion",
            "INSERT",
            id,
            usuarioRscId,
            ipOrigen,
            Map.of("estado_lote", "APTO_DONACION"),
            Map.of(
                "estado_lote", "ASIGNADO_DONACION",
                "id_entidad", asignacion.getIdEntidad().toString(),
                "cajas", asignacion.getCantidadCajasAsignadas()
            )
        );
        return id;
    }

    public List<AsignacionDonacion> listarAsignaciones() throws SQLException {
        return expedienteDAO.listarAsignaciones();
    }
}
