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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PetRepository petRepository;
    private final VetRepository vetRepository;
    private final AppointmentMapper appointmentMapper;

    private static final LocalTime APERTURA = LocalTime.of(9, 0);
    private static final LocalTime CIERRE = LocalTime.of(20, 0);

    public List<AppointmentResponse> findAll() {
        return appointmentRepository.findAll()
                .stream()
                .map(appointmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> findByVetId(Long vetId) {
        if (!vetRepository.existsById(vetId)) {
            throw new ResourceNotFoundException("Vet", vetId);
        }
        return appointmentRepository.findByVetId(vetId)
                .stream()
                .map(appointmentMapper::toResponse)
                .collect(Collectors.toList());
    }

    public AppointmentResponse findById(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
        return appointmentMapper.toResponse(appointment);
    }

    public AppointmentResponse create(AppointmentRequest request) {
        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.getPetId()));

        Vet vet = vetRepository.findById(request.getVetId())
                .orElseThrow(() -> new ResourceNotFoundException("Vet", request.getVetId()));

        validarHorarioClinica(request.getFechaHora());

        Integer duracion = request.getDuracionMinutos() != null
                ? request.getDuracionMinutos()
                : 30;

        validarDuracion(duracion);
        validarSolapamiento(request.getVetId(), request.getFechaHora(),
                request.getFechaHora().plusMinutes(duracion), null);

        Appointment appointment = appointmentMapper.toEntity(request, pet, vet);
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    public AppointmentResponse update(Long id, AppointmentRequest request) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));

        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.getPetId()));

        Vet vet = vetRepository.findById(request.getVetId())
                .orElseThrow(() -> new ResourceNotFoundException("Vet", request.getVetId()));

        validarHorarioClinica(request.getFechaHora());

        Integer duracion = request.getDuracionMinutos() != null
                ? request.getDuracionMinutos()
                : 30;

        validarDuracion(duracion);
        // Pasamos el id actual para excluirlo de la validación de solapamiento
        validarSolapamiento(request.getVetId(), request.getFechaHora(),
                request.getFechaHora().plusMinutes(duracion), id);

        appointmentMapper.updateEntity(appointment, request, pet, vet);
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    public AppointmentResponse cancel(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));

        if (appointment.getEstado() == Status.CANCELADA) {
            throw new ValidationException("La cita ya está cancelada");
        }

        appointment.setEstado(Status.CANCELADA);
        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    public void delete(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Appointment", id);
        }
        appointmentRepository.deleteById(id);
    }

    // ── Validaciones privadas ─────────────────────────────────────────────────

    private void validarHorarioClinica(LocalDateTime fechaHora) {
        DayOfWeek dia = fechaHora.getDayOfWeek();
        if (dia == DayOfWeek.SUNDAY) {
            throw new ValidationException("La clínica no abre los domingos");
        }
        LocalTime hora = fechaHora.toLocalTime();
        if (hora.isBefore(APERTURA) || hora.isAfter(CIERRE)) {
            throw new ValidationException(
                    "El horario de la clínica es de 09:00 a 20:00 de lunes a sábado");
        }
    }

    private void validarDuracion(Integer duracion) {
        if (duracion % 15 != 0) {
            throw new ValidationException(
                    "La duración debe ser múltiplo de 15 minutos");
        }
    }

    private void validarSolapamiento(Long vetId, LocalDateTime inicio,
                                     LocalDateTime fin, Long excludeId) {
        List<Appointment> solapadas = appointmentRepository
                .findOverlappingAppointments(vetId, inicio, fin);

        // Si estamos actualizando, excluimos la propia cita del chequeo
        boolean haySolapamiento = solapadas.stream()
                .anyMatch(a -> !a.getId().equals(excludeId));

        if (haySolapamiento) {
            throw new ConflictException(
                    "El veterinario ya tiene una cita en ese horario");
        }
    }
}