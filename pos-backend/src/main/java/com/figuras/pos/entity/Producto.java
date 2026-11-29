package com.figuras.pos.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name = "productos")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Producto {
    @Id @Column(nullable = false, length = 20, unique = true) private String id;
    @NotBlank @Size(max = 150) @Column(nullable = false, length = 150) private String nombre;
    @Size(max = 100) @Column(length = 100) private String marca;
    @NotNull @DecimalMin(value = "0.0", inclusive = false) @Column(nullable = false, precision = 12, scale = 2) private BigDecimal precio;
    @Size(max = 50) @Column(length = 50) private String categoria;
    @Column(columnDefinition = "TEXT") private String descripcion;
    @ElementCollection @CollectionTable(name = "producto_imagenes", joinColumns = @JoinColumn(name = "producto_id"))
    @Column(name = "imagen_url", length = 500) @Builder.Default private List<String> imagenes = new ArrayList<>();
    @Column(nullable = false) @Builder.Default private Boolean destacado = false;
    @Column(nullable = false) @Builder.Default private Boolean esProximo = false;
    @Size(max = 50) @Column(name = "llegada_estimada", length = 50) private String llegadaEstimada;
    @NotNull @Min(0) @Column(nullable = false) @Builder.Default private Integer stock = 0;
    @NotNull @Min(0) @Column(name = "stock_critico", nullable = false) @Builder.Default private Integer stockCritico = 3;
    @CreationTimestamp @Column(name = "fecha_creacion", nullable = false, updatable = false) private LocalDateTime fechaCreacion;
    @UpdateTimestamp @Column(name = "fecha_actualizacion") private LocalDateTime fechaActualizacion;

    public boolean isStockCritico() { return stock != null && stockCritico != null && stock <= stockCritico; }
    public boolean isDisponible() { return stock != null && stock > 0 && Boolean.FALSE.equals(esProximo); }
}