package com.gloria.trazabilidad.controller;

import com.gloria.trazabilidad.model.AuditoriaTransaccional;
import com.gloria.trazabilidad.service.AuditoriaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/logs")
    public List<AuditoriaTransaccional> listarLogs(
        @RequestParam(required = false) String tabla,
        @RequestParam(required = false) String accion
    ) throws SQLException {
        return auditoriaService.listarEventos(tabla, accion);
    }
}
