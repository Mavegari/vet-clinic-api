package com.ariadna.vetclinic.service;

import com.ariadna.vetclinic.exception.ConflictException;
import com.ariadna.vetclinic.exception.ResourceNotFoundException;
import com.ariadna.vetclinic.model.Vet;
import com.ariadna.vetclinic.model.Vet.Speciality;
import com.ariadna.vetclinic.repository.VetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VetService {

    private final VetRepository vetRepository;

    public List<Vet> findAll() {
        return vetRepository.findAll();
    }

    public List<Vet> findByEspecialidad(Speciality especialidad) {
        return vetRepository.findByEspecialidad(especialidad);
    }

    public Vet findById(Long id) {
        return vetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vet", id));
    }

    public Vet create(Vet vet) {
        if (vetRepository.existsByNombre(vet.getNombre())) {
            throw new ConflictException("Ya existe un veterinario con el nombre: "
                    + vet.getNombre());
        }
        return vetRepository.save(vet);
    }

    public Vet update(Long id, Vet vetData) {
        Vet vet = vetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vet", id));
        vet.setNombre(vetData.getNombre());
        vet.setEspecialidad(vetData.getEspecialidad());
        return vetRepository.save(vet);
    }

    public void delete(Long id) {
        if (!vetRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vet", id);
        }
        vetRepository.deleteById(id);
    }
}