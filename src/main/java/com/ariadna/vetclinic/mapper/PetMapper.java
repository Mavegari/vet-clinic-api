package com.ariadna.vetclinic.mapper;

import com.ariadna.vetclinic.dto.request.PetRequest;
import com.ariadna.vetclinic.dto.response.PetResponse;
import com.ariadna.vetclinic.model.Owner;
import com.ariadna.vetclinic.model.Pet;
import org.springframework.stereotype.Component;

@Component
public class PetMapper {

    public Pet toEntity(PetRequest request, Owner owner) {
        return Pet.builder()
                .nombre(request.getNombre())
                .especie(request.getEspecie())
                .raza(request.getRaza())
                .fechaNacimiento(request.getFechaNacimiento())
                .owner(owner)
                .build();
    }

    public PetResponse toResponse(Pet pet) {
        return PetResponse.builder()
                .id(pet.getId())
                .nombre(pet.getNombre())
                .especie(pet.getEspecie())
                .raza(pet.getRaza())
                .fechaNacimiento(pet.getFechaNacimiento())
                .ownerId(pet.getOwner().getId())
                .ownerNombre(pet.getOwner().getNombre())
                .build();
    }

    public void updateEntity(Pet pet, PetRequest request, Owner owner) {
        pet.setNombre(request.getNombre());
        pet.setEspecie(request.getEspecie());
        pet.setRaza(request.getRaza());
        pet.setFechaNacimiento(request.getFechaNacimiento());
        pet.setOwner(owner);
    }
}