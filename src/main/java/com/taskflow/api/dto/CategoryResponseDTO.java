package com.taskflow.api.dto;

import com.taskflow.api.model.Category;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta con la información de una categoría registrada")
public record CategoryResponseDTO(
        @Schema(description = "Identificador único de la categoría", example = "1")
        Long id,
        @Schema(description = "Nombre de la categoría", example = "Trabajo")
        String name,
        @Schema(description = "Descripción de la categoría", example = "Proyectos laborales")
        String description
) {
    public static CategoryResponseDTO fromEntity(Category category) {
        if (category == null) {
            return null;
        }
        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}
