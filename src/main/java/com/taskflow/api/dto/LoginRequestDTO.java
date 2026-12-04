package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para iniciar sesión")
public record LoginRequestDTO(
        @Schema(description = "Nombre de usuario", example = "admin")
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @Schema(description = "Contraseña del usuario", example = "admin123")
        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
