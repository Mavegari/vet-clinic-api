package com.ariadna.vetclinic.controller;

import com.ariadna.vetclinic.dto.request.AppointmentRequest;
import com.ariadna.vetclinic.dto.response.AppointmentResponse;
import com.ariadna.vetclinic.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Citas", description = "Gestión de citas veterinarias")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    @Operation(summary = "Listar todas las citas")
    public ResponseEntity<List<AppointmentResponse>> findAll() {
        return ResponseEntity.ok(appointmentService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener cita por id")
    public ResponseEntity<AppointmentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.findById(id));
    }

    @GetMapping("/vet/{vetId}")
    @Operation(summary = "Listar citas de un veterinario")
    public ResponseEntity<List<AppointmentResponse>> findByVetId(@PathVariable Long vetId) {
        return ResponseEntity.ok(appointmentService.findByVetId(vetId));
    }

    @PostMapping
    @Operation(summary = "Crear cita — valida solapamiento y horario de clínica")
    public ResponseEntity<AppointmentResponse> create(
            @Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(201).body(appointmentService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cita")
    public ResponseEntity<AppointmentResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.ok(appointmentService.update(id, request));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancelar cita — cambia estado a CANCELADA sin borrar")
    public ResponseEntity<AppointmentResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.cancel(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cita (solo ADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}