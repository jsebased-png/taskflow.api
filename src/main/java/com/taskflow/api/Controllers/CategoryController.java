package com.taskflow.api.Controllers;

import com.taskflow.api.Services.CategoryService;
import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.dto.ErrorResponseDTO;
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
@RequestMapping("/api/v1/categories")
@Tag(name = "Categorías", description = "Endpoints para la gestión de categorías de tareas")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(
            summary = "Listar categorías",
            description = "Obtiene el listado completo de categorías registradas en el sistema."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Listado de categorías obtenido correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CategoryResponseDTO.class))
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
                                              "path": "/api/v1/categories",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener categoría por ID",
            description = "Busca y retorna una categoría específica a partir de su identificador único."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría encontrada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoryResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró ninguna categoría con el ID especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "CategoriaNoEncontrada",
                                    value = """
                                            {
                                              "status": 404,
                                              "error": "Recurso No Encontrado",
                                              "message": "Categoría no encontrada con ID: 99999",
                                              "path": "/api/v1/categories/99999",
                                              "timestamp": "2026-12-02T19:21:24.9107779"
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
                                              "path": "/api/v1/categories/1",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<CategoryResponseDTO> getCategoryById(
            @Parameter(description = "ID de la categoría a consultar", example = "1")
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @PostMapping
    @Operation(
            summary = "Crear una nueva categoría",
            description = "Registra una nueva categoría validando que no exista otra con el mismo nombre (insensible a mayúsculas/minúsculas) y retorna la cabecera Location."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Categoría creada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoryResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación en los campos enviados",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "ErrorValidacionCategoria",
                                    value = """
                                            {
                                              "status": 400,
                                              "error": "Error de Validación",
                                              "message": "Uno o más campos enviados en la solicitud contienen valores inválidos.",
                                              "path": "/api/v1/categories",
                                              "timestamp": "2026-12-02T19:21:24.6902724",
                                              "validationErrors": {
                                                "name": "El nombre de la categoría no puede estar vacío"
                                              }
                                            }
                                            """
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflicto: ya existe una categoría registrada con ese nombre",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "CategoriaDuplicada",
                                    value = """
                                            {
                                              "status": 409,
                                              "error": "Conflicto de Recurso",
                                              "message": "Ya existe una categoría registrada con el nombre: trabajo",
                                              "path": "/api/v1/categories",
                                              "timestamp": "2026-12-02T19:21:25.3309581"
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
                                              "path": "/api/v1/categories",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<CategoryResponseDTO> createCategory(@Valid @RequestBody CategoryRequestDTO requestDTO) {
        CategoryResponseDTO createdCategory = categoryService.createCategory(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdCategory.id())
                .toUri();

        return ResponseEntity.created(location).body(createdCategory);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar una categoría",
            description = "Elimina permanentemente una categoría existente según su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Categoría eliminada exitosamente",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No se encontró ninguna categoría con el ID especificado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "CategoriaNoEncontrada",
                                    value = """
                                            {
                                              "status": 404,
                                              "error": "Recurso No Encontrado",
                                              "message": "Categoría no encontrada con ID: 99999",
                                              "path": "/api/v1/categories/99999",
                                              "timestamp": "2026-12-02T19:21:24.9107779"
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
                                              "path": "/api/v1/categories/1",
                                              "timestamp": "2026-12-02T19:21:37.4263017"
                                            }
                                            """
                            )
                    )
            )
    })
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "ID de la categoría a eliminar", example = "1")
            @PathVariable Long id
    ) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
