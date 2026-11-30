package com.unla.grupo5.dtos;

import com.unla.grupo5.entities.Plato;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Respuesta de la API REST de platos
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Plato devuelto por la API")
public class PlatoResponseDTO {

    @Schema(example = "12")
    private Long id;
    @Schema(example = "Milanesa con papas")
    private String nombre;
    @Schema(example = "8500.0")
    private double precio;
    @Schema(example = "3200.0")
    private double costoProduccion;
    @Schema(example = "1")
    private Long idUnidadDeVenta;
    @Schema(example = "La Parrilla de Juan")
    private String nombreUnidadDeVenta;

    public static PlatoResponseDTO fromEntity(Plato plato) {
        PlatoResponseDTO dto = new PlatoResponseDTO();
        dto.setId(plato.getId());
        dto.setNombre(plato.getNombre());
        dto.setPrecio(plato.getPrecio());
        dto.setCostoProduccion(plato.getCostoProduccion());
        if (plato.getUnidadDeVenta() != null) {
            dto.setIdUnidadDeVenta(plato.getUnidadDeVenta().getId());
            dto.setNombreUnidadDeVenta(plato.getUnidadDeVenta().getNombreComercial());
        }
        return dto;
    }
}
