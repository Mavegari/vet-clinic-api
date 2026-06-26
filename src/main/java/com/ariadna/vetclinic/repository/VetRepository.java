package com.ariadna.vetclinic.repository;

import com.ariadna.vetclinic.model.Vet;
import com.ariadna.vetclinic.model.Vet.Speciality;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VetRepository extends JpaRepository<Vet, Long> {

    List<Vet> findByEspecialidad(Speciality especialidad);

    boolean existsByNombre(String nombre);
}