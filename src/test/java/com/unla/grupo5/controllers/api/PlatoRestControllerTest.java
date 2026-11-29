package com.unla.grupo5.controllers.api;

import com.unla.grupo5.dtos.PlatoCreateRequestDTO;
import com.unla.grupo5.dtos.PlatoResponseDTO;
import com.unla.grupo5.exceptions.RecursoNoEncontradoException;
import com.unla.grupo5.services.PlatoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PlatoRestControllerTest {

    @Mock
    private PlatoService platoService;
    @InjectMocks
    private PlatoRestController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    private static final String BODY_OK =
            "{\"nombre\":\"Milanesa\",\"precio\":8500,\"costoProduccion\":3200,\"idUnidadDeVenta\":1}";

    @Test
    void post_valido_devuelve201() throws Exception {
        when(platoService.registrarPlatoApi(any(PlatoCreateRequestDTO.class)))
                .thenReturn(new PlatoResponseDTO(10L, "Milanesa", 8500, 3200, 1L, "La Parrilla"));

        mockMvc.perform(post("/api/platos").contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Milanesa"))
                .andExpect(jsonPath("$.nombreUnidadDeVenta").value("La Parrilla"));
    }

    @Test
    void post_nombreVacio_devuelve400ConDetalle() throws Exception {
        String body = "{\"nombre\":\"  \",\"precio\":8500,\"costoProduccion\":3200,\"idUnidadDeVenta\":1}";

        mockMvc.perform(post("/api/platos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.nombre").value("El nombre es obligatorio"));
        verifyNoInteractions(platoService);
    }

    @Test
    void post_precioCeroYCostoNegativo_devuelve400() throws Exception {
        String body = "{\"nombre\":\"Pizza\",\"precio\":0,\"costoProduccion\":-5,\"idUnidadDeVenta\":1}";

        mockMvc.perform(post("/api/platos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.precio").value("El precio debe ser mayor a 0"))
                .andExpect(jsonPath("$.detalles.costoProduccion").value("El costo de producción no puede ser negativo"));
    }

    @Test
    void post_sinUnidad_devuelve400() throws Exception {
        String body = "{\"nombre\":\"Pizza\",\"precio\":100,\"costoProduccion\":10}";

        mockMvc.perform(post("/api/platos").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.idUnidadDeVenta").exists());
    }

    @Test
    void post_unidadInexistente_devuelve404() throws Exception {
        when(platoService.registrarPlatoApi(any()))
                .thenThrow(new RecursoNoEncontradoException("Unidad de venta", 1L));

        mockMvc.perform(post("/api/platos").contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isNotFound());
    }

    @Test
    void post_nombreDuplicado_devuelve400() throws Exception {
        when(platoService.registrarPlatoApi(any()))
                .thenThrow(new IllegalArgumentException("Ya existe un plato llamado Milanesa en esta unidad de venta."));

        mockMvc.perform(post("/api/platos").contentType(MediaType.APPLICATION_JSON).content(BODY_OK))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Ya existe un plato llamado Milanesa en esta unidad de venta."));
    }

    @Test
    void getBuscar_pasaLosFiltrosAlServicio() throws Exception {
        when(platoService.buscarPlatosApi("mila", 1L, 1000.0, 9000.0))
                .thenReturn(List.of(new PlatoResponseDTO(10L, "Milanesa", 8500, 3200, 1L, "La Parrilla")));

        mockMvc.perform(get("/api/platos/buscar")
                        .param("nombre", "mila").param("idUnidadDeVenta", "1")
                        .param("precioMinimo", "1000").param("precioMaximo", "9000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Milanesa"));
    }

    @Test
    void getBuscar_sinFiltros_devuelve200() throws Exception {
        when(platoService.buscarPlatosApi(null, null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/platos/buscar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getBuscar_rangoInvalido_devuelve400() throws Exception {
        when(platoService.buscarPlatosApi(null, null, 500.0, 100.0))
                .thenThrow(new IllegalArgumentException("El precio mínimo no puede ser mayor al precio máximo."));

        mockMvc.perform(get("/api/platos/buscar").param("precioMinimo", "500").param("precioMaximo", "100"))
                .andExpect(status().isBadRequest());
    }
}
