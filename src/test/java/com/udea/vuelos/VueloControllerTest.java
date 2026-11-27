package com.udea.vuelos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VueloControllerTest {

    private static final String V = "X-API-VERSION";

    @Autowired
    private MockMvc mvc;

    @Test
    void getVuelosVersion1DevuelveCodigoDeAerolineaYLinks() throws Exception {
        mvc.perform(get("/api/vuelos").param("numeroVuelo", "av8402").header(V, "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.vuelos", hasSize(1)))
                .andExpect(jsonPath("$._embedded.vuelos[0].aerolinea").value("AV"))
                .andExpect(jsonPath("$._embedded.vuelos[0].duracionMinutos").doesNotExist())
                .andExpect(jsonPath("$._embedded.vuelos[0]._links.self.href").exists())
                .andExpect(jsonPath("$._embedded.vuelos[0]._links.aerolinea.href").exists())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void getVuelosVersion2AgregaDuracionYAerolineaAnidada() throws Exception {
        mvc.perform(get("/api/vuelos").param("aerolinea", "latam").header(V, "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.vuelos", hasSize(2)))
                .andExpect(jsonPath("$._embedded.vuelos[0].aerolinea.nombre").value("LATAM"))
                .andExpect(jsonPath("$._embedded.vuelos[0].duracionMinutos").isNumber());
    }

    @Test
    void sinHeaderDeVersionDevuelve400ConJsonDeError() throws Exception {
        mvc.perform(get("/api/vuelos"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensaje", containsString("X-API-VERSION")))
                .andExpect(jsonPath("$.path").value("/api/vuelos"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void postVueloValidoDevuelve201ConLocation() throws Exception {
        LocalDateTime salida = LocalDateTime.now().plusDays(20).withNano(0);
        String cuerpo = """
                {"numeroVuelo":"AV9310","aerolineaId":1,"origen":"MDE","destino":"BOG",
                 "fechaHoraSalida":"%s","fechaHoraLlegada":"%s","terminal":"T1","puertaEmbarque":"A5"}
                """.formatted(salida, salida.plusMinutes(65));
        mvc.perform(post("/api/vuelos").header(V, "2").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/vuelos/")))
                .andExpect(jsonPath("$.numeroVuelo").value("AV9310"))
                .andExpect(jsonPath("$.estado").value("PROGRAMADO"))
                .andExpect(jsonPath("$.duracionMinutos").value(65))
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void postVueloInvalidoDevuelve400() throws Exception {
        String cuerpo = """
                {"numeroVuelo":"","aerolineaId":1,"origen":"MDE","destino":"MDE",
                 "fechaHoraSalida":"2026-12-20T10:00:00","fechaHoraLlegada":"2026-12-20T09:00:00",
                 "terminal":"T1","puertaEmbarque":"A5"}
                """;
        mvc.perform(post("/api/vuelos").header(V, "1").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", containsString("origen y destino deben ser diferentes")))
                .andExpect(jsonPath("$.mensaje", containsString("posterior")));
    }

    @Test
    void getVueloInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/vuelos/99999").header(V, "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}
