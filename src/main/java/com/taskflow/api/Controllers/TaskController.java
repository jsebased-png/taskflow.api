package com.taskflow.api.Controllers;

import com.taskflow.api.Services.TaskService;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tareas", description = "Endpoints para la gestión del ciclo de vida de tareas en TaskFlow API")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    @Operation(
            summary = "Listar tareas",
            description = "Obtiene el listado de tareas registradas, permitiendo filtrar opcionalmente por estado de completado o coincidencia parcial en el título."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Listado de tareas obtenido correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = TaskResponseDTO.class))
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
                                              "path": "/api/v1/tasks",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks(
            @Parameter(description = "Filtrar por estado de completado (true = completadas, false = pendientes)", example = "false")
            @RequestParam(required = false) Boolean completed,
            @Parameter(description = "Texto a buscar dentro del título de la tarea (insensible a mayúsculas/minúsculas)", example = "Swagger")
            @RequestParam(required = false) String search,
            @Parameter(description = "Alias alternativo de búsqueda por título (usado si 'search' no se envía)", example = "Spring")
            @RequestParam(required = false) String title
    ) {
        String query = (search != null && !search.isBlank()) ? search : title;
        List<TaskResponseDTO> tasks = taskService.getAllTasks(completed, query);
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener tarea por ID",
            description = "Busca una tarea específica a partir de su identificador único."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tarea encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TaskResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró ninguna tarea con el ID especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "TareaNoEncontrada",
                                    value = """
                                            {
                                              "status": 404,
                                              "error": "Recurso No Encontrado",
                                              "message": "Tarea no encontrada con ID: 99999",
                                              "path": "/api/v1/tasks/99999",
                                              "timestamp": "2026-12-02T19:21:24.8651536"
                                            }
                                            """
                            )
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
                                              "path": "/api/v1/tasks/1",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @Parameter(description = "ID de la tarea a consultar", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @PostMapping
    @Operation(
            summary = "Crear una nueva tarea",
            description = "Registra una nueva tarea en el sistema y devuelve la cabecera Location con la URI del recurso creado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Tarea creada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TaskResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación en los campos enviados",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ErrorValidacionTarea",
                                    value = """
                                            {
                                              "status": 400,
                                              "error": "Error de Validación",
                                              "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                              "path": "/api/v1/tasks",
                                              "timestamp": "2026-12-02T19:21:24.4605369",
                                              "validationErrors": {
                                                "title": "El título debe tener entre 3 y 100 caracteres; El título de la tarea no puede estar vacío"
                                              }
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno inesperado del servidor (por ejemplo, JSON malformado)",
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
                                              "path": "/api/v1/tasks",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        TaskResponseDTO createdTask = taskService.createTask(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTask.id())
                .toUri();

        return ResponseEntity.created(location).body(createdTask);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar una tarea",
            description = "Actualiza el título y la descripción de una tarea existente."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tarea actualizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TaskResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación en los campos enviados",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ErrorValidacionTarea",
                                    value = """
                                            {
                                              "status": 400,
                                              "error": "Error de Validación",
                                              "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                              "path": "/api/v1/tasks/1",
                                              "timestamp": "2026-12-02T19:21:24.4605369",
                                              "validationErrors": {
                                                "title": "El título debe tener entre 3 y 100 caracteres"
                                              }
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró ninguna tarea con el ID especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "TareaNoEncontrada",
                                    value = """
                                            {
                                              "status": 404,
                                              "error": "Recurso No Encontrado",
                                              "message": "Tarea no encontrada con ID: 99999",
                                              "path": "/api/v1/tasks/99999",
                                              "timestamp": "2026-12-02T19:21:24.8651536"
                                            }
                                            """
                            )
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
                                              "path": "/api/v1/tasks/1",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> updateTask(
            @Parameter(description = "ID de la tarea a actualizar", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO requestDTO
    ) {
        return ResponseEntity.ok(taskService.updateTask(id, requestDTO));
    }

    @PatchMapping("/{id}/complete")
    @Operation(
            summary = "Marcar tarea como completada",
            description = "Actualiza el estado de la tarea indicada a completada (completed = true)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Tarea marcada como completada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TaskResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró ninguna tarea con el ID especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "TareaNoEncontrada",
                                    value = """
                                            {
                                              "status": 404,
                                              "error": "Recurso No Encontrado",
                                              "message": "Tarea no encontrada con ID: 99999",
                                              "path": "/api/v1/tasks/99999/complete",
                                              "timestamp": "2026-12-02T19:21:24.8651536"
                                            }
                                            """
                            )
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
                                              "path": "/api/v1/tasks/1/complete",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<TaskResponseDTO> markAsCompleted(
            @Parameter(description = "ID de la tarea a completar", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(taskService.markAsCompleted(id));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar una tarea",
            description = "Elimina permanentemente una tarea existente según su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Tarea eliminada exitosamente",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró ninguna tarea con el ID especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "TareaNoEncontrada",
                                    value = """
                                            {
                                              "status": 404,
                                              "error": "Recurso No Encontrado",
                                              "message": "Tarea no encontrada con ID: 99999",
                                              "path": "/api/v1/tasks/99999",
                                              "timestamp": "2026-12-02T19:21:24.8651536"
                                            }
                                            """
                            )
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
                                              "path": "/api/v1/tasks/1",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<Void> deleteTask(
            @Parameter(description = "ID de la tarea a eliminar", example = "1")
            @PathVariable Long id
    ) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
