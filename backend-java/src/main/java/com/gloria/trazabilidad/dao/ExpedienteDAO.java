package com.gloria.trazabilidad.dao;

import com.gloria.trazabilidad.config.ConexionSupabase;
import com.gloria.trazabilidad.model.AsignacionDonacion;
import com.gloria.trazabilidad.model.ExpedienteDonacion;
import com.gloria.trazabilidad.model.GuiaRemision;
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
public class ExpedienteDAO {

    public UUID crearAsignacion(AsignacionDonacion asignacion) throws SQLException {
        UUID idAsignacion = UUID.randomUUID();
        String insertSql = "INSERT INTO asignacion_donacion " +
                           "(id_asignacion, id_lote, id_entidad, usuario_rsc_id, cantidad_cajas_asignadas, fecha_tentativa_recojo, estado_asignacion) " +
                           "VALUES (?, ?, ?, ?, ?, ?, 'RESERVADO')";
        String updateLoteSql = "UPDATE lote_producto SET estado_lote = 'ASIGNADO_DONACION', actualizado_en = timezone('utc'::text, now()) " +
                               "WHERE id_lote = ? AND estado_lote = 'APTO_DONACION'";

        try (Connection conn = ConexionSupabase.getConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setObject(1, idAsignacion);
                    ps.setObject(2, asignacion.getIdLote());
                    ps.setObject(3, asignacion.getIdEntidad());
                    ps.setObject(4, asignacion.getUsuarioRscId());
                    ps.setInt(5, asignacion.getCantidadCajasAsignadas());
                    ps.setDate(6, Date.valueOf(asignacion.getFechaTentativaRecojo()));
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(updateLoteSql)) {
                    ps.setObject(1, asignacion.getIdLote());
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
        return idAsignacion;
    }

    public List<AsignacionDonacion> listarAsignaciones() throws SQLException {
        List<AsignacionDonacion> lista = new ArrayList<>();
        String sql = "SELECT a.id_asignacion, a.id_lote, a.id_entidad, a.usuario_rsc_id, a.fecha_asignacion, " +
                     "       a.cantidad_cajas_asignadas, a.fecha_tentativa_recojo, a.estado_asignacion, " +
                     "       l.codigo_lote, l.pallet_nro, l.costo_unitario_produccion, p.nombre_comercial, " +
                     "       e.razon_social, e.ruc, e.resolucion_midis " +
                     "FROM asignacion_donacion a " +
                     "INNER JOIN lote_producto l ON a.id_lote = l.id_lote " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "INNER JOIN entidad_benefica e ON a.id_entidad = e.id_entidad " +
                     "ORDER BY a.fecha_asignacion DESC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AsignacionDonacion a = new AsignacionDonacion();
                a.setIdAsignacion(UUID.fromString(rs.getString("id_asignacion")));
                a.setIdLote(UUID.fromString(rs.getString("id_lote")));
                a.setIdEntidad(UUID.fromString(rs.getString("id_entidad")));
                a.setUsuarioRscId(UUID.fromString(rs.getString("usuario_rsc_id")));
                a.setFechaAsignacion(rs.getObject("fecha_asignacion", OffsetDateTime.class));
                a.setCantidadCajasAsignadas(rs.getInt("cantidad_cajas_asignadas"));
                Date fRecojo = rs.getDate("fecha_tentativa_recojo");
                if (fRecojo != null) a.setFechaTentativaRecojo(fRecojo.toLocalDate());
                a.setEstadoAsignacion(rs.getString("estado_asignacion"));
                a.setCodigoLote(rs.getString("codigo_lote"));
                a.setPalletNro(rs.getString("pallet_nro"));
                a.setCostoUnitarioProduccion(rs.getDouble("costo_unitario_produccion"));
                a.setNombreProducto(rs.getString("nombre_comercial"));
                a.setRazonSocialEntidad(rs.getString("razon_social"));
                a.setRucEntidad(rs.getString("ruc"));
                a.setResolucionMidis(rs.getString("resolucion_midis"));
                lista.add(a);
            }
        }
        return lista;
    }

    public Optional<AsignacionDonacion> buscarAsignacionPorId(UUID idAsignacion) throws SQLException {
        String sql = "SELECT a.id_asignacion, a.id_lote, a.id_entidad, a.usuario_rsc_id, a.fecha_asignacion, " +
                     "       a.cantidad_cajas_asignadas, a.fecha_tentativa_recojo, a.estado_asignacion, " +
                     "       l.codigo_lote, l.pallet_nro, l.costo_unitario_produccion, p.nombre_comercial, " +
                     "       e.razon_social, e.ruc, e.resolucion_midis " +
                     "FROM asignacion_donacion a " +
                     "INNER JOIN lote_producto l ON a.id_lote = l.id_lote " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "INNER JOIN entidad_benefica e ON a.id_entidad = e.id_entidad " +
                     "WHERE a.id_asignacion = ?";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, idAsignacion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AsignacionDonacion a = new AsignacionDonacion();
                    a.setIdAsignacion(UUID.fromString(rs.getString("id_asignacion")));
                    a.setIdLote(UUID.fromString(rs.getString("id_lote")));
                    a.setIdEntidad(UUID.fromString(rs.getString("id_entidad")));
                    a.setUsuarioRscId(UUID.fromString(rs.getString("usuario_rsc_id")));
                    a.setFechaAsignacion(rs.getObject("fecha_asignacion", OffsetDateTime.class));
                    a.setCantidadCajasAsignadas(rs.getInt("cantidad_cajas_asignadas"));
                    Date fRecojo = rs.getDate("fecha_tentativa_recojo");
                    if (fRecojo != null) a.setFechaTentativaRecojo(fRecojo.toLocalDate());
                    a.setEstadoAsignacion(rs.getString("estado_asignacion"));
                    a.setCodigoLote(rs.getString("codigo_lote"));
                    a.setPalletNro(rs.getString("pallet_nro"));
                    a.setCostoUnitarioProduccion(rs.getDouble("costo_unitario_produccion"));
                    a.setNombreProducto(rs.getString("nombre_comercial"));
                    a.setRazonSocialEntidad(rs.getString("razon_social"));
                    a.setRucEntidad(rs.getString("ruc"));
                    a.setResolucionMidis(rs.getString("resolucion_midis"));
                    return Optional.of(a);
                }
            }
        }
        return Optional.empty();
    }

    public UUID generarExpedienteYGuia(ExpedienteDonacion exp, GuiaRemision guia) throws SQLException {
        UUID idExpediente = UUID.randomUUID();
        UUID idGuia = UUID.randomUUID();

        String sqlExp = "INSERT INTO expediente_donacion " +
                        "(id_expediente, id_asignacion, nro_acta_donacion, valor_total_costo, hash_certificado_sunat, codigo_qr_fiscal, estado_expediente) " +
                        "VALUES (?, ?, ?, ?, ?, ?, 'TIMBRADO_SUNAT')";

        String sqlGuia = "INSERT INTO guia_remision " +
                         "(id_guia, id_expediente, nro_guia_remitente, motivo_traslado, ruc_transportista, " +
                         " transportista_razon_social, chofer_nombre_completo, chofer_licencia, placa_vehiculo, ticket_sunat_cdr, estado_sunat) " +
                         "VALUES (?, ?, ?, 'DONACION_ALIMENTOS_LEY_30498', ?, ?, ?, ?, ?, ?, 'ACEPTADO')";

        String sqlAsig = "UPDATE asignacion_donacion SET estado_asignacion = 'FORMALIZADO' WHERE id_asignacion = ?";

        try (Connection conn = ConexionSupabase.getConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlExp)) {
                    ps.setObject(1, idExpediente);
                    ps.setObject(2, exp.getIdAsignacion());
                    ps.setString(3, exp.getNroActaDonacion());
                    ps.setDouble(4, exp.getValorTotalCosto());
                    ps.setString(5, exp.getHashCertificadoSunat());
                    ps.setString(6, exp.getCodigoQrFiscal());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlGuia)) {
                    ps.setObject(1, idGuia);
                    ps.setObject(2, idExpediente);
                    ps.setString(3, guia.getNroGuiaRemitente());
                    ps.setString(4, guia.getRucTransportista());
                    ps.setString(5, guia.getTransportistaRazonSocial());
                    ps.setString(6, guia.getChoferNombreCompleto());
                    ps.setString(7, guia.getChoferLicencia());
                    ps.setString(8, guia.getPlacaVehiculo());
                    ps.setString(9, guia.getTicketSunatCdr());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlAsig)) {
                    ps.setObject(1, exp.getIdAsignacion());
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
        return idExpediente;
    }

    public List<ExpedienteDonacion> listarExpedientes() throws SQLException {
        List<ExpedienteDonacion> lista = new ArrayList<>();
        String sql = "SELECT ex.id_expediente, ex.id_asignacion, ex.nro_acta_donacion, ex.valor_total_costo, " +
                     "       ex.fecha_generacion, ex.hash_certificado_sunat, ex.codigo_qr_fiscal, ex.estado_expediente, " +
                     "       a.id_lote, a.cantidad_cajas_asignadas, l.codigo_lote, l.pallet_nro, p.nombre_comercial, " +
                     "       eb.razon_social, eb.ruc AS ruc_entidad, eb.resolucion_midis, eb.direccion_fiscal, " +
                     "       g.nro_guia_remitente, g.placa_vehiculo, g.chofer_nombre_completo, g.chofer_licencia, " +
                     "       g.ruc_transportista, g.transportista_razon_social, g.ticket_sunat_cdr, g.estado_sunat " +
                     "FROM expediente_donacion ex " +
                     "INNER JOIN asignacion_donacion a ON ex.id_asignacion = a.id_asignacion " +
                     "INNER JOIN lote_producto l ON a.id_lote = l.id_lote " +
                     "INNER JOIN producto p ON l.id_producto = p.id_producto " +
                     "INNER JOIN entidad_benefica eb ON a.id_entidad = eb.id_entidad " +
                     "LEFT JOIN guia_remision g ON ex.id_expediente = g.id_expediente " +
                     "ORDER BY ex.fecha_generacion DESC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ExpedienteDonacion ex = new ExpedienteDonacion();
                ex.setIdExpediente(UUID.fromString(rs.getString("id_expediente")));
                ex.setIdAsignacion(UUID.fromString(rs.getString("id_asignacion")));
                ex.setNroActaDonacion(rs.getString("nro_acta_donacion"));
                ex.setValorTotalCosto(rs.getDouble("valor_total_costo"));
                ex.setFechaGeneracion(rs.getObject("fecha_generacion", OffsetDateTime.class));
                ex.setHashCertificadoSunat(rs.getString("hash_certificado_sunat"));
                ex.setCodigoQrFiscal(rs.getString("codigo_qr_fiscal"));
                ex.setEstadoExpediente(rs.getString("estado_expediente"));
                ex.setIdLote(UUID.fromString(rs.getString("id_lote")));
                ex.setCantidadCajasAsignadas(rs.getInt("cantidad_cajas_asignadas"));
                ex.setCodigoLote(rs.getString("codigo_lote"));
                ex.setPalletNro(rs.getString("pallet_nro"));
                ex.setNombreProducto(rs.getString("nombre_comercial"));
                ex.setRazonSocialEntidad(rs.getString("razon_social"));
                ex.setRucEntidad(rs.getString("ruc_entidad"));
                ex.setResolucionMidis(rs.getString("resolucion_midis"));
                ex.setDireccionEntidad(rs.getString("direccion_fiscal"));
                ex.setNroGuiaRemitente(rs.getString("nro_guia_remitente"));
                ex.setPlacaVehiculo(rs.getString("placa_vehiculo"));
                ex.setChoferNombreCompleto(rs.getString("chofer_nombre_completo"));
                ex.setChoferLicencia(rs.getString("chofer_licencia"));
                ex.setRucTransportista(rs.getString("ruc_transportista"));
                ex.setTransportistaRazonSocial(rs.getString("transportista_razon_social"));
                ex.setTicketSunatCdr(rs.getString("ticket_sunat_cdr"));
                ex.setEstadoSunat(rs.getString("estado_sunat"));
                lista.add(ex);
            }
        }
        return lista;
    }
}
