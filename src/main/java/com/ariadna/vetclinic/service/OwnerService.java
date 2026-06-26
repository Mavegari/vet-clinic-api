package com.ariadna.vetclinic.service;

import com.ariadna.vetclinic.dto.request.OwnerRequest;
import com.ariadna.vetclinic.dto.response.OwnerResponse;
import com.ariadna.vetclinic.exception.ConflictException;
import com.ariadna.vetclinic.exception.ResourceNotFoundException;
import com.ariadna.vetclinic.mapper.OwnerMapper;
import com.ariadna.vetclinic.model.Owner;
import com.ariadna.vetclinic.repository.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final OwnerMapper ownerMapper;

    public List<OwnerResponse> findAll() {
        return ownerRepository.findAll()
                .stream()
                .map(ownerMapper::toResponse)
                .collect(Collectors.toList());
    }

    public OwnerResponse findById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", id));
        return ownerMapper.toResponse(owner);
    }

    public OwnerResponse create(OwnerRequest request) {
        if (ownerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Ya existe un propietario con el email: "
                    + request.getEmail());
        }
        Owner owner = ownerMapper.toEntity(request);
        return ownerMapper.toResponse(ownerRepository.save(owner));
    }

    public OwnerResponse update(Long id, OwnerRequest request) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", id));

        // Si el email cambia, verificamos que el nuevo no esté ya en uso
        if (!owner.getEmail().equals(request.getEmail())
                && ownerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Ya existe un propietario con el email: "
                    + request.getEmail());
        }

        ownerMapper.updateEntity(owner, request);
        return ownerMapper.toResponse(ownerRepository.save(owner));
    }

    public void delete(Long id) {
        if (!ownerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Owner", id);
        }
        ownerRepository.deleteById(id);
    }
}