package com.ariadna.vetclinic.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentRequest {

    @NotNull(message = "La mascota es obligatoria")
    private Long petId;

    @NotNull(message = "El veterinario es obligatorio")
    private Long vetId;

    @NotNull(message = "La fecha y hora son obligatorias")
    @Future(message = "La fecha y hora deben ser futuras")
    private LocalDateTime fechaHora;

    @Min(value = 15, message = "La duración mínima es de 15 minutos")
    @Max(value = 120, message = "La duración máxima es de 120 minutos")
    private Integer duracionMinutos;

    @NotBlank(message = "El motivo es obligatorio")
    @Size(min = 5, max = 300, message = "El motivo debe tener entre 5 y 300 caracteres")
    private String motivo;
}