package com.figuras.pos.entity;

import com.figuras.pos.entity.enums.EstadoTurno;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "turnos")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "codigo_turno", nullable = false, unique = true, length = 20)
    private String codigoTurno;

    @NotBlank
    @Column(name = "cajero_correo", nullable = false, length = 100)
    private String cajeroCorreo;

    @NotBlank
    @Column(name = "cajero_nombre", nullable = false, length = 100)
    private String cajeroNombre;

    @NotNull
    @DecimalMin(value = "0.0", message = "El monto inicial no puede ser negativo")
    @Column(name = "monto_inicial", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoInicial;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoTurno estado = EstadoTurno.ABIERTO;

    @CreationTimestamp
    @Column(name = "fecha_apertura", nullable = false, updatable = false)
    private LocalDateTime fechaApertura;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @DecimalMin(value = "0.0")
    @Column(name = "monto_declarado_cierre", precision = 12, scale = 2)
    private BigDecimal montoDeclaradoCierre;

    @Column(name = "diferencia_cierre", precision = 12, scale = 2)
    private BigDecimal diferenciaCierre;

    @Column(columnDefinition = "TEXT")
    private String observacionesCierre;
}