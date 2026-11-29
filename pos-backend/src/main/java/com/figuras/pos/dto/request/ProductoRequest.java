package com.figuras.pos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductoRequest {
    @NotBlank @Size(min = 3, max = 20) private String id;
    @NotBlank @Size(max = 150) private String nombre;
    @Size(max = 100) private String marca;
    @NotNull @DecimalMin("0.01") private BigDecimal precio;
    @Size(max = 50) private String categoria;
    private String descripcion;
    @Builder.Default private List<String> imagenes = List.of();
    @Builder.Default private Boolean destacado = false;
    @Builder.Default private Boolean esProximo = false;
    @Size(max = 50) private String llegadaEstimada;
    @NotNull @Min(0) private Integer stock;
    @Builder.Default @Min(0) private Integer stockCritico = 3;
}