package com.ariadna.vetclinic.service;

import com.ariadna.vetclinic.dto.request.AppointmentRequest;
import com.ariadna.vetclinic.dto.response.AppointmentResponse;
import com.ariadna.vetclinic.exception.ConflictException;
import com.ariadna.vetclinic.exception.ResourceNotFoundException;
import com.ariadna.vetclinic.exception.ValidationException;
import com.ariadna.vetclinic.mapper.AppointmentMapper;
import com.ariadna.vetclinic.model.Appointment;
import com.ariadna.vetclinic.model.Appointment.Status;
import com.ariadna.vetclinic.model.Pet;
import com.ariadna.vetclinic.model.Vet;
import com.ariadna.vetclinic.repository.AppointmentRepository;
import com.ariadna.vetclinic.repository.PetRepository;
import com.ariadna.vetclinic.repository.VetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PetRepository petRepository;

    @Mock
    private VetRepository vetRepository;

    @Mock
    private AppointmentMapper appointmentMapper;

    @InjectMocks
    private AppointmentService appointmentService;

    private Pet pet;
    private Vet vet;
    private AppointmentRequest request;
    private Appointment appointment;
    private AppointmentResponse response;

    @BeforeEach
    void setUp() {
        pet = Pet.builder()
                .id(1L)
                .nombre("Kira")
                .build();

        vet = Vet.builder()
                .id(1L)
                .nombre("Dr. García")
                .especialidad(Vet.Speciality.GENERAL)
                .build();

        // Lunes a las 10:00 — horario válido
        request = new AppointmentRequest();
        request.setPetId(1L);
        request.setVetId(1L);
        request.setFechaHora(LocalDateTime.of(2026, 7, 6, 10, 0));
        request.setDuracionMinutos(30);
        request.setMotivo("Revisión anual");

        appointment = Appointment.builder()
                .id(1L)
                .pet(pet)
                .vet(vet)
                .fechaHora(request.getFechaHora())
                .duracionMinutos(30)
                .motivo(request.getMotivo())
                .estado(Status.PENDIENTE)
                .build();

        response = AppointmentResponse.builder()
                .id(1L)
                .petId(1L)
                .vetId(1L)
                .fechaHora(request.getFechaHora())
                .estado(Status.PENDIENTE)
                .build();
    }

    // ── Crear cita — casos felices ────────────────────────────────────────────

    @Test
    @DisplayName("Crear cita correctamente en horario válido")
    void create_shouldReturnResponse_whenValidRequest() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vetRepository.findById(1L)).thenReturn(Optional.of(vet));
        when(appointmentRepository.findOverlappingAppointments(anyLong(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(appointmentMapper.toEntity(request, pet, vet)).thenReturn(appointment);
        when(appointmentRepository.save(appointment)).thenReturn(appointment);
        when(appointmentMapper.toResponse(appointment)).thenReturn(response);

        AppointmentResponse result = appointmentService.create(request);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(appointmentRepository).save(appointment);
    }

    // ── Crear cita — validación de horario ───────────────────────────────────

    @Test
    @DisplayName("Lanza ValidationException si la cita es en domingo")
    void create_shouldThrowValidation_whenSunday() {
        // Domingo
        request.setFechaHora(LocalDateTime.of(2026, 7, 5, 10, 0));

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vetRepository.findById(1L)).thenReturn(Optional.of(vet));

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("domingo");
    }

    @Test
    @DisplayName("Lanza ValidationException si la cita es antes de apertura")
    void create_shouldThrowValidation_whenBeforeOpening() {
        // Lunes a las 8:00 — antes de apertura
        request.setFechaHora(LocalDateTime.of(2026, 7, 6, 8, 0));

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vetRepository.findById(1L)).thenReturn(Optional.of(vet));

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("09:00");
    }

    @Test
    @DisplayName("Lanza ValidationException si la duración no es múltiplo de 15")
    void create_shouldThrowValidation_whenDurationNotMultipleOf15() {
        request.setDuracionMinutos(20);

        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vetRepository.findById(1L)).thenReturn(Optional.of(vet));

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("múltiplo de 15");
    }

    // ── Crear cita — solapamiento ─────────────────────────────────────────────

    @Test
    @DisplayName("Lanza ConflictException si el veterinario ya tiene cita en ese horario")
    void create_shouldThrowConflict_whenOverlapping() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vetRepository.findById(1L)).thenReturn(Optional.of(vet));
        when(appointmentRepository.findOverlappingAppointments(anyLong(), any(), any()))
                .thenReturn(List.of(appointment));

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("ya tiene una cita");
    }

    // ── Crear cita — recursos no encontrados ─────────────────────────────────

    @Test
    @DisplayName("Lanza ResourceNotFoundException si la mascota no existe")
    void create_shouldThrowNotFound_whenPetNotFound() {
        when(petRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Pet");
    }

    @Test
    @DisplayName("Lanza ResourceNotFoundException si el veterinario no existe")
    void create_shouldThrowNotFound_whenVetNotFound() {
        when(petRepository.findById(1L)).thenReturn(Optional.of(pet));
        when(vetRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appointmentService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Vet");
    }

    // ── Cancelar cita ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Cancelar cita cambia estado a CANCELADA")
    void cancel_shouldChangeStatusToCancelled() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any())).thenReturn(appointment);
        when(appointmentMapper.toResponse(any())).thenReturn(response);

        appointmentService.cancel(1L);

        assertThat(appointment.getEstado()).isEqualTo(Status.CANCELADA);
        verify(appointmentRepository).save(appointment);
    }

    @Test
    @DisplayName("Lanza ValidationException si la cita ya está cancelada")
    void cancel_shouldThrowValidation_whenAlreadyCancelled() {
        appointment.setEstado(Status.CANCELADA);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> appointmentService.cancel(1L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("ya está cancelada");
    }

    // ── Eliminar cita ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Lanza ResourceNotFoundException al eliminar cita inexistente")
    void delete_shouldThrowNotFound_whenAppointmentNotFound() {
        when(appointmentRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> appointmentService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Appointment");
    }
}