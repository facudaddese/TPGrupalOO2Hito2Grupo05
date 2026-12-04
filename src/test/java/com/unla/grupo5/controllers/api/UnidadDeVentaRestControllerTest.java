package com.unla.grupo5.controllers.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unla.grupo5.dtos.UnidadDeVentaCreateRequestDTO;
import com.unla.grupo5.dtos.UnidadDeVentaResponseDTO;
import com.unla.grupo5.services.UnidadDeVentaService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UnidadDeVentaRestController.class)
@AutoConfigureMockMvc(addFilters = false)
class UnidadDeVentaRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UnidadDeVentaService unidadDeVentaService;

    @Test
    void crearFoodTruck_debeRetornar201Created() throws Exception {
        UnidadDeVentaCreateRequestDTO request = new UnidadDeVentaCreateRequestDTO();
        request.setNombreComercial("Parrilla el locotron");
        request.setSuperficie(18);
        request.setTipo("FOOD_TRUCK");
        request.setIdFestival(1L);
        request.setPatente("AA133DD");
        request.setConexion(true);

        UnidadDeVentaResponseDTO response = UnidadDeVentaResponseDTO.builder()
                .id(10L)
                .nombreComercial("Parrilla el locotron")
                .codigo("FT-001")
                .superficie(18)
                .tipo("FOOD_TRUCK")
                .idFestival(1L)
                .patente("AA133DD")
                .conexion(true)
                .build();

        when(unidadDeVentaService.crearUnidadApi(any(UnidadDeVentaCreateRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/unidades-venta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombreComercial").value("Parrilla el locotron"))
                .andExpect(jsonPath("$.tipo").value("FOOD_TRUCK"))
                .andExpect(jsonPath("$.patente").value("AA133DD"));
    }

    @Test
    void crearPuestoDesarmable_debeRetornar201Created() throws Exception {
        UnidadDeVentaCreateRequestDTO request = new UnidadDeVentaCreateRequestDTO();
        request.setNombreComercial("Birras del Parque");
        request.setSuperficie(12);
        request.setTipo("PUESTO_DESARMABLE");
        request.setIdFestival(1L);
        request.setCantidadCarpas(2);
        request.setTiempoMontaje(35.0);

        UnidadDeVentaResponseDTO response = UnidadDeVentaResponseDTO.builder()
                .id(11L)
                .nombreComercial("Birras del Parque")
                .codigo("PD-001")
                .superficie(12)
                .tipo("PUESTO_DESARMABLE")
                .idFestival(1L)
                .cantidadCarpas(2)
                .tiempoMontaje(35.0)
                .build();

        when(unidadDeVentaService.crearUnidadApi(any(UnidadDeVentaCreateRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/unidades-venta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("PUESTO_DESARMABLE"))
                .andExpect(jsonPath("$.cantidadCarpas").value(2));
    }

    @Test
    void crearUnidad_conSuperficieInvalida_debeRetornar400BadRequest() throws Exception {
        UnidadDeVentaCreateRequestDTO request = new UnidadDeVentaCreateRequestDTO();
        request.setNombreComercial("Unidad Inválida");
        request.setSuperficie(0);
        request.setTipo("FOOD_TRUCK");
        request.setIdFestival(1L);
        request.setPatente("AA133DD");

        mockMvc.perform(post("/api/unidades-venta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarUnidades_conFiltros_debeRetornar200Ok() throws Exception {
        UnidadDeVentaResponseDTO item = UnidadDeVentaResponseDTO.builder()
                .id(10L)
                .nombreComercial("Parrilla el locotron")
                .codigo("FT-001")
                .superficie(18)
                .tipo("FOOD_TRUCK")
                .idFestival(1L)
                .patente("AA133DD")
                .conexion(true)
                .build();

        when(unidadDeVentaService.buscarUnidadesApi(
                eq("Parrilla"), eq("FOOD_TRUCK"), eq(10), isNull(), isNull()))
                .thenReturn(List.of(item));

        mockMvc.perform(get("/api/unidades-venta/buscar")
                        .param("nombre", "Parrilla")
                        .param("tipo", "FOOD_TRUCK")
                        .param("superficieMinima", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreComercial").value("Parrilla el locotron"));
    }

    @Test
    void buscarUnidades_conRangoSuperficieInvalido_debeRetornar400BadRequest() throws Exception {
        when(unidadDeVentaService.buscarUnidadesApi(
                isNull(), isNull(), eq(50), eq(10), isNull()))
                .thenThrow(new IllegalArgumentException("La superficie mínima no puede ser mayor que la superficie máxima."));

        mockMvc.perform(get("/api/unidades-venta/buscar")
                        .param("superficieMinima", "50")
                        .param("superficieMaxima", "10"))
                .andExpect(status().isBadRequest());
    }
}
