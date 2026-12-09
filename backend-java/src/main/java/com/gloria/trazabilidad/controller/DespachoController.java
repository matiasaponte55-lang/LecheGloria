package com.gloria.trazabilidad.controller;

import com.gloria.trazabilidad.model.ActaDespacho;
import com.gloria.trazabilidad.model.ExpedienteDonacion;
import com.gloria.trazabilidad.model.IncidenciaMerma;
import com.gloria.trazabilidad.service.DespachoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/despacho")
public class DespachoController {

    public record ConfirmarDespachoRequest(
        UUID idExpediente,
        String firmaOperadorBase64,
        String firmaTransportistaBase64,
        String firmaReceptorBase64,
        List<IncidenciaMerma> incidencias
    ) {}

    private final DespachoService despachoService;

    public DespachoController(DespachoService despachoService) {
        this.despachoService = despachoService;
    }

    @GetMapping("/ordenes")
    public List<ExpedienteDonacion> listarOrdenes() throws SQLException {
        return despachoService.listarDespachosPendientesYCompletados();
    }

    @GetMapping("/actas")
    public List<ActaDespacho> listarActas() throws SQLException {
        return despachoService.listarActas();
    }

    @PostMapping("/confirmar")
    @PreAuthorize("hasAnyRole('OPERADOR_ALMACEN', 'JEFE_ALMACEN')")
    public ResponseEntity<Map<String, Object>> confirmarEntrega(
        @RequestBody ConfirmarDespachoRequest req,
        HttpServletRequest request
    ) throws Exception {
        UUID idActa = despachoService.confirmarEntregaEnRampa(
            req.idExpediente(),
            req.firmaOperadorBase64(),
            req.firmaTransportistaBase64(),
            req.firmaReceptorBase64(),
            req.incidencias(),
            AuthHelper.currentUserId(),
            AuthHelper.clientIp(request)
        );
        return ResponseEntity.ok(Map.of(
            "idActa", idActa,
            "mensaje", "Despacho confirmado con firmas tripartitas e inventario descargado en Supabase"
        ));
    }
}
