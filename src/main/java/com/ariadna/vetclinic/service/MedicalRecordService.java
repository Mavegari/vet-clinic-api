package com.ariadna.vetclinic.service;

import com.ariadna.vetclinic.dto.request.MedicalRecordRequest;
import com.ariadna.vetclinic.dto.response.MedicalRecordResponse;
import com.ariadna.vetclinic.exception.ConflictException;
import com.ariadna.vetclinic.exception.ResourceNotFoundException;
import com.ariadna.vetclinic.exception.ValidationException;
import com.ariadna.vetclinic.mapper.MedicalRecordMapper;
import com.ariadna.vetclinic.model.Appointment;
import com.ariadna.vetclinic.model.MedicalRecord;
import com.ariadna.vetclinic.model.Pet;
import com.ariadna.vetclinic.repository.AppointmentRepository;
import com.ariadna.vetclinic.repository.MedicalRecordRepository;
import com.ariadna.vetclinic.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PetRepository petRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordMapper medicalRecordMapper;

    public List<MedicalRecordResponse> findByPetId(Long petId) {
        if (!petRepository.existsById(petId)) {
            throw new ResourceNotFoundException("Pet", petId);
        }
        return medicalRecordRepository.findByPetIdOrderByFechaDesc(petId)
                .stream()
                .map(medicalRecordMapper::toResponse)
                .collect(Collectors.toList());
    }

    public MedicalRecordResponse findById(Long id) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", id));
        return medicalRecordMapper.toResponse(record);
    }

    public MedicalRecordResponse create(MedicalRecordRequest request) {
        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.getPetId()));

        Appointment appointment = null;

        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Appointment", request.getAppointmentId()));

            // La cita debe pertenecer a la misma mascota
            if (!appointment.getPet().getId().equals(request.getPetId())) {
                throw new ValidationException(
                        "La cita no pertenece a la mascota indicada");
            }

            // Una cita solo puede tener un registro médico
            if (medicalRecordRepository.existsByAppointmentId(request.getAppointmentId())) {
                throw new ConflictException(
                        "Esta cita ya tiene un registro médico asociado");
            }
        }

        MedicalRecord record = medicalRecordMapper.toEntity(request, pet, appointment);
        return medicalRecordMapper.toResponse(medicalRecordRepository.save(record));
    }

    public MedicalRecordResponse update(Long id, MedicalRecordRequest request) {
        MedicalRecord record = medicalRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MedicalRecord", id));

        Pet pet = petRepository.findById(request.getPetId())
                .orElseThrow(() -> new ResourceNotFoundException("Pet", request.getPetId()));

        Appointment appointment = null;

        if (request.getAppointmentId() != null) {
            appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Appointment", request.getAppointmentId()));

            if (!appointment.getPet().getId().equals(request.getPetId())) {
                throw new ValidationException(
                        "La cita no pertenece a la mascota indicada");
            }
        }

        medicalRecordMapper.updateEntity(record, request, pet, appointment);
        return medicalRecordMapper.toResponse(medicalRecordRepository.save(record));
    }
}