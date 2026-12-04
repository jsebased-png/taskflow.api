package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticación con el token JWT")
public record AuthResponseDTO(
        @Schema(description = "Token JWT firmado", example = "eyJhbGciOiJIUzI1NiJ9...")
        String token,

        @Schema(description = "Tipo de token para la cabecera Authorization", example = "Bearer")
        String tokenType,

        @Schema(description = "Tiempo de vida del token en milisegundos", example = "28800000")
        long expiresIn,

        @Schema(description = "Usuario autenticado", example = "admin")
        String username,

        @Schema(description = "Rol del usuario", example = "ADMIN")
        String role
) {
}
