package com.unla.grupo5.controllers.api;

import com.unla.grupo5.dtos.PedidoRequestDTO;
import com.unla.grupo5.dtos.PedidoResponseDTO;
import com.unla.grupo5.dtos.StaffResponseDTO;
import com.unla.grupo5.entities.Pedido;
import com.unla.grupo5.services.PedidoService;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Gestión REST de pedidos realizados en Epicentro Gourmet")
public class PedidoRestController {

    @Autowired
    private PedidoService pedidoService;

    @PostMapping
    @Operation(
            summary = "Registrar un pedido",
            description = "Registra un pedido con una unidad de venta y una lista de platos con sus cantidades."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Pedido registrado correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Los datos enviados no son válidos",
                    content = @Content(mediaType = "application/json")

            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Unidad de Venta o plato no encontrado",
                    content = @Content(mediaType = "application/json")
            )
    })
    public ResponseEntity<PedidoResponseDTO> registrarPedido(@Valid @RequestBody PedidoRequestDTO dto) {
            Pedido pedido = pedidoService.registrarPedido(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(PedidoResponseDTO.desde(pedido));

    }

    @Operation(
            summary = "Buscar pedidos con filtros incluidos",
            description = "Permite filtrar pedidos "
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Listado de pedidos obtenido correctamente",
                    content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = StaffResponseDTO.class)))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parámetro inválido",
                    content = @Content(mediaType = "application/json")
            )
    })

    @GetMapping("/buscar")
    public ResponseEntity<List<PedidoResponseDTO>> buscarPedidos(
            @Parameter(description = "Fecha inicial", example = "2026-10-22")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @Parameter(description = "Fecha final", example = "2026-10-28")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,

            @Parameter(description = "Identificador del festival", example = "1")
            @RequestParam(required = false)
            Long idFestival,

            @Parameter(description = "Identificador de la unidad de venta", example = "2")
            @RequestParam(required = false)
            Long idUnidadDeVenta,

            @Parameter(description = "Importe mínimo", example = "10000")
            @RequestParam(required = false)
            Double importeMinimo,

            @Parameter(description = "Importe máximo", example = "50000")
            @RequestParam(required = false)
            Double importeMaximo,

            @Parameter(description = "Ordenamiento por importe total: ASC (menor a mayor), DESC (mayor a menor)", example = "DESC", schema = @Schema(allowableValues = {"ASC", "DESC"}))
            @RequestParam(required = false)
            String ordenTotal
    ) {

        List<Pedido> pedidos = pedidoService.buscarPedidos(fechaDesde, fechaHasta, idFestival, idUnidadDeVenta, importeMinimo, importeMaximo, ordenTotal);

        List<PedidoResponseDTO> respuesta = pedidos.stream()
                .map(PedidoResponseDTO::desde)
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{idPedido}")
    @Operation(
            summary = "Consultar detalle de un pedido por ID",
            description = "Obtiene toda la información de un pedido mediante su identificador, incluyendo unidad de venta, festival y platos solicitados."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pedido encontrado correctamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = PedidoResponseDTO.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No existe un pedido con el identificador indicado"
            )
    })
    public ResponseEntity<PedidoResponseDTO> buscarDetallePedido(

            @Parameter(
                    description = "Identificador del pedido",
                    example = "15"
            )
            @PathVariable Long idPedido
    ) {

        Pedido pedido = pedidoService.buscarDetallePorId(idPedido);
        return ResponseEntity.ok(PedidoResponseDTO.desde(pedido));
    }

}
