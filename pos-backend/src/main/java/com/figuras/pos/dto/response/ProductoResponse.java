package com.figuras.pos.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ProductoResponse {
    private String id;
    private String nombre;
    private String marca;
    private BigDecimal precio;
    private String categoria;
    private String descripcion;
    private List<String> imagenes;
    private Boolean destacado;
    private Boolean esProximo;
    private String llegadaEstimada;
    private Integer stock;
    private Integer stockCritico;
    private Boolean stockCriticoAlerta;
    private Boolean disponible;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}