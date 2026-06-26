package com.ariadna.vetclinic.controller;

import com.ariadna.vetclinic.dto.request.OwnerRequest;
import com.ariadna.vetclinic.dto.response.OwnerResponse;
import com.ariadna.vetclinic.exception.ConflictException;
import com.ariadna.vetclinic.exception.GlobalExceptionHandler;
import com.ariadna.vetclinic.exception.ResourceNotFoundException;
import com.ariadna.vetclinic.service.OwnerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OwnerController.class)
@AutoConfigureMockMvc
@Import(GlobalExceptionHandler.class)
class OwnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OwnerService ownerService;

    // ── GET /api/owners ───────────────────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("GET /api/owners devuelve lista de propietarios")
    void findAll_shouldReturn200WithList() throws Exception {
        OwnerResponse owner = OwnerResponse.builder()
                .id(1L)
                .nombre("María García")
                .email("maria@email.com")
                .telefono("612345678")
                .totalMascotas(2)
                .build();

        when(ownerService.findAll()).thenReturn(List.of(owner));

        mockMvc.perform(get("/api/owners"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("María García"))
                .andExpect(jsonPath("$[0].totalMascotas").value(2));
    }

    // ── GET /api/owners/{id} ──────────────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("GET /api/owners/{id} devuelve 404 si no existe")
    void findById_shouldReturn404_whenNotFound() throws Exception {
        when(ownerService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Owner", 99L));

        mockMvc.perform(get("/api/owners/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    // ── POST /api/owners ──────────────────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("POST /api/owners devuelve 201 con propietario creado")
    void create_shouldReturn201_whenValidRequest() throws Exception {
        OwnerRequest request = new OwnerRequest();
        request.setNombre("María García");
        request.setEmail("maria@email.com");
        request.setTelefono("612345678");

        OwnerResponse response = OwnerResponse.builder()
                .id(1L)
                .nombre("María García")
                .email("maria@email.com")
                .telefono("612345678")
                .totalMascotas(0)
                .build();

        when(ownerService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/owners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("María García"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/owners devuelve 400 si el email tiene formato inválido")
    void create_shouldReturn400_whenInvalidEmail() throws Exception {
        OwnerRequest request = new OwnerRequest();
        request.setNombre("María García");
        request.setEmail("email-invalido");
        request.setTelefono("612345678");

        mockMvc.perform(post("/api/owners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/owners devuelve 409 si el email ya existe")
    void create_shouldReturn409_whenEmailAlreadyExists() throws Exception {
        OwnerRequest request = new OwnerRequest();
        request.setNombre("María García");
        request.setEmail("maria@email.com");
        request.setTelefono("612345678");

        when(ownerService.create(any()))
                .thenThrow(new ConflictException("Ya existe un propietario con el email: maria@email.com"));

        mockMvc.perform(post("/api/owners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    // ── DELETE /api/owners/{id} ───────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /api/owners/{id} devuelve 204 si existe")
    void delete_shouldReturn204_whenExists() throws Exception {
        mockMvc.perform(delete("/api/owners/1"))
                .andExpect(status().isNoContent());
    }
}