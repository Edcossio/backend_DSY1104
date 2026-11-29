package com.figuras.pos.dto.request;

import com.figuras.pos.entity.enums.MetodoPago;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PagoRequest {
    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPago metodo;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal monto;
}