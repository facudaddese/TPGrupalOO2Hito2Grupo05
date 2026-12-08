package com.unla.grupo5.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Datos requeridos para crear una Unidad de Venta (Food Truck o Puesto Desarmable)")
public class UnidadDeVentaCreateRequestDTO {

    @NotBlank(message = "El nombre comercial es obligatorio")
    @Schema(description = "Nombre comercial de la unidad de venta", example = "La Parrilla del Sur")
    private String nombreComercial;

    @NotNull(message = "La superficie es obligatoria")
    @Min(value = 1, message = "La superficie debe ser mayor a 0")
    @Schema(description = "Superficie ocupada en metros cuadrados", example = "18")
    private Integer superficie;

    @NotBlank(message = "El tipo de unidad es obligatorio")
    @Schema(description = "Tipo de unidad: FOOD_TRUCK (o FOODTRUCK) o PUESTO_DESARMABLE", example = "FOOD_TRUCK")
    private String tipo;

    @NotNull(message = "El ID del festival es obligatorio")
    @Schema(description = "ID del festival al que pertenece la unidad", example = "1")
    private Long idFestival;

    @Schema(description = "ID del usuario responsable existente (opcional)", example = "2")
    private Long idResponsable;

    //Campos específicos de FoodTruck
    @Schema(description = "Patente del vehículo (requerida si el tipo es FOOD_TRUCK)", example = "AB123CD")
    private String patente;

    @Schema(description = "Indica si requiere conexión eléctrica", example = "true")
    private Boolean conexion;

    //Campos específicos de PuestoDesarmable
    @Schema(description = "Cantidad de carpas (requerida si el tipo es PUESTO_DESARMABLE)", example = "2")
    private Integer cantidadCarpas;

    @Schema(description = "Tiempo de montaje en minutos (requerido si el tipo es PUESTO_DESARMABLE)", example = "45.0")
    private Double tiempoMontaje;
}
