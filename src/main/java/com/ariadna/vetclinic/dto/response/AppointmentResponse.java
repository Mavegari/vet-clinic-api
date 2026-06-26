package com.ariadna.vetclinic.dto.response;

import com.ariadna.vetclinic.model.Appointment.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponse {

    private Long id;
    private Long petId;
    private String petNombre;
    private Long vetId;
    private String vetNombre;
    private LocalDateTime fechaHora;
    private LocalDateTime fechaHoraFin;
    private Integer duracionMinutos;
    private String motivo;
    private Status estado;
}