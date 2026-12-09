package com.gloria.trazabilidad.controller;

import com.gloria.trazabilidad.model.LoteProducto;
import com.gloria.trazabilidad.model.Producto;
import com.gloria.trazabilidad.service.SemaforoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/lotes")
public class LoteController {

    private final SemaforoService semaforoService;

    public LoteController(SemaforoService semaforoService) {
        this.semaforoService = semaforoService;
    }

    @GetMapping
    public List<LoteProducto> listarInventario() throws SQLException {
        return semaforoService.listarInventarioConSemaforo();
    }

    @GetMapping("/productos")
    public List<Producto> listarProductos() throws SQLException {
        return semaforoService.listarProductos();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('JEFE_ALMACEN', 'OPERADOR_ALMACEN')")
    public ResponseEntity<Map<String, Object>> crearLote(
        @RequestBody LoteProducto lote,
        HttpServletRequest request
    ) throws SQLException {
        UUID id = semaforoService.registrarNuevoLote(lote, AuthHelper.currentUserId(), AuthHelper.clientIp(request));
        return ResponseEntity.ok(Map.of("idLote", id, "mensaje", "Lote registrado correctamente"));
    }

    @PostMapping("/semaforizar")
    @PreAuthorize("hasAnyRole('JEFE_ALMACEN', 'OPERADOR_ALMACEN')")
    public List<LoteProducto> ejecutarSemaforizacion(HttpServletRequest request) throws SQLException {
        return semaforoService.procesarSemaforizacionInventario(AuthHelper.currentUserId(), AuthHelper.clientIp(request));
    }

    @PostMapping("/{idLote}/cuarentena")
    @PreAuthorize("hasAnyRole('JEFE_ALMACEN', 'OPERADOR_ALMACEN')")
    public ResponseEntity<Map<String, Object>> enviarACuarentena(
        @PathVariable UUID idLote,
        @RequestBody(required = false) Map<String, String> body,
        HttpServletRequest request
    ) throws SQLException {
        String motivo = body != null ? body.get("motivo") : null;
        boolean ok = semaforoService.enviarACuarentenaManual(idLote, motivo, AuthHelper.currentUserId(), AuthHelper.clientIp(request));
        if (!ok) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("ok", true, "mensaje", "Lote bloqueado en cuarentena y ticket generado para Laboratorio"));
    }
}
