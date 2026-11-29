package com.figuras.pos.dto.response;

import com.figuras.pos.entity.enums.EstadoVenta;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VentaResponse {
    private Long id;
    private String folio;
    private Long turnoId;
    private String cajeroCorreo;
    private String cajeroNombre;
    private LocalDateTime fechaHora;
    private List<DetalleVentaResponse> items;
    private List<PagoResponse> pagos;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal total;
    private BigDecimal vuelto;
    private BigDecimal montoIva;
    private EstadoVenta estado;
    private String autorizadoPorAdminCorreo;
    private LocalDateTime fechaAnulacion;
    private String motivoAnulacion;

    // Para compatibilidad con stream .map(VentaResponse::getTotal)
    public BigDecimal getTotal() { return total; }
}