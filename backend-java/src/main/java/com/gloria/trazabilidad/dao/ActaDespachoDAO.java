package com.gloria.trazabilidad.dao;

import com.gloria.trazabilidad.config.ConexionSupabase;
import com.gloria.trazabilidad.model.ActaDespacho;
import com.gloria.trazabilidad.model.IncidenciaMerma;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class ActaDespachoDAO {

    public UUID registrarDespachoYDescargo(
        ActaDespacho acta,
        UUID idAsignacion,
        UUID idLote,
        int cantidadCajasDespachadas,
        List<IncidenciaMerma> incidencias
    ) throws SQLException {
        UUID idActa = UUID.randomUUID();
        String sqlActa = "INSERT INTO acta_despacho " +
                         "(id_acta, id_expediente, operador_almacen_id, firma_operador_base64, " +
                         " firma_transportista_base64, firma_receptor_base64, hash_integridad_acta, estado_despacho) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlIncidencia = "INSERT INTO incidencia_merma " +
                               "(id_incidencia, id_acta, cantidad_cajas_danadas, tipo_dano, justificacion_tecnica) " +
                               "VALUES (?, ?, ?, ?, ?)";

        String sqlExp = "UPDATE expediente_donacion SET estado_expediente = 'CERRADO_CON_FIRMAS' WHERE id_expediente = ?";
        String sqlAsig = "UPDATE asignacion_donacion SET estado_asignacion = 'DESPACHADO' WHERE id_asignacion = ?";
        String sqlLote = "UPDATE lote_producto " +
                         "SET cantidad_cajas_actual = GREATEST(0, cantidad_cajas_actual - ?), " +
                         "    estado_lote = CASE WHEN (cantidad_cajas_actual - ?) <= 0 THEN 'DESPACHADO' ELSE estado_lote END, " +
                         "    actualizado_en = timezone('utc'::text, now()) " +
                         "WHERE id_lote = ?";

        try (Connection conn = ConexionSupabase.getConexion()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlActa)) {
                    ps.setObject(1, idActa);
                    ps.setObject(2, acta.getIdExpediente());
                    ps.setObject(3, acta.getOperadorAlmacenId());
                    ps.setString(4, acta.getFirmaOperadorBase64());
                    ps.setString(5, acta.getFirmaTransportistaBase64());
                    ps.setString(6, acta.getFirmaReceptorBase64());
                    ps.setString(7, acta.getHashIntegridadActa());
                    ps.setString(8, acta.getEstadoDespacho());
                    ps.executeUpdate();
                }

                if (incidencias != null && !incidencias.isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlIncidencia)) {
                        for (IncidenciaMerma inc : incidencias) {
                            ps.setObject(1, UUID.randomUUID());
                            ps.setObject(2, idActa);
                            ps.setInt(3, inc.getCantidadCajasDanadas());
                            ps.setString(4, inc.getTipoDano());
                            ps.setString(5, inc.getJustificacionTecnica());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlExp)) {
                    ps.setObject(1, acta.getIdExpediente());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlAsig)) {
                    ps.setObject(1, idAsignacion);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlLote)) {
                    ps.setInt(1, cantidadCajasDespachadas);
                    ps.setInt(2, cantidadCajasDespachadas);
                    ps.setObject(3, idLote);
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
        return idActa;
    }

    public List<ActaDespacho> listarActasDespacho() throws SQLException {
        List<ActaDespacho> lista = new ArrayList<>();
        String sql = "SELECT id_acta, id_expediente, operador_almacen_id, fecha_hora_salida, " +
                     "       firma_operador_base64, firma_transportista_base64, firma_receptor_base64, " +
                     "       hash_integridad_acta, estado_despacho " +
                     "FROM acta_despacho ORDER BY fecha_hora_salida DESC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ActaDespacho a = new ActaDespacho();
                a.setIdActa(UUID.fromString(rs.getString("id_acta")));
                a.setIdExpediente(UUID.fromString(rs.getString("id_expediente")));
                a.setOperadorAlmacenId(UUID.fromString(rs.getString("operador_almacen_id")));
                a.setFechaHoraSalida(rs.getObject("fecha_hora_salida", OffsetDateTime.class));
                a.setFirmaOperadorBase64(rs.getString("firma_operador_base64"));
                a.setFirmaTransportistaBase64(rs.getString("firma_transportista_base64"));
                a.setFirmaReceptorBase64(rs.getString("firma_receptor_base64"));
                a.setHashIntegridadActa(rs.getString("hash_integridad_acta"));
                a.setEstadoDespacho(rs.getString("estado_despacho"));
                lista.add(a);
            }
        }
        return lista;
    }
}
