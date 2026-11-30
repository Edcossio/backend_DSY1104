package com.figuras.pos.controller;

import com.figuras.pos.dto.request.AperturaTurnoRequest;
import com.figuras.pos.dto.request.CierreTurnoRequest;
import com.figuras.pos.dto.request.CobroRequest;
import com.figuras.pos.dto.request.AnulacionRequest;
import com.figuras.pos.dto.response.ApiResponseDTO;
import com.figuras.pos.dto.response.TurnoResponse;
import com.figuras.pos.dto.response.VentaResponse;
import com.figuras.pos.dto.response.BoletaResponse;
import com.figuras.pos.service.TurnoService;
import com.figuras.pos.service.VentaService;
import com.figuras.pos.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pos") // Sin /api para coincidir con SecurityConfig
@RequiredArgsConstructor
public class PosController {

    private final TurnoService turnoService;
    private final VentaService ventaService;

    @PostMapping("/turno/apertura")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<TurnoResponse>> abrirTurno(
            @Valid @RequestBody AperturaTurnoRequest request,
            Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        TurnoResponse response = turnoService.abrirTurno(request, user.getCorreo(), user.getNombre());
        return ResponseEntity.status(201).body(ApiResponseDTO.created("Turno abierto", response));
    }

    @PostMapping("/turno/cierre")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<TurnoResponse>> cerrarTurno(
            @Valid @RequestBody CierreTurnoRequest request,
            Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        TurnoResponse response = turnoService.cerrarTurno(request, user.getCorreo());
        return ResponseEntity.ok(ApiResponseDTO.ok("Turno cerrado", response));
    }

    @GetMapping("/turno/activo")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<TurnoResponse>> turnoActivo() {
        TurnoResponse response = turnoService.obtenerTurnoActivo();
        return ResponseEntity.ok(ApiResponseDTO.ok("Turno activo", response));
    }

    @PostMapping("/venta")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<VentaResponse>> procesarVenta(
            @Valid @RequestBody CobroRequest request,
            Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        TurnoResponse turno = turnoService.obtenerTurnoActivo();
        if (turno == null) {
            return ResponseEntity.badRequest().body(ApiResponseDTO.error("No hay turno abierto", 400));
        }
        VentaResponse response = ventaService.procesarVenta(request, user.getCorreo(), user.getNombre(), turno.getId());
        return ResponseEntity.status(201).body(ApiResponseDTO.created("Venta procesada", response));
    }

    @GetMapping("/ventas/turno")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<List<VentaResponse>>> ventasDelTurno() {
        TurnoResponse turno = turnoService.obtenerTurnoActivo();
        if (turno == null) {
            return ResponseEntity.ok(ApiResponseDTO.ok("No hay turno activo", List.of()));
        }
        List<VentaResponse> ventas = ventaService.listarVentasPorTurno(turno.getId());
        return ResponseEntity.ok(ApiResponseDTO.ok("Ventas del turno", ventas));
    }

    @GetMapping("/boleta/{folio}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<BoletaResponse>> obtenerBoleta(@PathVariable String folio) {
        BoletaResponse response = ventaService.obtenerBoletaParaImprimir(folio);
        return ResponseEntity.ok(ApiResponseDTO.ok("Boleta", response));
    }

    /**
     * Anular venta - Permite VENDEDOR con validación de supervisor (clave de ADMINISTRADOR)
     * Body JSON: { "folio": "BOL-123", "claveSupervisor": "passwordAdmin", "motivo": "Error en cobro" }
     */
    @PostMapping("/venta/anular")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'VENDEDOR')")
    public ResponseEntity<ApiResponseDTO<VentaResponse>> anularVenta(
            @Valid @RequestBody AnulacionRequest request,
            Authentication authentication) {

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        // Validar clave de supervisor (debe ser un ADMINISTRADOR)
        boolean claveValida = ventaService.validarClaveSupervisor(request.getClaveSupervisor());
        if (!claveValida) {
            return ResponseEntity.status(403).body(ApiResponseDTO.error("Clave de supervisor inválida", 403));
        }

        // Obtener correo del supervisor para auditoría
        String supervisorCorreo = ventaService.obtenerCorreoSupervisor(request.getClaveSupervisor());

        VentaResponse response = ventaService.anularVenta(
                request.getFolio(),
                supervisorCorreo,
                request.getMotivo() != null ? request.getMotivo() : "Anulación por supervisor"
        );
        return ResponseEntity.ok(ApiResponseDTO.ok("Venta anulada", response));
    }
}