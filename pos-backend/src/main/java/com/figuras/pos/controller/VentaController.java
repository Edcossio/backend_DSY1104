package com.figuras.pos.controller;

import com.figuras.pos.dto.response.ApiResponseDTO;
import com.figuras.pos.dto.response.VentaResponse;
import com.figuras.pos.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/ventas")  // ← Sin /api
@RequiredArgsConstructor
@Tag(name = "Ventas & Reportes", description = "Listado, filtrado y resúmenes de ventas (ADMINISTRADOR)")
@SecurityRequirement(name = "bearerAuth")
public class VentaController {

    private final VentaService ventaService;

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Listar ventas con paginación", description = "Histórico de ventas con filtros de fecha y paginación")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de ventas"),
        @ApiResponse(responseCode = "403", description = "Solo ADMINISTRADOR")
    })
    public ResponseEntity<ApiResponseDTO<Page<VentaResponse>>> listar(
            @Parameter(description = "Fecha desde (ISO 8601)", example = "2024-01-01T00:00:00")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @Parameter(description = "Fecha hasta (ISO 8601)", example = "2024-12-31T23:59:59")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @Parameter(description = "Número de página (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Tamaño de página", example = "20")
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fechaHora").descending());
        // TODO: Implementar filtro por fecha en repository
        return ResponseEntity.ok(ApiResponseDTO.<Page<VentaResponse>>ok("Ventas", Page.empty()));
    }

    @GetMapping("/turno/{turnoId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Ventas por turno", description = "Todas las ventas de un turno específico (emitidas)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de ventas del turno"),
        @ApiResponse(responseCode = "403", description = "Solo ADMINISTRADOR")
    })
    public ResponseEntity<ApiResponseDTO<List<VentaResponse>>> porTurno(
            @Parameter(description = "ID del turno", example = "1")
            @PathVariable Long turnoId
    ) {
        List<VentaResponse> ventas = ventaService.listarVentasPorTurno(turnoId);
        return ResponseEntity.ok(ApiResponseDTO.<List<VentaResponse>>ok("Ventas del turno", ventas));
    }

    @GetMapping("/resumen/turno/{turnoId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(summary = "Resumen de turno", description = "Totales de ventas emitidas vs anuladas y neto")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resumen con totales"),
        @ApiResponse(responseCode = "403", description = "Solo ADMINISTRADOR")
    })
    public ResponseEntity<ApiResponseDTO<ResumenTurnoDTO>> resumenTurno(
            @Parameter(description = "ID del turno", example = "1")
            @PathVariable Long turnoId
    ) {
        List<VentaResponse> emitidas = ventaService.listarVentasPorTurno(turnoId);
        List<VentaResponse> anuladas = ventaService.listarVentasAnuladasPorTurno(turnoId);

        BigDecimal totalEmitidas = emitidas.stream()
                .map(VentaResponse::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAnuladas = anuladas.stream()
                .map(VentaResponse::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ResumenTurnoDTO resumen = new ResumenTurnoDTO(
                emitidas.size(),
                totalEmitidas,
                anuladas.size(),
                totalAnuladas,
                totalEmitidas.subtract(totalAnuladas)
        );

        return ResponseEntity.ok(ApiResponseDTO.<ResumenTurnoDTO>ok("Resumen", resumen));
    }

    // DTO interno para el resumen (record = inmutable, documentado en Swagger)
    @Schema(description = "Resumen consolidado de un turno de caja")
    public record ResumenTurnoDTO(
            @Schema(description = "Total de ventas emitidas", example = "15") int totalVentas,
            @Schema(description = "Monto total emitido", example = "1250000") BigDecimal montoTotal,
            @Schema(description = "Cantidad de ventas anuladas", example = "1") int anuladas,
            @Schema(description = "Monto total anulado", example = "45000") BigDecimal montoAnulado,
            @Schema(description = "Neto (emitido - anulado)", example = "1205000") BigDecimal neto
    ) {}
}