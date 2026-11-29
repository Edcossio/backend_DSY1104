package com.figuras.pos.dto.response;

import com.figuras.pos.entity.enums.MetodoPago;
import lombok.*;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PagoResponse {
    private Long id;
    private MetodoPago metodo;
    private BigDecimal monto;
}