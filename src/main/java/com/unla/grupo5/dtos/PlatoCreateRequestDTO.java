package com.unla.grupo5.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Cuerpo del POST /api/platos
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos para dar de alta un plato asociado a una unidad de venta")
public class PlatoCreateRequestDTO {

    @Schema(description = "Nombre del plato (único dentro de la unidad de venta)", example = "Milanesa con papas", maxLength = 100)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @Schema(description = "Precio de venta, mayor a 0", example = "8500.0")
    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0")
    private Double precio;

    @Schema(description = "Costo de producción, mayor o igual a 0", example = "3200.0")
    @NotNull(message = "El costo de producción es obligatorio")
    @PositiveOrZero(message = "El costo de producción no puede ser negativo")
    private Double costoProduccion;

    @Schema(description = "ID de la unidad de venta a la que pertenece el plato", example = "1")
    @NotNull(message = "El ID de la unidad de venta es obligatorio")
    private Long idUnidadDeVenta;
}
