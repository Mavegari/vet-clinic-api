package com.ariadna.vetclinic.controller;

import com.ariadna.vetclinic.dto.request.MedicalRecordRequest;
import com.ariadna.vetclinic.dto.response.MedicalRecordResponse;
import com.ariadna.vetclinic.service.MedicalRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
@Tag(name = "Historial médico", description = "Gestión de registros médicos de mascotas")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @GetMapping("/pet/{petId}")
    @Operation(summary = "Historial médico de una mascota — ordenado por fecha desc")
    public ResponseEntity<List<MedicalRecordResponse>> findByPetId(@PathVariable Long petId) {
        return ResponseEntity.ok(medicalRecordService.findByPetId(petId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener registro médico por id")
    public ResponseEntity<MedicalRecordResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(medicalRecordService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Crear registro médico")
    public ResponseEntity<MedicalRecordResponse> create(
            @Valid @RequestBody MedicalRecordRequest request) {
        return ResponseEntity.status(201).body(medicalRecordService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar registro médico")
    public ResponseEntity<MedicalRecordResponse> update(@PathVariable Long id,
                                                         @Valid @RequestBody MedicalRecordRequest request) {
        return ResponseEntity.ok(medicalRecordService.update(id, request));
    }
}