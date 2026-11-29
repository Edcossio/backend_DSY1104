package com.figuras.pos.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BoletaResponse {
    private String folio;
    private Long turnoId;
    private String cajeroNombre;
    private LocalDateTime fechaHora;
    private List<DetalleVentaResponse> items;
    private List<PagoResponse> pagos;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal total;
    private BigDecimal montoIva;
    private BigDecimal vuelto;
    private BigDecimal efectivoRecibido;
}