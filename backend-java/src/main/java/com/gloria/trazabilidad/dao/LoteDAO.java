package com.gloria.trazabilidad.dao;

import com.gloria.trazabilidad.config.ConexionSupabase;
import com.gloria.trazabilidad.model.LoteProducto;
import com.gloria.trazabilidad.model.Producto;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Patron DAO (Data Access Object): Encapsula el acceso y manipulacion de datos
 * para LoteProducto, Producto y ReporteSemaforizacion en Supabase (PostgreSQL).
 */
@Repository
public class LoteDAO {

    public List<LoteProducto> listarLotesActivos() throws SQLException {
        List<LoteProducto> lista = new ArrayList<>();
        String sql = "SELECT l.id_lote, l.id_producto, l.codigo_lote, l.fecha_fabricacion, " +
                     "       l.fecha_vencimiento, l.cantidad_cajas_inicial, l.cantidad_cajas_actual, " +
                     "       l.pallet_nro, l.ubicacion_rack, l.costo_unitario_produccion, l.estado_lote, " +
                     "       p.nombre_comercial, p.codigo_sku, p.linea_lactea " +
                     "FROM lote_producto l " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "ORDER BY l.fecha_vencimiento ASC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    public List<LoteProducto> listarLotesAptosDonacion() throws SQLException {
        List<LoteProducto> lista = new ArrayList<>();
        String sql = "SELECT l.id_lote, l.id_producto, l.codigo_lote, l.fecha_fabricacion, " +
                     "       l.fecha_vencimiento, l.cantidad_cajas_inicial, l.cantidad_cajas_actual, " +
                     "       l.pallet_nro, l.ubicacion_rack, l.costo_unitario_produccion, l.estado_lote, " +
                     "       p.nombre_comercial, p.codigo_sku, p.linea_lactea " +
                     "FROM lote_producto l " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "WHERE l.estado_lote = 'APTO_DONACION' AND l.cantidad_cajas_actual > 0 " +
                     "ORDER BY l.fecha_vencimiento ASC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    public Optional<LoteProducto> buscarPorId(UUID idLote) throws SQLException {
        String sql = "SELECT l.id_lote, l.id_producto, l.codigo_lote, l.fecha_fabricacion, " +
                     "       l.fecha_vencimiento, l.cantidad_cajas_inicial, l.cantidad_cajas_actual, " +
                     "       l.pallet_nro, l.ubicacion_rack, l.costo_unitario_produccion, l.estado_lote, " +
                     "       p.nombre_comercial, p.codigo_sku, p.linea_lactea " +
                     "FROM lote_producto l " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "WHERE l.id_lote = ?";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, idLote);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Producto> listarProductos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT id_producto, codigo_sku, nombre_comercial, linea_lactea, descripcion, " +
                     "       vida_util_total_dias, temperatura_almacenamiento_min, temperatura_almacenamiento_max " +
                     "FROM producto ORDER BY nombre_comercial ASC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(UUID.fromString(rs.getString("id_producto")));
                p.setCodigoSku(rs.getString("codigo_sku"));
                p.setNombreComercial(rs.getString("nombre_comercial"));
                p.setLineaLactea(rs.getString("linea_lactea"));
                p.setDescripcion(rs.getString("descripcion"));
                p.setVidaUtilTotalDias(rs.getInt("vida_util_total_dias"));
                p.setTemperaturaAlmacenamientoMin(rs.getDouble("temperatura_almacenamiento_min"));
                p.setTemperaturaAlmacenamientoMax(rs.getDouble("temperatura_almacenamiento_max"));
                productos.add(p);
            }
        }
        return productos;
    }

    public UUID crearLote(LoteProducto lote) throws SQLException {
        UUID id = UUID.randomUUID();
        String sql = "INSERT INTO lote_producto " +
                     "(id_lote, id_producto, codigo_lote, fecha_fabricacion, fecha_vencimiento, " +
                     " cantidad_cajas_inicial, cantidad_cajas_actual, pallet_nro, ubicacion_rack, " +
                     " costo_unitario_produccion, estado_lote) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DISPONIBLE_COMERCIAL')";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.setObject(2, lote.getIdProducto());
            ps.setString(3, lote.getCodigoLote());
            ps.setDate(4, Date.valueOf(lote.getFechaFabricacion()));
            ps.setDate(5, Date.valueOf(lote.getFechaVencimiento()));
            ps.setInt(6, lote.getCantidadCajasInicial());
            ps.setInt(7, lote.getCantidadCajasInicial());
            ps.setString(8, lote.getPalletNro());
            ps.setString(9, lote.getUbicacionRack());
            ps.setDouble(10, lote.getCostoUnitarioProduccion());
            ps.executeUpdate();
        }
        return id;
    }

    public boolean actualizarEstadoCuarentena(UUID idLote, String nuevoEstado) throws SQLException {
        String sql = "UPDATE lote_producto " +
                     "SET estado_lote = ?, actualizado_en = timezone('utc'::text, now()) " +
                     "WHERE id_lote = ? AND estado_lote = 'DISPONIBLE_COMERCIAL'";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setObject(2, idLote);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarEstadoLote(UUID idLote, String nuevoEstado) throws SQLException {
        String sql = "UPDATE lote_producto " +
                     "SET estado_lote = ?, actualizado_en = timezone('utc'::text, now()) " +
                     "WHERE id_lote = ?";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setObject(2, idLote);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean descontarSaldoDespacho(UUID idLote, int cantidadCajas) throws SQLException {
        String sql = "UPDATE lote_producto " +
                     "SET cantidad_cajas_actual = GREATEST(0, cantidad_cajas_actual - ?), " +
                     "    estado_lote = CASE WHEN (cantidad_cajas_actual - ?) <= 0 THEN 'DESPACHADO' ELSE estado_lote END, " +
                     "    actualizado_en = timezone('utc'::text, now()) " +
                     "WHERE id_lote = ?";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidadCajas);
            ps.setInt(2, cantidadCajas);
            ps.setObject(3, idLote);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean registrarSolicitudInspeccion(UUID idLote, String motivo) throws SQLException {
        String checkSql = "SELECT 1 FROM solicitud_inspeccion WHERE id_lote = ? AND estado_solicitud IN ('PENDIENTE', 'EN_ANALISIS')";
        String insertSql = "INSERT INTO solicitud_inspeccion (id_lote, prioridad, estado_solicitud, motivo_retencion) " +
                           "VALUES (?, 'URGENTE', 'PENDIENTE', ?)";

        try (Connection conn = ConexionSupabase.getConexion()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setObject(1, idLote);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setObject(1, idLote);
                ps.setString(2, motivo);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public void registrarReporteSemaforizacion(UUID idLote, long diasRestantes, String color, String accion) throws SQLException {
        String checkSql = "SELECT 1 FROM reporte_semaforizacion WHERE id_lote = ? AND fecha_calculo = CURRENT_DATE";
        String insertSql = "INSERT INTO reporte_semaforizacion (id_lote, fecha_calculo, dias_restantes, color_semaforo, accion_sugerida) " +
                           "VALUES (?, CURRENT_DATE, ?, ?, ?)";

        try (Connection conn = ConexionSupabase.getConexion()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setObject(1, idLote);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        return;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setObject(1, idLote);
                ps.setInt(2, (int) diasRestantes);
                ps.setString(3, color);
                ps.setString(4, accion);
                ps.executeUpdate();
            }
        }
    }

    private LoteProducto mapRow(ResultSet rs) throws SQLException {
        LoteProducto lote = new LoteProducto();
        lote.setIdLote(UUID.fromString(rs.getString("id_lote")));
        lote.setIdProducto(UUID.fromString(rs.getString("id_producto")));
        lote.setCodigoLote(rs.getString("codigo_lote"));
        Date fFab = rs.getDate("fecha_fabricacion");
        if (fFab != null) lote.setFechaFabricacion(fFab.toLocalDate());
        Date fVenc = rs.getDate("fecha_vencimiento");
        if (fVenc != null) lote.setFechaVencimiento(fVenc.toLocalDate());
        lote.setCantidadCajasInicial(rs.getInt("cantidad_cajas_inicial"));
        lote.setCantidadCajasActual(rs.getInt("cantidad_cajas_actual"));
        lote.setPalletNro(rs.getString("pallet_nro"));
        lote.setUbicacionRack(rs.getString("ubicacion_rack"));
        lote.setCostoUnitarioProduccion(rs.getDouble("costo_unitario_produccion"));
        lote.setEstadoLote(rs.getString("estado_lote"));
        lote.setNombreProducto(rs.getString("nombre_comercial"));
        lote.setCodigoSku(rs.getString("codigo_sku"));
        lote.setLineaLactea(rs.getString("linea_lactea"));
        return lote;
    }
}
