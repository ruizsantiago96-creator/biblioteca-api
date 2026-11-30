package com.biblioteca.bibliotecaapi.controller;

import com.biblioteca.bibliotecaapi.dto.LibroRequest;
import com.biblioteca.bibliotecaapi.model.Libro;
import com.biblioteca.bibliotecaapi.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Libros", description = "Catálogo completo de libros de la biblioteca")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping
    @Operation(summary = "Listar libros", description = "Obtiene todos los libros del catálogo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content)
    })
    public ResponseEntity<List<Libro>> listar() {
        return ResponseEntity.ok(libroService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar libro por ID", description = "Devuelve un libro específico por su identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Libro encontrado"),
        @ApiResponse(responseCode = "400", description = "ID inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<Libro> buscarPorId(
            @Parameter(description = "ID del libro", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(libroService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear libro", description = "Registra un nuevo libro en el catálogo")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Libro creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "409", description = "ISBN duplicado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<Libro> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del libro a registrar",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LibroRequest.class),
                            examples = @ExampleObject(
                                    name = "Ejemplo Libro",
                                    value = """
                                            {
                                              "isbn": "978-0134685991",
                                              "titulo": "Effective Java",
                                              "autor": "Joshua Bloch",
                                              "stockDisponible": 5
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar libro", description = "Modifica los datos de un libro existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Libro actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "409", description = "ISBN duplicado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<Libro> actualizar(
            @Parameter(description = "ID del libro a actualizar", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nuevos datos del libro",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LibroRequest.class),
                            examples = @ExampleObject(
                                    name = "Actualizar Libro",
                                    value = """
                                            {
                                              "isbn": "978-0134685991",
                                              "titulo": "Effective Java (3rd Edition)",
                                              "autor": "Joshua Bloch",
                                              "stockDisponible": 8
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody LibroRequest request) {
        return ResponseEntity.ok(libroService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar libro", description = "Elimina un libro del catálogo por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Libro eliminado", content = @Content),
        @ApiResponse(responseCode = "400", description = "ID inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Libro no encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "409", description = "El libro está asociado a un préstamo",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del libro a eliminar", example = "1") @PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
