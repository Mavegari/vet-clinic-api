package com.ariadna.vetclinic.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MedicalRecordRequest {

    @NotNull(message = "La mascota es obligatoria")
    private Long petId;

    private Long appointmentId;

    @NotBlank(message = "El diagnóstico es obligatorio")
    @Size(min = 5, max = 500, message = "El diagnóstico debe tener entre 5 y 500 caracteres")
    private String diagnostico;

    @Size(max = 500, message = "El tratamiento no puede superar los 500 caracteres")
    private String tratamiento;

    @PastOrPresent(message = "La fecha no puede ser futura")
    private LocalDate fecha;
}