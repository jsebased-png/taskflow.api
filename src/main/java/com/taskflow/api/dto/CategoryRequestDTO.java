package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de entrada para crear una categoría")
public record CategoryRequestDTO(
        @Schema(description = "Nombre único de la categoría", example = "Trabajo")
        @NotBlank(message = "El nombre de la categoría no puede estar vacío")
        String name,

        @Schema(description = "Descripción de la categoría", example = "Proyectos laborales")
        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
        String description
) {
}
