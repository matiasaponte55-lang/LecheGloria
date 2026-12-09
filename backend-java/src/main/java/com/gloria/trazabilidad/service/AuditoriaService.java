package com.gloria.trazabilidad.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gloria.trazabilidad.dao.AuditoriaDAO;
import com.gloria.trazabilidad.model.AuditoriaTransaccional;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Service
public class AuditoriaService {

    private final AuditoriaDAO auditoriaDAO;
    private final ObjectMapper objectMapper;

    public AuditoriaService(AuditoriaDAO auditoriaDAO, ObjectMapper objectMapper) {
        this.auditoriaDAO = auditoriaDAO;
        this.objectMapper = objectMapper;
    }

    public void registrar(
        String tabla,
        String accion,
        UUID registroId,
        UUID usuarioId,
        String ipOrigen,
        Object datosAnteriores,
        Object datosNuevos
    ) {
        try {
            String jsonAnt = datosAnteriores == null ? null : objectMapper.writeValueAsString(datosAnteriores);
            String jsonNue = datosNuevos == null ? null : objectMapper.writeValueAsString(datosNuevos);
            auditoriaDAO.registrarEvento(tabla, accion, registroId, usuarioId, ipOrigen, jsonAnt, jsonNue);
        } catch (Exception e) {
            System.err.println("[AUDITORIA WARN] No se pudo registrar evento: " + e.getMessage());
        }
    }

    public List<AuditoriaTransaccional> listarEventos(String tabla, String accion) throws SQLException {
        return auditoriaDAO.listarEventos(tabla, accion);
    }
}
