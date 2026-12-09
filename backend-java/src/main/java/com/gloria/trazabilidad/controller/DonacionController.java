package com.gloria.trazabilidad.controller;

import com.gloria.trazabilidad.model.AsignacionDonacion;
import com.gloria.trazabilidad.model.EntidadBenefica;
import com.gloria.trazabilidad.model.ExpedienteDonacion;
import com.gloria.trazabilidad.model.GuiaRemision;
import com.gloria.trazabilidad.model.LoteProducto;
import com.gloria.trazabilidad.service.MatchingService;
import com.gloria.trazabilidad.service.SunatService;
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
@RequestMapping("/api/rsc")
public class DonacionController {

    public record GenerarExpedienteRequest(
        UUID idAsignacion,
        String rucTransportista,
        String transportistaRazonSocial,
        String choferNombreCompleto,
        String choferLicencia,
        String placaVehiculo
    ) {}

    private final MatchingService matchingService;
    private final SunatService sunatService;

    public DonacionController(MatchingService matchingService, SunatService sunatService) {
        this.matchingService = matchingService;
        this.sunatService = sunatService;
    }

    @GetMapping("/lotes-aptos")
    public List<LoteProducto> listarLotesAptos() throws SQLException {
        return matchingService.listarLotesAptos();
    }

    @GetMapping("/entidades")
    public List<EntidadBenefica> listarEntidades() throws SQLException {
        return matchingService.listarEntidadesAcreditadas();
    }

    @GetMapping("/matching/{idLote}")
    public List<MatchingService.MatchSugerencia> sugerirEntidades(@PathVariable UUID idLote) throws SQLException {
        return matchingService.sugerirEntidadesParaLote(idLote);
    }

    @GetMapping("/asignaciones")
    public List<AsignacionDonacion> listarAsignaciones() throws SQLException {
        return matchingService.listarAsignaciones();
    }

    @PostMapping("/asignar")
    @PreAuthorize("hasAnyRole('COORDINADOR_RSC', 'JEFE_ALMACEN')")
    public ResponseEntity<Map<String, Object>> asignarDonacion(
        @RequestBody AsignacionDonacion asignacion,
        HttpServletRequest request
    ) throws SQLException {
        UUID id = matchingService.asignarDonacion(asignacion, AuthHelper.currentUserId(), AuthHelper.clientIp(request));
        return ResponseEntity.ok(Map.of("idAsignacion", id, "mensaje", "Reserva de donacion registrada exitosamente"));
    }

    @GetMapping("/expedientes")
    public List<ExpedienteDonacion> listarExpedientes() throws SQLException {
        return sunatService.listarExpedientes();
    }

    @PostMapping("/expedientes/generar")
    @PreAuthorize("hasAnyRole('COORDINADOR_RSC', 'JEFE_ALMACEN')")
    public ExpedienteDonacion generarExpediente(
        @RequestBody GenerarExpedienteRequest req,
        HttpServletRequest request
    ) throws Exception {
        GuiaRemision guia = new GuiaRemision();
        guia.setRucTransportista(req.rucTransportista());
        guia.setTransportistaRazonSocial(req.transportistaRazonSocial());
        guia.setChoferNombreCompleto(req.choferNombreCompleto());
        guia.setChoferLicencia(req.choferLicencia());
        guia.setPlacaVehiculo(req.placaVehiculo());
        return sunatService.generarExpedienteLey30498(
            req.idAsignacion(),
            guia,
            AuthHelper.currentUserId(),
            AuthHelper.clientIp(request)
        );
    }
}
