package com.unla.grupo5.controllers.api;

import com.unla.grupo5.dtos.RentabilidadNetaDTO;
import com.unla.grupo5.services.UnidadDeVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reportes")
@Tag(name = "Reportes", description = "Gestión REST de reportes realizados para Epicentro Gourmet")
public class ReporteRestController {

    @Autowired
    private UnidadDeVentaService unidadDeVentaService;

    @GetMapping("/rentabilidad")
    @Operation(
            summary = "Consultar rentabilidad neta",
            description = "Calcula la rentabilidad neta de una unidad de venta durante un período determinado de un festival."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Rentabilidad calculada correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RentabilidadNetaDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Los parámetros enviados no son válidos",
                    content = @Content(mediaType = "application/json")
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "El festival o la unidad de venta no existen",
                    content = @Content(mediaType = "application/json")
            )
    })
    public ResponseEntity<RentabilidadNetaDTO> obtenerRentabilidad(

            @Parameter(description = "Identificador del festival", example = "1")
            @RequestParam("idFestival")
            Long idFestival,

            @Parameter(description = "Identificador de la unidad de venta", example = "2")
            @RequestParam("idUnidadDeVenta")
            Long idUnidadDeVenta,

            @Parameter(description = "Fecha inicial del período", example = "2026-10-15")
            @RequestParam("fechaDesde")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @Parameter(description = "Fecha final del período", example = "2026-10-28")
            @RequestParam("fechaHasta")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta
    ) {

        RentabilidadNetaDTO resultado = unidadDeVentaService.obtenerRentabilidadNeta(idFestival, idUnidadDeVenta, fechaDesde, fechaHasta);
        return ResponseEntity.ok(resultado);
    }

}
