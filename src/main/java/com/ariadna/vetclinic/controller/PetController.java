package com.ariadna.vetclinic.controller;

import com.ariadna.vetclinic.dto.request.PetRequest;
import com.ariadna.vetclinic.dto.response.PetResponse;
import com.ariadna.vetclinic.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
@RequiredArgsConstructor
@Tag(name = "Mascotas", description = "Gestión de mascotas")
public class PetController {

    private final PetService petService;

    @GetMapping
    @Operation(summary = "Listar todas las mascotas")
    public ResponseEntity<List<PetResponse>> findAll() {
        return ResponseEntity.ok(petService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener mascota por id")
    public ResponseEntity<PetResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(petService.findById(id));
    }

    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "Listar mascotas de un propietario")
    public ResponseEntity<List<PetResponse>> findByOwnerId(@PathVariable Long ownerId) {
        return ResponseEntity.ok(petService.findByOwnerId(ownerId));
    }

    @PostMapping
    @Operation(summary = "Crear mascota")
    public ResponseEntity<PetResponse> create(@Valid @RequestBody PetRequest request) {
        return ResponseEntity.status(201).body(petService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar mascota")
    public ResponseEntity<PetResponse> update(@PathVariable Long id,
                                               @Valid @RequestBody PetRequest request) {
        return ResponseEntity.ok(petService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mascota (solo ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        petService.delete(id);
        return ResponseEntity.noContent().build();
    }
}