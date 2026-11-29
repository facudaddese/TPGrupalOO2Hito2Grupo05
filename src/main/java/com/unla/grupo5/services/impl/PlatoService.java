package com.unla.grupo5.services.impl;

import com.unla.grupo5.dtos.PlatoCreateRequestDTO;
import com.unla.grupo5.dtos.PlatoDTO;
import com.unla.grupo5.dtos.PlatoResponseDTO;
import com.unla.grupo5.exceptions.RecursoNoEncontradoException;
import com.unla.grupo5.dtos.PlatoModificarDTO;
import com.unla.grupo5.dtos.PlatoRequestDTO;
import com.unla.grupo5.entities.Plato;
import com.unla.grupo5.entities.UnidadDeVenta;
import com.unla.grupo5.repositories.PlatoRepository;
import com.unla.grupo5.repositories.UnidadDeVentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PlatoService implements com.unla.grupo5.services.PlatoService {

    @Autowired
    private PlatoRepository platoRepository;

    @Autowired
    private UnidadDeVentaRepository unidadDeVentaRepository;

    // Alta de un plato asociado a una unidad de venta
    @Override
    @Transactional
    public Plato registrarPlato(PlatoRequestDTO dto) {
        // La unidad de venta elegida tiene que existir
        UnidadDeVenta unidad = unidadDeVentaRepository.findById(dto.getIdUnidadVenta())
                .orElseThrow(() -> new IllegalArgumentException("La unidad de venta seleccionada no existe."));

        // El nombre no puede repetirse dentro de la misma unidad
        if (platoRepository.existsByNombreIgnoreCaseAndUnidadDeVentaId(dto.getNombre().trim(), unidad.getId())) {
            throw new IllegalArgumentException("Ya existe un plato llamado " + dto.getNombre().trim() + " en esta unidad de venta.");
        }

        Plato plato = new Plato();
        plato.setNombre(dto.getNombre().trim());
        plato.setPrecio(dto.getPrecio());
        plato.setCostoProduccion(dto.getCostoProduccion());
        plato.setUnidadDeVenta(unidad);

        return platoRepository.save(plato);
    }

    // Busca un plato por su id; si no existe avisa con un mensaje claro
    @Override
    @Transactional(readOnly = true)
    public Plato buscarPorId(Long id) {
        return platoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El plato no existe con el ID: " + id));
    }

    // Modifica nombre, precio y costo de producción. La unidad de venta no cambia.
    @Override
    @Transactional
    public Plato modificarPlato(Long id, PlatoModificarDTO dto) {
        Plato plato = buscarPorId(id);

        // El nombre no puede coincidir con el de OTRO plato de la misma unidad
        // (se excluye el propio plato para poder guardar sin cambiar el nombre)
        if (platoRepository.existsByNombreIgnoreCaseAndUnidadDeVentaIdAndIdNot(
                dto.getNombre().trim(), plato.getUnidadDeVenta().getId(), id)) {
            throw new IllegalArgumentException("Ya existe otro plato llamado " + dto.getNombre().trim() + " en esta unidad de venta.");
        }

        plato.setNombre(dto.getNombre().trim());
        plato.setPrecio(dto.getPrecio());
        plato.setCostoProduccion(dto.getCostoProduccion());

        return platoRepository.save(plato);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Plato> traerPorUnidad(Long idUnidadVenta) {
        return platoRepository.findByUnidadDeVentaId(idUnidadVenta);
    }

    // Alta desde la API REST
    @Override
    @Transactional
    public PlatoResponseDTO registrarPlatoApi(PlatoCreateRequestDTO dto) {
        UnidadDeVenta unidad = unidadDeVentaRepository.findById(dto.getIdUnidadDeVenta())
                .orElseThrow(() -> new RecursoNoEncontradoException("Unidad de venta", dto.getIdUnidadDeVenta()));

        String nombre = dto.getNombre().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (platoRepository.existsByNombreIgnoreCaseAndUnidadDeVentaId(nombre, unidad.getId())) {
            throw new IllegalArgumentException("Ya existe un plato llamado " + nombre + " en esta unidad de venta.");
        }

        Plato plato = new Plato();
        plato.setNombre(nombre);
        plato.setPrecio(dto.getPrecio());
        plato.setCostoProduccion(dto.getCostoProduccion());
        plato.setUnidadDeVenta(unidad);

        return PlatoResponseDTO.fromEntity(platoRepository.save(plato));
    }

    // Búsqueda desde la API REST: nombre parcial, unidad y rango de precio (todos opcionales)
    @Override
    @Transactional(readOnly = true)
    public List<PlatoResponseDTO> buscarPlatosApi(String nombre, Long idUnidadDeVenta, Double precioMinimo, Double precioMaximo) {
        String nombreFiltro = (nombre != null && !nombre.isBlank()) ? nombre.trim() : null;

        if (precioMinimo != null && precioMinimo < 0) {
            throw new IllegalArgumentException("El precio mínimo no puede ser negativo.");
        }
        if (precioMaximo != null && precioMaximo < 0) {
            throw new IllegalArgumentException("El precio máximo no puede ser negativo.");
        }
        if (precioMinimo != null && precioMaximo != null && precioMinimo > precioMaximo) {
            throw new IllegalArgumentException("El precio mínimo no puede ser mayor al precio máximo.");
        }

        return platoRepository.buscarConFiltros(nombreFiltro, idUnidadDeVenta, precioMinimo, precioMaximo)
                .stream()
                .map(PlatoResponseDTO::fromEntity)
                .toList();
    }

    // Plato estrella: el plato de la unidad que aparece en más pedidos dentro del festival
    @Override
    @Transactional(readOnly = true)
    public PlatoDTO obtenerPlatoEstrella(Long idUnidadVenta, Long idFestival) {
        UnidadDeVenta unidad = unidadDeVentaRepository.findById(idUnidadVenta)
                .orElseThrow(() -> new IllegalArgumentException("La unidad de venta no existe."));

        // La unidad tiene que participar del festival indicado
        if (unidad.getFestival() == null || !unidad.getFestival().getId().equals(idFestival)) {
            throw new IllegalArgumentException("La unidad de venta no participa del festival seleccionado.");
        }

        List<PlatoDTO> ranking = platoRepository.rankingPlatosPorPedidos(idUnidadVenta, idFestival);

        // Si la unidad todavía no tiene pedidos no hay plato estrella
        return ranking.isEmpty() ? null : ranking.get(0);
    }
}
