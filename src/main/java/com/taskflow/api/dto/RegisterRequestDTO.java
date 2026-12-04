package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Datos necesarios para registrar una cuenta")
public record RegisterRequestDTO(
        @Schema(description = "Nombre de usuario", example = "michael")
        @NotBlank(message = "El usuario es obligatorio")
        String username,

        @Schema(description = "Correo electrónico", example = "michael@example.com")
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email debe ser válido")
        String email,

        @Schema(description = "Contraseña de la cuenta", example = "michael123")
        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
