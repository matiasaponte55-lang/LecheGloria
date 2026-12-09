package com.gloria.trazabilidad.dao;

import com.gloria.trazabilidad.config.ConexionSupabase;
import com.gloria.trazabilidad.model.EntidadBenefica;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class EntidadBeneficaDAO {

    public List<EntidadBenefica> listarEntidadesAcreditadas() throws SQLException {
        List<EntidadBenefica> lista = new ArrayList<>();
        String sql = "SELECT id_entidad, ruc, razon_social, resolucion_midis, representante_legal, " +
                     "       dni_representante, telefono_contacto, direccion_fiscal, " +
                     "       capacidad_almacen_frio_cajas, capacidad_almacen_seco_cajas, estado_acreditacion " +
                     "FROM entidad_benefica " +
                     "WHERE estado_acreditacion = TRUE " +
                     "ORDER BY razon_social ASC";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    public Optional<EntidadBenefica> buscarPorId(UUID idEntidad) throws SQLException {
        String sql = "SELECT id_entidad, ruc, razon_social, resolucion_midis, representante_legal, " +
                     "       dni_representante, telefono_contacto, direccion_fiscal, " +
                     "       capacidad_almacen_frio_cajas, capacidad_almacen_seco_cajas, estado_acreditacion " +
                     "FROM entidad_benefica WHERE id_entidad = ?";

        try (Connection conn = ConexionSupabase.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, idEntidad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    private EntidadBenefica mapRow(ResultSet rs) throws SQLException {
        EntidadBenefica e = new EntidadBenefica();
        e.setIdEntidad(UUID.fromString(rs.getString("id_entidad")));
        e.setRuc(rs.getString("ruc"));
        e.setRazonSocial(rs.getString("razon_social"));
        e.setResolucionMidis(rs.getString("resolucion_midis"));
        e.setRepresentanteLegal(rs.getString("representante_legal"));
        e.setDniRepresentante(rs.getString("dni_representante"));
        e.setTelefonoContacto(rs.getString("telefono_contacto"));
        e.setDireccionFiscal(rs.getString("direccion_fiscal"));
        e.setCapacidadAlmacenFrioCajas(rs.getInt("capacidad_almacen_frio_cajas"));
        e.setCapacidadAlmacenSecoCajas(rs.getInt("capacidad_almacen_seco_cajas"));
        e.setEstadoAcreditacion(rs.getBoolean("estado_acreditacion"));
        return e;
    }
}
