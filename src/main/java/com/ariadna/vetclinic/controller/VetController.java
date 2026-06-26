package com.ariadna.vetclinic.controller;

import com.ariadna.vetclinic.model.Vet;
import com.ariadna.vetclinic.model.Vet.Speciality;
import com.ariadna.vetclinic.service.VetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vets")
@RequiredArgsConstructor
@Tag(name = "Veterinarios", description = "Gestión de veterinarios")
public class VetController {

    private final VetService vetService;

    @GetMapping
    @Operation(summary = "Listar todos los veterinarios")
    public ResponseEntity<List<Vet>> findAll() {
        return ResponseEntity.ok(vetService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener veterinario por id")
    public ResponseEntity<Vet> findById(@PathVariable Long id) {
        return ResponseEntity.ok(vetService.findById(id));
    }

    @GetMapping("/especialidad/{especialidad}")
    @Operation(summary = "Listar veterinarios por especialidad")
    public ResponseEntity<List<Vet>> findByEspecialidad(@PathVariable Speciality especialidad) {
        return ResponseEntity.ok(vetService.findByEspecialidad(especialidad));
    }

    @PostMapping
    @Operation(summary = "Crear veterinario")
    public ResponseEntity<Vet> create(@RequestBody Vet vet) {
        return ResponseEntity.status(201).body(vetService.create(vet));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar veterinario")
    public ResponseEntity<Vet> update(@PathVariable Long id, @RequestBody Vet vet) {
        return ResponseEntity.ok(vetService.update(id, vet));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar veterinario (solo ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vetService.delete(id);
        return ResponseEntity.noContent().build();
    }
}