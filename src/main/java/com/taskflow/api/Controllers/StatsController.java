package com.taskflow.api.Controllers;

import com.taskflow.api.Services.TaskStatsService;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskStatsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
@Tag(name = "Estadísticas", description = "Endpoints para consultar métricas generales de las tareas")
public class StatsController {

    private final TaskStatsService taskStatsService;

    public StatsController(TaskStatsService taskStatsService) {
        this.taskStatsService = taskStatsService;
    }

    @GetMapping
    @Operation(
            summary = "Obtener estadísticas de tareas",
            description = "Retorna el conteo total de tareas, completadas, pendientes y el entorno actual."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estadísticas generadas correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TaskStatsResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno inesperado del servidor",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ErrorInterno",
                                    value = """
                                            {
                                              "status": 500,
                                              "error": "Error Interno del Servidor",
                                              "message": "Ocurrió un error inesperado en el servidor. Por favor, intente nuevamente más tarde.",
                                              "path": "/api/v1/stats",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public TaskStatsResponse getStats() {
        return taskStatsService.calculateStats();
    }
}
