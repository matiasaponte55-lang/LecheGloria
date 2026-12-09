package com.gloria.trazabilidad.service;

import com.gloria.trazabilidad.dao.LoteDAO;
import com.gloria.trazabilidad.model.LoteProducto;
import com.gloria.trazabilidad.model.Producto;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Capa de Logica de Negocio: Semaforizacion preventiva diaria y bloqueo en cuarentena.
 * - VERDE: > 60 dias
 * - AMARILLO: 31 a 60 dias
 * - ROJO: <= 30 dias (Bloqueo automatico a BLOQUEADO_CUARENTENA y ticket a laboratorio)
 */
@Service
public class SemaforoService {

    private final LoteDAO loteDAO;
    private final AuditoriaService auditoriaService;

    public SemaforoService(LoteDAO loteDAO, AuditoriaService auditoriaService) {
        this.loteDAO = loteDAO;
        this.auditoriaService = auditoriaService;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void ejecutarSemaforizacionNocturna() {
        try {
            procesarSemaforizacionInventario(null, "CRON_00_00");
        } catch (SQLException e) {
            System.err.println("[CRON SEMAFORO ERROR] " + e.getMessage());
        }
    }

    public List<LoteProducto> listarInventarioConSemaforo() throws SQLException {
        List<LoteProducto> lotes = loteDAO.listarLotesActivos();
        LocalDate hoy = LocalDate.now();
        for (LoteProducto lote : lotes) {
            aplicarCalculoSemaforo(lote, hoy);
        }
        return lotes;
    }

    public List<LoteProducto> procesarSemaforizacionInventario(UUID usuarioId, String ipOrigen) throws SQLException {
        List<LoteProducto> lotes = loteDAO.listarLotesActivos();
        LocalDate hoy = LocalDate.now();

        for (LoteProducto lote : lotes) {
            aplicarCalculoSemaforo(lote, hoy);
            if (lote.getCantidadCajasActual() <= 0 || "DESPACHADO".equals(lote.getEstadoLote())) {
                continue;
            }

            String accionSugerida = switch (lote.getColorSemaforo()) {
                case "VERDE" -> "Venta comercial ordinaria";
                case "AMARILLO" -> "Alerta preventiva / Despacho comercial prioritario";
                default -> "Bloqueo automatico y traslado a cuarentena (Inspeccion DIGESA)";
            };

            loteDAO.registrarReporteSemaforizacion(
                lote.getIdLote(),
                lote.getDiasRestantes(),
                lote.getColorSemaforo(),
                accionSugerida
            );

            if ("ROJO".equals(lote.getColorSemaforo()) && "DISPONIBLE_COMERCIAL".equalsIgnoreCase(lote.getEstadoLote())) {
                boolean bloqueado = loteDAO.actualizarEstadoCuarentena(lote.getIdLote(), "BLOQUEADO_CUARENTENA");
                if (bloqueado) {
                    lote.setEstadoLote("BLOQUEADO_CUARENTENA");
                    String motivo = String.format(
                        "Alerta Preventiva Semaforo Rojo: Quedan %d dias de vida util.",
                        lote.getDiasRestantes()
                    );
                    loteDAO.registrarSolicitudInspeccion(lote.getIdLote(), motivo);
                    auditoriaService.registrar(
                        "lote_producto",
                        "UPDATE",
                        lote.getIdLote(),
                        usuarioId,
                        ipOrigen,
                        Map.of("estado_lote", "DISPONIBLE_COMERCIAL"),
                        Map.of("estado_lote", "BLOQUEADO_CUARENTENA", "dias_restantes", lote.getDiasRestantes())
                    );
                }
            }
        }
        return lotes;
    }

    public boolean enviarACuarentenaManual(UUID idLote, String motivo, UUID usuarioId, String ipOrigen) throws SQLException {
        var opt = loteDAO.buscarPorId(idLote);
        if (opt.isEmpty()) return false;
        LoteProducto lote = opt.get();
        String estadoAnterior = lote.getEstadoLote();
        boolean ok = loteDAO.actualizarEstadoLote(idLote, "BLOQUEADO_CUARENTENA");
        if (ok) {
            String msg = (motivo == null || motivo.isBlank())
                ? "Envio manual a cuarentena preventiva desde Almacen."
                : motivo;
            loteDAO.registrarSolicitudInspeccion(idLote, msg);
            auditoriaService.registrar(
                "lote_producto",
                "UPDATE",
                idLote,
                usuarioId,
                ipOrigen,
                Map.of("estado_lote", estadoAnterior),
                Map.of("estado_lote", "BLOQUEADO_CUARENTENA", "motivo", msg)
            );
        }
        return ok;
    }

    public List<Producto> listarProductos() throws SQLException {
        return loteDAO.listarProductos();
    }

    public UUID registrarNuevoLote(LoteProducto lote, UUID usuarioId, String ipOrigen) throws SQLException {
        UUID id = loteDAO.crearLote(lote);
        auditoriaService.registrar(
            "lote_producto",
            "INSERT",
            id,
            usuarioId,
            ipOrigen,
            null,
            Map.of("codigo_lote", lote.getCodigoLote(), "cajas", lote.getCantidadCajasInicial(), "pallet", lote.getPalletNro())
        );
        return id;
    }

    private void aplicarCalculoSemaforo(LoteProducto lote, LocalDate hoy) {
        if (lote.getFechaVencimiento() == null) {
            lote.setColorSemaforo("ROJO");
            lote.setDiasRestantes(0);
            return;
        }
        long dias = ChronoUnit.DAYS.between(hoy, lote.getFechaVencimiento());
        lote.setDiasRestantes(dias);
        if (dias > 60) {
            lote.setColorSemaforo("VERDE");
        } else if (dias >= 31) {
            lote.setColorSemaforo("AMARILLO");
        } else {
            lote.setColorSemaforo("ROJO");
        }
    }
}
