package com.taskflow.api.dto;

import com.taskflow.api.model.Task;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Respuesta con la información de una tarea registrada")
public record TaskResponseDTO(
        @Schema(description = "Identificador único de la tarea", example = "1")
        Long id,
        @Schema(description = "Título de la tarea", example = "Integrar Swagger UI")
        String title,
        @Schema(description = "Descripción detallada de la tarea", example = "Agregar dependencias de springdoc-openapi en pom.xml")
        String description,
        @Schema(description = "Indica si la tarea ha sido completada", example = "false")
        boolean completed,
        @Schema(description = "Fecha y hora de creación de la tarea", example = "2026-11-30T10:00:00")
        LocalDateTime createdAt
) {
    public static TaskResponseDTO fromEntity(Task task) {
        if (task == null) {
            return null;
        }
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted(),
                task.getCreatedAt()
        );
    }
}
