package com.figuras.pos.dto.response;

import java.math.BigDecimal;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DashboardStatsResponse {
    private Long totalProductos;
    private Long productosStockCritico;
    private Long totalUsuarios;
    private Long ventasHoy;
    private BigDecimal totalVentasHoy;
    private Long turnosAbiertos;
}