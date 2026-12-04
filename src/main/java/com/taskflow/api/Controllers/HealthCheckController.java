package com.taskflow.api.Controllers;

import com.taskflow.api.dto.ErrorResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Salud", description = "Endpoints de verificación de estado y conectividad del servicio")
public class HealthCheckController {

    @GetMapping
    @Operation(
            summary = "Verificar estado del servicio",
            description = "Retorna el estado operativo del servicio (UP), su nombre y la fecha/hora actual."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Servicio operativo"),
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
                                              "path": "/api/v1/health",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public Map<String, Object> checkHealth() {
        return Map.of(
                "status", "UP",
                "service", "Taskflow API",
                "timestamp", LocalDateTime.now()
        );
    }

    @GetMapping("/mensaje")
    @Operation(
            summary = "Eco de mensaje",
            description = "Devuelve el texto enviado en el parámetro 'mensaje' para validar conectividad básica."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mensaje retornado correctamente"),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno inesperado del servidor (por ejemplo, si falta el parámetro requerido 'mensaje')",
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
                                              "path": "/api/v1/health/mensaje",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public String Mensaje(
            @Parameter(description = "Mensaje de prueba a retornar", example = "Hola TaskFlow")
            @RequestParam String mensaje
    ) {
        return mensaje;
    }
}
