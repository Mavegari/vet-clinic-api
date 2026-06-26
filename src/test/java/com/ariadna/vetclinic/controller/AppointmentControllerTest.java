package com.ariadna.vetclinic.controller;

import com.ariadna.vetclinic.dto.request.AppointmentRequest;
import com.ariadna.vetclinic.dto.response.AppointmentResponse;
import com.ariadna.vetclinic.exception.ConflictException;
import com.ariadna.vetclinic.exception.GlobalExceptionHandler;
import com.ariadna.vetclinic.exception.ValidationException;
import com.ariadna.vetclinic.model.Appointment.Status;
import com.ariadna.vetclinic.service.AppointmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppointmentController.class)
@AutoConfigureMockMvc
@Import(GlobalExceptionHandler.class)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AppointmentService appointmentService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    // ── GET /api/appointments ─────────────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("GET /api/appointments devuelve lista de citas")
    void findAll_shouldReturn200WithList() throws Exception {
        AppointmentResponse response = AppointmentResponse.builder()
                .id(1L)
                .petId(1L)
                .vetId(1L)
                .fechaHora(LocalDateTime.of(2026, 7, 6, 10, 0))
                .duracionMinutos(30)
                .motivo("Revisión anual")
                .estado(Status.PENDIENTE)
                .build();

        when(appointmentService.findAll()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/appointments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    // ── POST /api/appointments ────────────────────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("POST /api/appointments devuelve 201 con cita creada")
    void create_shouldReturn201_whenValidRequest() throws Exception {
        AppointmentRequest request = new AppointmentRequest();
        request.setPetId(1L);
        request.setVetId(1L);
        request.setFechaHora(LocalDateTime.of(2026, 7, 6, 10, 0));
        request.setDuracionMinutos(30);
        request.setMotivo("Revisión anual");

        AppointmentResponse response = AppointmentResponse.builder()
                .id(1L)
                .petId(1L)
                .vetId(1L)
                .fechaHora(request.getFechaHora())
                .duracionMinutos(30)
                .motivo("Revisión anual")
                .estado(Status.PENDIENTE)
                .build();

        when(appointmentService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/appointments devuelve 409 si hay solapamiento")
    void create_shouldReturn409_whenOverlapping() throws Exception {
        AppointmentRequest request = new AppointmentRequest();
        request.setPetId(1L);
        request.setVetId(1L);
        request.setFechaHora(LocalDateTime.of(2026, 7, 6, 10, 0));
        request.setDuracionMinutos(30);
        request.setMotivo("Revisión anual");

        when(appointmentService.create(any()))
                .thenThrow(new ConflictException("El veterinario ya tiene una cita en ese horario"));

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /api/appointments devuelve 400 si el horario es fuera de clínica")
    void create_shouldReturn400_whenOutsideClinicHours() throws Exception {
        AppointmentRequest request = new AppointmentRequest();
        request.setPetId(1L);
        request.setVetId(1L);
        request.setFechaHora(LocalDateTime.of(2026, 7, 6, 8, 0));
        request.setDuracionMinutos(30);
        request.setMotivo("Revisión anual");

        when(appointmentService.create(any()))
                .thenThrow(new ValidationException("El horario de la clínica es de 09:00 a 20:00"));

        mockMvc.perform(post("/api/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    // ── PATCH /api/appointments/{id}/cancel ───────────────────────────────────

    @Test
    @WithMockUser
    @DisplayName("PATCH /api/appointments/{id}/cancel devuelve cita cancelada")
    void cancel_shouldReturn200WithCancelledStatus() throws Exception {
        AppointmentResponse response = AppointmentResponse.builder()
                .id(1L)
                .estado(Status.CANCELADA)
                .build();

        when(appointmentService.cancel(1L)).thenReturn(response);

        mockMvc.perform(patch("/api/appointments/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
    }
}