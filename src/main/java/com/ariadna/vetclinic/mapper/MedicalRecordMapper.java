package com.ariadna.vetclinic.mapper;

import com.ariadna.vetclinic.dto.request.MedicalRecordRequest;
import com.ariadna.vetclinic.dto.response.MedicalRecordResponse;
import com.ariadna.vetclinic.model.Appointment;
import com.ariadna.vetclinic.model.MedicalRecord;
import com.ariadna.vetclinic.model.Pet;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class MedicalRecordMapper {

    public MedicalRecord toEntity(MedicalRecordRequest request, Pet pet, Appointment appointment) {
        return MedicalRecord.builder()
                .pet(pet)
                .appointment(appointment)
                .diagnostico(request.getDiagnostico())
                .tratamiento(request.getTratamiento())
                .fecha(request.getFecha() != null
                        ? request.getFecha()
                        : LocalDate.now())
                .build();
    }

    public MedicalRecordResponse toResponse(MedicalRecord record) {
        return MedicalRecordResponse.builder()
                .id(record.getId())
                .petId(record.getPet().getId())
                .petNombre(record.getPet().getNombre())
                .appointmentId(record.getAppointment() != null
                        ? record.getAppointment().getId()
                        : null)
                .diagnostico(record.getDiagnostico())
                .tratamiento(record.getTratamiento())
                .fecha(record.getFecha())
                .build();
    }

    public void updateEntity(MedicalRecord record, MedicalRecordRequest request, Pet pet, Appointment appointment) {
        record.setPet(pet);
        record.setAppointment(appointment);
        record.setDiagnostico(request.getDiagnostico());
        record.setTratamiento(request.getTratamiento());
        record.setFecha(request.getFecha() != null
                ? request.getFecha()
                : LocalDate.now());
    }
}