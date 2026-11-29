package com.figuras.pos.entity;

import com.figuras.pos.entity.enums.AccionAuditoria;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "logs_auditoria", indexes = {
    @Index(name = "idx_auditoria_usuario", columnList = "usuario_correo"),
    @Index(name = "idx_auditoria_fecha", columnList = "fecha_hora"),
    @Index(name = "idx_auditoria_accion", columnList = "accion")
})
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LogAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccionAuditoria accion;

    @Column(columnDefinition = "TEXT")
    private String detalle;

    @Column(name = "usuario_correo", length = 100)
    private String usuarioCorreo;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @CreationTimestamp
    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private LocalDateTime fechaHora;
}