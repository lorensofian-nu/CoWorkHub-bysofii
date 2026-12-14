package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.EquipmentService;
import com.coworkhub.presentation.dto.EquipmentRequest;
import com.coworkhub.presentation.dto.EquipmentResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipamiento", description = "Catalogo de equipamiento disponible en las salas")
@RestController
@RequestMapping("/api/equipamientos")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public List<EquipmentResponse> listar() {
        return equipmentService.listar();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public EquipmentResponse obtener(@PathVariable Long id) {
        return equipmentService.obtenerPorId(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<EquipmentResponse> crear(@Valid @RequestBody EquipmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipmentService.crear(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public EquipmentResponse actualizar(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        return equipmentService.actualizar(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        equipmentService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
