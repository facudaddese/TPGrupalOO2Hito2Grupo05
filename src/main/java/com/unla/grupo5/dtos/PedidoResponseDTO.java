package com.unla.grupo5.dtos;

import com.unla.grupo5.entities.Pedido;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public class PedidoResponseDTO {

    private Long id;
    private LocalDate fecha;
    private double total;
    private Long idUnidadVenta;
    private Long idFestival;
    private String nombreFestival;
    private List<ItemPedidoResponseDTO> items;

    public static PedidoResponseDTO desde(Pedido pedido) {

        List<ItemPedidoResponseDTO> items =
                pedido.getListaItems().stream()
                        .map(item -> new ItemPedidoResponseDTO(
                                item.getPlato().getNombre(),
                                item.getCantidad(),
                                item.getPlato().getPrecio(),
                                item.getPlato().getPrecio() * item.getCantidad()
                        ))
                        .collect(Collectors.toList());

        return new PedidoResponseDTO(pedido.getId(), pedido.getFecha(), pedido.getTotal(), pedido.getUnidadDeVenta().getId(),pedido.getIdFestivalPedido(),pedido.getNombreFestivalPedido(), items);
    }
}
