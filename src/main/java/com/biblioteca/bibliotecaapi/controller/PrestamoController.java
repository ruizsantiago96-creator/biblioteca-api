package com.biblioteca.bibliotecaapi.controller;

import com.biblioteca.bibliotecaapi.dto.PrestamoRequest;
import com.biblioteca.bibliotecaapi.dto.PrestamoResponse;
import com.biblioteca.bibliotecaapi.service.PrestamoService;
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
@RequestMapping("/api/prestamos")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Préstamos", description = "Gestión Maestro-Detalle de préstamos y sus libros asociados")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    @Operation(summary = "Listar préstamos", description = "Obtiene todos los préstamos con sus detalles")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content)
    })
    public ResponseEntity<List<PrestamoResponse>> listar() {
        return ResponseEntity.ok(prestamoService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar préstamo por ID", description = "Devuelve un préstamo y sus libros prestados")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Préstamo encontrado"),
        @ApiResponse(responseCode = "400", description = "ID inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Préstamo no encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<PrestamoResponse> buscarPorId(
            @Parameter(description = "ID del préstamo", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear préstamo (Maestro-Detalle)", description = "Persiste el préstamo y sus detalles mediante la configuración en cascada")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Préstamo y detalles creados"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Algún libro del detalle no existe",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<PrestamoResponse> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "JSON anidado de Préstamo (Maestro) y lista de libros (Detalle)",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PrestamoRequest.class),
                            examples = @ExampleObject(
                                    name = "Ejemplo Maestro-Detalle",
                                    value = """
                                            {
                                              "nombreLector": "Ana García",
                                              "fechaDevolucion": "2026-12-15",
                                              "detalles": [
                                                { "libroId": 1, "cantidad": 1 },
                                                { "libroId": 2, "cantidad": 2 }
                                              ]
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody PrestamoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar préstamo", description = "Actualiza el préstamo y reemplaza sus detalles")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Préstamo actualizado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Préstamo o libro no encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<PrestamoResponse> actualizar(
            @Parameter(description = "ID del préstamo a actualizar", example = "1") @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos actualizados del préstamo y sus detalles",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = PrestamoRequest.class),
                            examples = @ExampleObject(
                                    name = "Actualizar Préstamo",
                                    value = """
                                            {
                                              "nombreLector": "Ana García",
                                              "fechaDevolucion": "2026-12-20",
                                              "detalles": [
                                                { "libroId": 1, "cantidad": 2 }
                                              ]
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody PrestamoRequest request) {
        return ResponseEntity.ok(prestamoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar préstamo", description = "Elimina el préstamo y en cascada todos sus detalles")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Préstamo eliminado", content = @Content),
        @ApiResponse(responseCode = "400", description = "ID inválido",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "401", description = "No autorizado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object"))),
        @ApiResponse(responseCode = "403", description = "Acceso prohibido", content = @Content),
        @ApiResponse(responseCode = "404", description = "Préstamo no encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    })
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del préstamo a eliminar", example = "1") @PathVariable Long id) {
        prestamoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
