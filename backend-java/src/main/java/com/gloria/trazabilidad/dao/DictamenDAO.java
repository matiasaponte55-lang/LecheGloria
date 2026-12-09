package com.gloria.trazabilidad.dao;

import com.gloria.trazabilidad.config.ConexionSupabase;
import com.gloria.trazabilidad.model.DictamenCalidad;
import com.gloria.trazabilidad.model.SolicitudInspeccion;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DictamenDAO {

    public List<SolicitudInspeccion> listarSolicitudesInspeccion() throws SQLException {
        List<SolicitudInspeccion> lista = new ArrayList<>();
        String sql = "SELECT s.id_solicitud, s.id_lote, s.fecha_solicitud, s.prioridad, " +
                     "       s.estado_solicitud, s.motivo_retencion, " +
                     "       l.codigo_lote, l.pallet_nro, l.ubicacion_rack, l.cantidad_cajas_actual, l.fecha_vencimiento, " +
                     "       p.nombre_comercial, p.linea_lactea " +
                     "FROM solicitud_inspeccion s " +
                     "INNER JOIN lote_producto l ON s.id_lote = l.id_lote " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "ORDER BY CASE s.estado_solicitud WHEN 'PENDIENTE' THEN 1 WHEN 'EN_ANALISIS' THEN 2 ELSE 3 END, " +
                     "         s.fecha_solicitud DESC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SolicitudInspeccion s = new SolicitudInspeccion();
                s.setIdSolicitud(UUID.fromString(rs.getString("id_solicitud")));
                s.setIdLote(UUID.fromString(rs.getString("id_lote")));
                s.setFechaSolicitud(rs.getObject("fecha_solicitud", OffsetDateTime.class));
                s.setPrioridad(rs.getString("prioridad"));
                s.setEstadoSolicitud(rs.getString("estado_solicitud"));
                s.setMotivoRetencion(rs.getString("motivo_retencion"));
                s.setCodigoLote(rs.getString("codigo_lote"));
                s.setPalletNro(rs.getString("pallet_nro"));
                s.setUbicacionRack(rs.getString("ubicacion_rack"));
                s.setCantidadCajasActual(rs.getInt("cantidad_cajas_actual"));
                Date fVenc = rs.getDate("fecha_vencimiento");
                if (fVenc != null) s.setFechaVencimiento(fVenc.toLocalDate());
                s.setNombreProducto(rs.getString("nombre_comercial"));
                s.setLineaLactea(rs.getString("linea_lactea"));
                lista.add(s);
            }
        }
        return lista;
    }

    public Optional<SolicitudInspeccion> buscarSolicitudPorId(UUID idSolicitud) throws SQLException {
        String sql = "SELECT s.id_solicitud, s.id_lote, s.fecha_solicitud, s.prioridad, " +
                     "       s.estado_solicitud, s.motivo_retencion, " +
                     "       l.codigo_lote, l.pallet_nro, l.ubicacion_rack, l.cantidad_cajas_actual, l.fecha_vencimiento, " +
                     "       p.nombre_comercial, p.linea_lactea " +
                     "FROM solicitud_inspeccion s " +
                     "INNER JOIN lote_producto l ON s.id_lote = l.id_lote " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "WHERE s.id_solicitud = ?";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, idSolicitud);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SolicitudInspeccion s = new SolicitudInspeccion();
                    s.setIdSolicitud(UUID.fromString(rs.getString("id_solicitud")));
                    s.setIdLote(UUID.fromString(rs.getString("id_lote")));
                    s.setFechaSolicitud(rs.getObject("fecha_solicitud", OffsetDateTime.class));
                    s.setPrioridad(rs.getString("prioridad"));
                    s.setEstadoSolicitud(rs.getString("estado_solicitud"));
                    s.setMotivoRetencion(rs.getString("motivo_retencion"));
                    s.setCodigoLote(rs.getString("codigo_lote"));
                    s.setPalletNro(rs.getString("pallet_nro"));
                    s.setUbicacionRack(rs.getString("ubicacion_rack"));
                    s.setCantidadCajasActual(rs.getInt("cantidad_cajas_actual"));
                    Date fVenc = rs.getDate("fecha_vencimiento");
                    if (fVenc != null) s.setFechaVencimiento(fVenc.toLocalDate());
                    s.setNombreProducto(rs.getString("nombre_comercial"));
                    s.setLineaLactea(rs.getString("linea_lactea"));
                    return Optional.of(s);
                }
            }
        }
        return Optional.empty();
    }

    public List<DictamenCalidad> listarDictamenes() throws SQLException {
        List<DictamenCalidad> lista = new ArrayList<>();
        String sql = "SELECT d.id_dictamen, d.id_solicitud, d.analista_id, d.fecha_dictamen, " +
                     "       d.acidez_dornic, d.valor_ph, d.recuento_petrifilm, " +
                     "       d.hermeticidad_conforme, d.aspecto_organoleptico_conforme, " +
                     "       d.resultado_aptitud, d.token_firma_digital, d.observaciones, " +
                     "       l.codigo_lote, p.nombre_comercial " +
                     "FROM dictamen_calidad d " +
                     "INNER JOIN solicitud_inspeccion s ON d.id_solicitud = s.id_solicitud " +
                     "INNER JOIN lote_producto l ON s.id_lote = l.id_lote " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "ORDER BY d.fecha_dictamen DESC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DictamenCalidad d = new DictamenCalidad();
                d.setIdDictamen(UUID.fromString(rs.getString("id_dictamen")));
                d.setIdSolicitud(UUID.fromString(rs.getString("id_solicitud")));
                d.setAnalistaId(UUID.fromString(rs.getString("analista_id")));
                d.setFechaDictamen(rs.getObject("fecha_dictamen", OffsetDateTime.class));
                d.setAcidezDornic(rs.getDouble("acidez_dornic"));
                d.setValorPh(rs.getDouble("valor_ph"));
                d.setRecuentoPetrifilm(rs.getInt("recuento_petrifilm"));
                d.setHermeticidadConforme(rs.getBoolean("hermeticidad_conforme"));
                d.setAspectoOrganolepticoConforme(rs.getBoolean("aspecto_organoleptico_conforme"));
                d.setResultadoAptitud(rs.getString("resultado_aptitud"));
                d.setTokenFirmaDigital(rs.getString("token_firma_digital"));
                d.setObservaciones(rs.getString("observaciones"));
                d.setCodigoLote(rs.getString("codigo_lote"));
                d.setNombreProducto(rs.getString("nombre_comercial"));
                lista.add(d);
            }
        }
        return lista;
    }

    public UUID registrarDictamen(DictamenCalidad dictamen, UUID idLote) throws SQLException {
        UUID idDictamen = UUID.randomUUID();
        String insertSql = "INSERT INTO dictamen_calidad " +
                           "(id_dictamen, id_solicitud, analista_id, acidez_dornic, valor_ph, recuento_petrifilm, " +
                           " hermeticidad_conforme, aspecto_organoleptico_conforme, resultado_aptitud, token_firma_digital, observaciones) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String updateSolicitudSql = "UPDATE solicitud_inspeccion SET estado_solicitud = 'DICTAMINADO' WHERE id_solicitud = ?";
        String nuevoEstadoLote = "APTO_PARA_DONACION".equals(dictamen.getResultadoAptitud())
                ? "APTO_DONACION"
                : "MERMA_DESTRUCCION";
        String updateLoteSql = "UPDATE lote_producto SET estado_lote = ?, actualizado_en = timezone('utc'::text, now()) WHERE id_lote = ?";

        try (Connection conn = ConexionSupabase.getConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setObject(1, idDictamen);
                    ps.setObject(2, dictamen.getIdSolicitud());
                    ps.setObject(3, dictamen.getAnalistaId());
                    ps.setDouble(4, dictamen.getAcidezDornic());
                    ps.setDouble(5, dictamen.getValorPh());
                    ps.setInt(6, dictamen.getRecuentoPetrifilm());
                    ps.setBoolean(7, dictamen.isHermeticidadConforme());
                    ps.setBoolean(8, dictamen.isAspectoOrganolepticoConforme());
                    ps.setString(9, dictamen.getResultadoAptitud());
                    ps.setString(10, dictamen.getTokenFirmaDigital());
                    ps.setString(11, dictamen.getObservaciones());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSolicitudSql)) {
                    ps.setObject(1, dictamen.getIdSolicitud());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(updateLoteSql)) {
                    ps.setString(1, nuevoEstadoLote);
                    ps.setObject(2, idLote);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return idDictamen;
    }
}
