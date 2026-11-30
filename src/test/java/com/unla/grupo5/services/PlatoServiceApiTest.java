package com.unla.grupo5.services;

import com.unla.grupo5.dtos.PlatoCreateRequestDTO;
import com.unla.grupo5.dtos.PlatoResponseDTO;
import com.unla.grupo5.entities.Plato;
import com.unla.grupo5.entities.UnidadDeVenta;
import com.unla.grupo5.exceptions.RecursoNoEncontradoException;
import com.unla.grupo5.repositories.PlatoRepository;
import com.unla.grupo5.repositories.UnidadDeVentaRepository;
import com.unla.grupo5.services.impl.PlatoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlatoServiceApiTest {

    @Mock
    private PlatoRepository platoRepository;
    @Mock
    private UnidadDeVentaRepository unidadDeVentaRepository;
    @InjectMocks
    private PlatoService platoService;

    private UnidadDeVenta unidad;

    @BeforeEach
    void setUp() {
        unidad = new UnidadDeVenta();
        unidad.setId(1L);
        unidad.setNombreComercial("La Parrilla");
    }

    private PlatoCreateRequestDTO dto(String nombre, Double precio, Double costo, Long idUdv) {
        PlatoCreateRequestDTO dto = new PlatoCreateRequestDTO();
        dto.setNombre(nombre);
        dto.setPrecio(precio);
        dto.setCostoProduccion(costo);
        dto.setIdUnidadDeVenta(idUdv);
        return dto;
    }

    @Test
    void registrarPlatoApi_guardaYDevuelveDto() {
        when(unidadDeVentaRepository.findById(1L)).thenReturn(Optional.of(unidad));
        when(platoRepository.existsByNombreIgnoreCaseAndUnidadDeVentaId("Milanesa", 1L)).thenReturn(false);
        when(platoRepository.save(any(Plato.class))).thenAnswer(inv -> {
            Plato p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PlatoResponseDTO res = platoService.registrarPlatoApi(dto("  Milanesa ", 8500.0, 3200.0, 1L));

        assertEquals(10L, res.getId());
        assertEquals("Milanesa", res.getNombre());
        assertEquals(8500.0, res.getPrecio());
        assertEquals(3200.0, res.getCostoProduccion());
        assertEquals(1L, res.getIdUnidadDeVenta());
        assertEquals("La Parrilla", res.getNombreUnidadDeVenta());
    }

    @Test
    void registrarPlatoApi_unidadInexistente_lanzaNoEncontrado() {
        when(unidadDeVentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> platoService.registrarPlatoApi(dto("Milanesa", 100.0, 10.0, 99L)));
        verify(platoRepository, never()).save(any());
    }

    @Test
    void registrarPlatoApi_nombreRepetidoEnLaUnidad_lanzaIllegalArgument() {
        when(unidadDeVentaRepository.findById(1L)).thenReturn(Optional.of(unidad));
        when(platoRepository.existsByNombreIgnoreCaseAndUnidadDeVentaId("Milanesa", 1L)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> platoService.registrarPlatoApi(dto("Milanesa", 100.0, 10.0, 1L)));
        assertTrue(ex.getMessage().contains("Ya existe un plato"));
        verify(platoRepository, never()).save(any());
    }

    @Test
    void buscarPlatosApi_normalizaNombreYPasaFiltros() {
        Plato p = new Plato();
        p.setId(1L);
        p.setNombre("Milanesa");
        p.setPrecio(5000);
        p.setUnidadDeVenta(unidad);
        when(platoRepository.buscarConFiltros("mila", 1L, 1000.0, 9000.0)).thenReturn(List.of(p));

        List<PlatoResponseDTO> res = platoService.buscarPlatosApi("  mila ", 1L, 1000.0, 9000.0);

        assertEquals(1, res.size());
        assertEquals("Milanesa", res.get(0).getNombre());
    }

    @Test
    void buscarPlatosApi_nombreEnBlancoSeTrataComoSinFiltro() {
        when(platoRepository.buscarConFiltros(null, null, null, null)).thenReturn(List.of());

        assertTrue(platoService.buscarPlatosApi("   ", null, null, null).isEmpty());
        verify(platoRepository).buscarConFiltros(null, null, null, null);
    }

    @Test
    void buscarPlatosApi_minimoMayorAlMaximo_lanzaIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> platoService.buscarPlatosApi(null, null, 500.0, 100.0));
        verifyNoInteractions(platoRepository);
    }

    @Test
    void buscarPlatosApi_preciosNegativos_lanzaIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> platoService.buscarPlatosApi(null, null, -1.0, null));
        assertThrows(IllegalArgumentException.class, () -> platoService.buscarPlatosApi(null, null, null, -1.0));
    }
}
