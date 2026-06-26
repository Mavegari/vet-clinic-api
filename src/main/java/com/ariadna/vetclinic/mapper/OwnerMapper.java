package com.ariadna.vetclinic.mapper;

import com.ariadna.vetclinic.dto.request.OwnerRequest;
import com.ariadna.vetclinic.dto.response.OwnerResponse;
import com.ariadna.vetclinic.model.Owner;
import org.springframework.stereotype.Component;

@Component
public class OwnerMapper {

    public Owner toEntity(OwnerRequest request) {
        return Owner.builder()
                .nombre(request.getNombre())
                .telefono(request.getTelefono())
                .email(request.getEmail())
                .direccion(request.getDireccion())
                .build();
    }

    public OwnerResponse toResponse(Owner owner) {
        return OwnerResponse.builder()
                .id(owner.getId())
                .nombre(owner.getNombre())
                .telefono(owner.getTelefono())
                .email(owner.getEmail())
                .direccion(owner.getDireccion())
                .totalMascotas(owner.getPets().size())
                .build();
    }

    public void updateEntity(Owner owner, OwnerRequest request) {
        owner.setNombre(request.getNombre());
        owner.setTelefono(request.getTelefono());
        owner.setEmail(request.getEmail());
        owner.setDireccion(request.getDireccion());
    }
}