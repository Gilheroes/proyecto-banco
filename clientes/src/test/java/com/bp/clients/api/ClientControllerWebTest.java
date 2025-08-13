package com.bp.clients.api;

import com.bp.clients.api.dto.ClientUpdateRequest;
import com.bp.clients.domain.Client;
import com.bp.clients.exeption.BusinessException;
import com.bp.clients.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ClientController.class)
@Import(ApiExceptionHandler.class) // para formatear errores
class ClientControllerWebTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @MockBean ClientService service;

    @Test @DisplayName("POST /clientes crea y devuelve 201 con Location")
    void post_crea() throws Exception {
        var req = new com.bp.clients.api.dto.ClientCreateRequest();
        req.setNombre("Jose");
        req.setIdentificacion("1720000001");
        req.setDireccion("Dir");
        req.setTelefono("0999");
        req.setContrasena("1234");
        req.setEstado(true);

        Client saved = new Client();
        saved.setId(5L); saved.setNombre("Jose"); saved.setIdentificacion("1720000001"); saved.setEstado(true);

        Mockito.when(service.create(any(Client.class))).thenReturn(saved);

        mvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/clientes/5"))
                .andExpect(jsonPath("$.id", is(5)))
                .andExpect(jsonPath("$.nombre", is("Jose")));
    }

    @Test @DisplayName("GET /clientes/{id} 404 cuando no existe")
    void get_notFound() throws Exception {
        Mockito.when(service.get(99L)).thenThrow(BusinessException.notFound("Cliente no encontrado"));

        mvc.perform(get("/api/v1/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("Cliente no encontrado")));
    }

    @Test @DisplayName("PUT /clientes/{id} aplica cambios y retorna 200")
    void put_actualiza() throws Exception {
        var body = new ClientUpdateRequest();
        body.setNombre("Nuevo");

        Client updated = new Client();
        updated.setId(2L); updated.setNombre("Nuevo");

        Mockito.when(service.get(2L)).thenReturn(updated); // controller hace get + apply + update
        Mockito.when(service.update(eq(2L), any(Client.class))).thenReturn(updated);

        mvc.perform(put("/api/v1/clientes/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.nombre", is("Nuevo")));
    }
}
