package com.ariadna.vetclinic.dto.request;

import com.ariadna.vetclinic.model.Pet.Species;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PetRequest {

    @NotNull(message = "El propietario es obligatorio")
    private Long ownerId;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 1, max = 50, message = "El nombre debe tener entre 1 y 50 caracteres")
    private String nombre;

    @NotNull(message = "La especie es obligatoria")
    private Species especie;

    @Size(max = 50, message = "La raza no puede superar los 50 caracteres")
    private String raza;

    @Past(message = "La fecha de nacimiento no puede ser futura")
    private LocalDate fechaNacimiento;
}