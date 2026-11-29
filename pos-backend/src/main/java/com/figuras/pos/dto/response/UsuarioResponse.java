package com.figuras.pos.dto.response;

import com.figuras.pos.entity.enums.RolNombre;
import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UsuarioResponse {
    private Long id;
    private String run;
    private String nombre;
    private String correo;
    private RolNombre rol;
    private String direccion;
    private String region;
    private String comuna;
    private String telefono;
    private Boolean activo;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
}