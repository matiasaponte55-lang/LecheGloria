package com.gloria.trazabilidad.controller;

import com.gloria.trazabilidad.model.DictamenCalidad;
import com.gloria.trazabilidad.model.SolicitudInspeccion;
import com.gloria.trazabilidad.service.CalidadService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/calidad")
public class CalidadController {

    private final CalidadService calidadService;

    public CalidadController(CalidadService calidadService) {
        this.calidadService = calidadService;
    }

    @GetMapping("/solicitudes")
    public List<SolicitudInspeccion> listarSolicitudes() throws SQLException {
        return calidadService.listarSolicitudes();
    }

    @GetMapping("/dictamenes")
    public List<DictamenCalidad> listarDictamenes() throws SQLException {
        return calidadService.listarDictamenes();
    }

    @PostMapping("/dictamenes")
    @PreAuthorize("hasAnyRole('ANALISTA_CALIDAD', 'JEFE_ALMACEN')")
    public DictamenCalidad emitirDictamen(
        @RequestBody DictamenCalidad dictamen,
        HttpServletRequest request
    ) throws Exception {
        return calidadService.emitirDictamen(dictamen, AuthHelper.currentUserId(), AuthHelper.clientIp(request));
    }
}
