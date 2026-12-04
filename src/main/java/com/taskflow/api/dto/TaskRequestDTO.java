package com.taskflow.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de entrada para crear o actualizar una tarea")
public record TaskRequestDTO(
        @Schema(description = "Título de la tarea", example = "Integrar Swagger UI")
        @NotBlank(message = "El título de la tarea no puede estar vacío")
        @Size(min = 3, max = 100, message = "El título debe tener entre 3 y 100 caracteres")
        String title,

        @Schema(description = "Descripción detallada de la tarea", example = "Agregar dependencias de springdoc-openapi en pom.xml")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres")
        String description
) {
}
