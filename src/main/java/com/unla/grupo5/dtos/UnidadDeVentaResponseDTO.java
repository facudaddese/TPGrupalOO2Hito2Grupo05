package com.unla.grupo5.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Representación de salida de una Unidad de Venta")
public class UnidadDeVentaResponseDTO {

    @Schema(example = "5")
    private Long id;

    @Schema(example = "La Parrilla del Sur")
    private String nombreComercial;

    @Schema(example = "FT-001")
    private String codigo;

    @Schema(example = "18")
    private Integer superficie;

    @Schema(example = "FOOD_TRUCK")
    private String tipo;

    @Schema(example = "1")
    private Long idFestival;

    @Schema(example = "2")
    private Long idResponsable;

    // Campos propios de FoodTruck
    @Schema(example = "AB123CD")
    private String patente;

    @Schema(example = "true")
    private Boolean conexion;

    // Campos propios de PuestoDesarmable
    @Schema(example = "null")
    private Integer cantidadCarpas;

    @Schema(example = "null")
    private Double tiempoMontaje;
}
