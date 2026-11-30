package com.figuras.pos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CobroRequest {
    @NotNull(message = "El total de la venta es obligatorio")
    @DecimalMin(value = "0.01", message = "El total debe ser mayor a 0")
    private BigDecimal totalVenta;

    @NotEmpty(message = "Debe haber al menos un pago")
    private List<PagoRequest> pagos;

    @NotEmpty(message = "Debe haber al menos un item en la venta")
    private List<ItemVentaRequest> items;

    // 💰 descuentoPorcentaje como ENTERO (ej: 10 = 10%, 20 = 20%)
    // Coincide con frontend: CartContext usa 0, 10, 15, 20 (no 0.10, 0.20)
    @Min(value = 0, message = "El descuento no puede ser negativo")
    @Max(value = 100, message = "El descuento no puede superar 100%")
    @Builder.Default
    private Integer descuentoPorcentaje = 0;
}