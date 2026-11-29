package com.figuras.pos.dto.response;

import com.figuras.pos.entity.enums.RolNombre;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class JwtResponse {
    private String token;
    private String refreshToken;
    private String type = "Bearer";
    private Long id;
    private String run;
    private String nombre;
    private String correo;
    private RolNombre rol;
}