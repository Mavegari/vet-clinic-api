package com.ariadna.vetclinic.service;

import com.ariadna.vetclinic.dto.request.PetRequest;
import com.ariadna.vetclinic.dto.response.PetResponse;
import com.ariadna.vetclinic.exception.ResourceNotFoundException;
import com.ariadna.vetclinic.mapper.PetMapper;
import com.ariadna.vetclinic.model.Owner;
import com.ariadna.vetclinic.model.Pet;
import com.ariadna.vetclinic.repository.OwnerRepository;
import com.ariadna.vetclinic.repository.PetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;
    private final PetMapper petMapper;

    public List<PetResponse> findAll() {
        return petRepository.findAll()
                .stream()
                .map(petMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<PetResponse> findByOwnerId(Long ownerId) {
        if (!ownerRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Owner", ownerId);
        }
        return petRepository.findByOwnerId(ownerId)
                .stream()
                .map(petMapper::toResponse)
                .collect(Collectors.toList());
    }

    public PetResponse findById(Long id) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));
        return petMapper.toResponse(pet);
    }

    public PetResponse create(PetRequest request) {
        Owner owner = ownerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner", request.getOwnerId()));
        Pet pet = petMapper.toEntity(request, owner);
        return petMapper.toResponse(petRepository.save(pet));
    }

    public PetResponse update(Long id, PetRequest request) {
        Pet pet = petRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pet", id));
        Owner owner = ownerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner", request.getOwnerId()));
        petMapper.updateEntity(pet, request, owner);
        return petMapper.toResponse(petRepository.save(pet));
    }

    public void delete(Long id) {
        if (!petRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pet", id);
        }
        petRepository.deleteById(id);
    }
}