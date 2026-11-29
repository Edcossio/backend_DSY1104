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

    private Integer descuentoPorcentaje = 0;
}