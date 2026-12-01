package com.unla.grupo5.services;

import com.unla.grupo5.dtos.PedidoRequestDTO;
import com.unla.grupo5.entities.Pedido;

import java.time.LocalDate;
import java.util.List;

public interface PedidoService {
    Pedido registrarPedido(PedidoRequestDTO dto);

    List<Pedido> traerPorUnidad(Long idUnidadVenta);

    List<Pedido> traerPorUnidadConItems(Long idUnidadVenta);

    List<Pedido> buscarPedidos(LocalDate fechaDesde, LocalDate fechaHasta, Long idFestival, Long idUnidadDeVenta, Double importeMinimo, Double importeMaximo, String ordenTotal);

    Pedido buscarDetallePorId(Long idPedido);

}