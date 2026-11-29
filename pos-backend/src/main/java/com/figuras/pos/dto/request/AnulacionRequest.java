package com.figuras.pos.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AnulacionRequest {
    @NotBlank(message = "El folio es obligatorio")
    private String folio;

    @NotBlank(message = "La contraseña de supervisor es obligatoria")
    private String claveSupervisor;

    private String motivo;
}