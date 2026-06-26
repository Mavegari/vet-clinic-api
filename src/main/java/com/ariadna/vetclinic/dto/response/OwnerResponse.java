package com.ariadna.vetclinic.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OwnerResponse {

    private Long id;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private int totalMascotas;
}