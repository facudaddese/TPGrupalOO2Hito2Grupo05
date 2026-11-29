package com.unla.grupo5.controllers.api;

import com.unla.grupo5.dtos.PlatoCreateRequestDTO;
import com.unla.grupo5.dtos.PlatoResponseDTO;
import com.unla.grupo5.services.PlatoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platos")
@Tag(name = "Platos", description = "Gestión REST de platos de las unidades de venta de Epicentro Gourmet")
public class PlatoRestController {

    @Autowired
    private PlatoService platoService;

    @Operation(
            summary = "Dar de alta un plato",
            description = "Crea un plato asociado a una unidad de venta. El nombre es obligatorio y único dentro de la unidad, el precio debe ser mayor a 0 y el costo de producción no puede ser negativo."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Plato creado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = PlatoResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos (nombre vacío, precio <= 0, costo negativo, falta la unidad) o nombre repetido en la unidad",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Unidad de venta no encontrada",
                    content = @Content(mediaType = "application/json")
            )
    })
    @PostMapping
    public ResponseEntity<PlatoResponseDTO> altaPlato(@Valid @RequestBody PlatoCreateRequestDTO dto) {
        PlatoResponseDTO creado = platoService.registrarPlatoApi(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @Operation(
            summary = "Buscar platos con filtros opcionales",
            description = "Filtra por nombre (coincidencia parcial, sin distinguir mayúsculas), unidad de venta y rango de precio. Si no se envía ningún filtro devuelve todos los platos."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Listado de platos obtenido correctamente",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = PlatoResponseDTO.class)))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Rango de precios inválido (negativo o mínimo mayor al máximo)",
                    content = @Content(mediaType = "application/json")
            )
    })
    @GetMapping("/buscar")
    public ResponseEntity<List<PlatoResponseDTO>> buscarPlatos(
            @Parameter(description = "Coincidencia parcial por nombre", example = "milanesa")
            @RequestParam(required = false) String nombre,
            @Parameter(description = "ID de la unidad de venta", example = "1")
            @RequestParam(required = false) Long idUnidadDeVenta,
            @Parameter(description = "Precio mínimo (inclusive)", example = "1000")
            @RequestParam(required = false) Double precioMinimo,
            @Parameter(description = "Precio máximo (inclusive)", example = "10000")
            @RequestParam(required = false) Double precioMaximo) {

        return ResponseEntity.ok(platoService.buscarPlatosApi(nombre, idUnidadDeVenta, precioMinimo, precioMaximo));
    }
}
