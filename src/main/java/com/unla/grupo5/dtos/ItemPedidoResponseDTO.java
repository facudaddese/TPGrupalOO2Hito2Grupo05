package com.unla.grupo5.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ItemPedidoResponseDTO {

    private String nombrePlato;
    private Integer cantidad;
    private double precioUnitario;
    private double subtotal;
}