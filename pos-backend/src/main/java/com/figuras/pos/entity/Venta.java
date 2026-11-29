package com.figuras.pos.entity;

import com.figuras.pos.entity.enums.EstadoVenta;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ventas")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "folio", nullable = false, unique = true, length = 20)
    private String folio;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turno_id", nullable = false)
    private Turno turno;

    @NotBlank
    @Column(name = "cajero_correo", nullable = false, length = 100)
    private String cajeroCorreo;

    @NotBlank
    @Column(name = "cajero_nombre", nullable = false, length = 100)
    private String cajeroNombre;

    @CreationTimestamp
    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private LocalDateTime fechaHora;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DetalleVenta> items = new ArrayList<>();

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Pago> pagos = new ArrayList<>();

    @NotNull
    @DecimalMin(value = "0.0")
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @DecimalMin(value = "0.0")
    @Column(name = "descuento", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal descuento = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @DecimalMin(value = "0.0")
    @Column(name = "vuelto", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal vuelto = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoVenta estado = EstadoVenta.EMITIDA;

    @Column(name = "autorizado_por_admin_correo", length = 100)
    private String autorizadoPorAdminCorreo;

    @Column(name = "fecha_anulacion")
    private LocalDateTime fechaAnulacion;

    @Column(columnDefinition = "TEXT")
    private String motivoAnulacion;

    public BigDecimal getMontoIva() {
        if (total == null) return BigDecimal.ZERO;
        return total.subtract(total.divide(BigDecimal.valueOf(1.19), 2, BigDecimal.ROUND_HALF_UP));
    }
}