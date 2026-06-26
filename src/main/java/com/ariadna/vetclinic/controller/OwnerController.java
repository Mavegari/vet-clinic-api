package com.ariadna.vetclinic.controller;

import com.ariadna.vetclinic.dto.request.OwnerRequest;
import com.ariadna.vetclinic.dto.response.OwnerResponse;
import com.ariadna.vetclinic.service.OwnerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/owners")
@RequiredArgsConstructor
@Tag(name = "Propietarios", description = "Gestión de propietarios de mascotas")
public class OwnerController {

    private final OwnerService ownerService;

    @GetMapping
    @Operation(summary = "Listar todos los propietarios")
    public ResponseEntity<List<OwnerResponse>> findAll() {
        return ResponseEntity.ok(ownerService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener propietario por id")
    public ResponseEntity<OwnerResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ownerService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Crear propietario")
    public ResponseEntity<OwnerResponse> create(@Valid @RequestBody OwnerRequest request) {
        return ResponseEntity.status(201).body(ownerService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar propietario")
    public ResponseEntity<OwnerResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody OwnerRequest request) {
        return ResponseEntity.ok(ownerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar propietario (solo ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ownerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}