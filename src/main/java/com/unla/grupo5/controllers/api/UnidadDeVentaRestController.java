package com.unla.grupo5.controllers.api;

import com.unla.grupo5.dtos.UnidadDeVentaCreateRequestDTO;
import com.unla.grupo5.dtos.UnidadDeVentaResponseDTO;
import com.unla.grupo5.services.UnidadDeVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/unidades-venta")
@Tag(name = "Unidades de Venta", description = "API REST para gestión y búsqueda de Unidades de Venta")
public class UnidadDeVentaRestController {

    private final UnidadDeVentaService unidadDeVentaService;

    public UnidadDeVentaRestController(UnidadDeVentaService unidadDeVentaService) {
        this.unidadDeVentaService = unidadDeVentaService;
    }

    @PostMapping
    @Operation(
            summary = "Crear una unidad de venta",
            description = "Crea un Food Truck o un Puesto Desarmable validando sus datos comunes y específicos del subtipo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unidad de venta creada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio incumplida"),
            @ApiResponse(responseCode = "404", description = "Festival o responsable no encontrado")
    })
    public ResponseEntity<UnidadDeVentaResponseDTO> crearUnidad(
            @Valid @RequestBody UnidadDeVentaCreateRequestDTO request) {
        UnidadDeVentaResponseDTO creada = unidadDeVentaService.crearUnidadApi(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping("/buscar")
    @Operation(
            summary = "Buscar unidades de venta con filtros",
            description = "Filtra unidades de venta por nombre, tipo, rango de superficie e ID de responsable."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado filtrado de unidades de venta"),
            @ApiResponse(responseCode = "400", description = "Parámetros de búsqueda o rango de superficie inválidos")
    })
    public ResponseEntity<List<UnidadDeVentaResponseDTO>> buscarUnidades(
            @Parameter(description = "Parte del nombre comercial", example = "Parrilla")
            @RequestParam(required = false) String nombre,

            @Parameter(description = "Tipo de unidad: FOOD_TRUCK o PUESTO_DESARMABLE", example = "FOOD_TRUCK")
            @RequestParam(required = false) String tipo,

            @Parameter(description = "Superficie mínima en m2", example = "10")
            @RequestParam(required = false) Integer superficieMinima,

            @Parameter(description = "Superficie máxima en m2", example = "30")
            @RequestParam(required = false) Integer superficieMaxima,

            @Parameter(description = "ID del usuario responsable", example = "2")
            @RequestParam(required = false) Long idResponsable) {

        List<UnidadDeVentaResponseDTO> resultados = unidadDeVentaService.buscarUnidadesApi(
                nombre, tipo, superficieMinima, superficieMaxima, idResponsable
        );
        return ResponseEntity.ok(resultados);
    }
}