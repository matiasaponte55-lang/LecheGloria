package com.gloria.trazabilidad.dao;

import com.gloria.trazabilidad.config.ConexionSupabase;
import com.gloria.trazabilidad.model.AuditoriaTransaccional;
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
public class AuditoriaDAO {

    public void registrarEvento(
        String tablaAfectada,
        String accionEjecutada,
        UUID registroId,
        UUID usuarioId,
        String ipOrigen,
        String datosAnterioresJson,
        String datosNuevosJson
    ) throws SQLException {
        String sql = "INSERT INTO auditoria_transaccional " +
                     "(tabla_afectada, accion_ejecutada, registro_id, usuario_id, ip_origen, datos_anteriores, datos_nuevos) " +
                     "VALUES (?, ?, ?, ?, ?, ?::jsonb, ?::jsonb)";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tablaAfectada);
            ps.setString(2, accionEjecutada);
            ps.setObject(3, registroId);
            ps.setObject(4, usuarioId);
            ps.setString(5, ipOrigen);
            ps.setString(6, datosAnterioresJson);
            ps.setString(7, datosNuevosJson);
            ps.executeUpdate();
        }
    }

    public List<AuditoriaTransaccional> listarEventos(String tabla, String accion) throws SQLException {
        List<AuditoriaTransaccional> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT id_auditoria, tabla_afectada, accion_ejecutada, registro_id, usuario_id, " +
            "       ip_origen, datos_anteriores::text AS datos_ant, datos_nuevos::text AS datos_nue, timestamp_evento " +
            "FROM auditoria_transaccional WHERE 1=1 "
        );
        if (tabla != null && !tabla.isBlank()) {
            sql.append("AND tabla_afectada = ? ");
        }
        if (accion != null && !accion.isBlank()) {
            sql.append("AND accion_ejecutada = ? ");
        }
        sql.append("ORDER BY timestamp_evento DESC, id_auditoria DESC LIMIT 200");

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (tabla != null && !tabla.isBlank()) ps.setString(idx++, tabla);
            if (accion != null && !accion.isBlank()) ps.setString(idx++, accion);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AuditoriaTransaccional a = new AuditoriaTransaccional();
                    a.setIdAuditoria(rs.getLong("id_auditoria"));
                    a.setTablaAfectada(rs.getString("tabla_afectada"));
                    a.setAccionEjecutada(rs.getString("accion_ejecutada"));
                    a.setRegistroId(UUID.fromString(rs.getString("registro_id")));
                    String uid = rs.getString("usuario_id");
                    if (uid != null) a.setUsuarioId(UUID.fromString(uid));
                    a.setIpOrigen(rs.getString("ip_origen"));
                    a.setDatosAnteriores(rs.getString("datos_ant"));
                    a.setDatosNuevos(rs.getString("datos_nue"));
                    a.setTimestampEvento(rs.getObject("timestamp_evento", OffsetDateTime.class));
                    lista.add(a);
                }
            }
        }
        return lista;
    }
}
