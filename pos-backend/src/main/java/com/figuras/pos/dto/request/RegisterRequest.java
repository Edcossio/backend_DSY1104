package com.figuras.pos.dto.request;

import com.figuras.pos.entity.enums.RolNombre;
import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "El RUN es obligatorio")
    @Size(min = 7, max = 9, message = "El RUN debe tener entre 7 y 9 caracteres")
    private String run;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    @Size(max = 100)
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 32, message = "La contraseña debe tener entre 8 y 32 caracteres")
    private String password;

    @Size(max = 200)
    private String direccion;

    @Size(max = 50)
    private String region;

    @Size(max = 50)
    private String comuna;

    @Size(max = 20)
    private String telefono;

    private RolNombre rol = RolNombre.CLIENTE;
}