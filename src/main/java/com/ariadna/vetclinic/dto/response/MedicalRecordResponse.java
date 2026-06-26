package com.ariadna.vetclinic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordResponse {

    private Long id;
    private Long petId;
    private String petNombre;
    private Long appointmentId;
    private String diagnostico;
    private String tratamiento;
    private LocalDate fecha;
}