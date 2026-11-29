package com.figuras.pos.dto.response;

import com.figuras.pos.entity.enums.EstadoTurno;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TurnoResponse {
    private Long id;
    private String codigoTurno;
    private String cajeroCorreo;
    private String cajeroNombre;
    private BigDecimal montoInicial;
    private EstadoTurno estado;
    private LocalDateTime fechaApertura;
    private LocalDateTime fechaCierre;
    private BigDecimal montoDeclaradoCierre;
    private BigDecimal diferenciaCierre;
    private String observacionesCierre;

    public Long getId() { return id; }
}