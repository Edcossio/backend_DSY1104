package com.figuras.pos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CierreTurnoRequest {
    @NotNull(message = "El monto declarado es obligatorio")
    @DecimalMin(value = "0.0", message = "El monto no puede ser negativo")
    private BigDecimal montoDeclarado;

    private String observaciones;
}