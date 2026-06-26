package com.ariadna.vetclinic.mapper;

import com.ariadna.vetclinic.dto.request.AppointmentRequest;
import com.ariadna.vetclinic.dto.response.AppointmentResponse;
import com.ariadna.vetclinic.model.Appointment;
import com.ariadna.vetclinic.model.Appointment.Status;
import com.ariadna.vetclinic.model.Pet;
import com.ariadna.vetclinic.model.Vet;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public Appointment toEntity(AppointmentRequest request, Pet pet, Vet vet) {
        return Appointment.builder()
                .pet(pet)
                .vet(vet)
                .fechaHora(request.getFechaHora())
                .duracionMinutos(request.getDuracionMinutos() != null
                        ? request.getDuracionMinutos()
                        : 30)
                .motivo(request.getMotivo())
                .estado(Status.PENDIENTE)
                .build();
    }

    public AppointmentResponse toResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .petId(appointment.getPet().getId())
                .petNombre(appointment.getPet().getNombre())
                .vetId(appointment.getVet().getId())
                .vetNombre(appointment.getVet().getNombre())
                .fechaHora(appointment.getFechaHora())
                .fechaHoraFin(appointment.getFechaHoraFin())
                .duracionMinutos(appointment.getDuracionMinutos())
                .motivo(appointment.getMotivo())
                .estado(appointment.getEstado())
                .build();
    }

    public void updateEntity(Appointment appointment, AppointmentRequest request, Pet pet, Vet vet) {
        appointment.setPet(pet);
        appointment.setVet(vet);
        appointment.setFechaHora(request.getFechaHora());
        appointment.setDuracionMinutos(request.getDuracionMinutos() != null
                ? request.getDuracionMinutos()
                : 30);
        appointment.setMotivo(request.getMotivo());
    }
}