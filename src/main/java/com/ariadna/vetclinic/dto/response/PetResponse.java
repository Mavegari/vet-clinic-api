package com.ariadna.vetclinic.dto.response;

import com.ariadna.vetclinic.model.Pet.Species;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PetResponse {

    private Long id;
    private String nombre;
    private Species especie;
    private String raza;
    private LocalDate fechaNacimiento;
    private Long ownerId;
    private String ownerNombre;
}