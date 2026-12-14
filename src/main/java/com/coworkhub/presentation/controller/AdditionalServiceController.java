package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.AdditionalServiceCatalogService;
import com.coworkhub.presentation.dto.AdditionalServiceRequest;
import com.coworkhub.presentation.dto.AdditionalServiceResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Servicios adicionales", description = "Catalogo de servicios que se pueden agregar a una reserva")
@RestController
@RequestMapping("/api/servicios-adicionales")
public class AdditionalServiceController {

    private final AdditionalServiceCatalogService catalogService;

    public AdditionalServiceController(AdditionalServiceCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public List<AdditionalServiceResponse> listar() {
        return catalogService.listar();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    public AdditionalServiceResponse obtener(@PathVariable Long id) {
        return catalogService.obtenerPorId(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<AdditionalServiceResponse> crear(@Valid @RequestBody AdditionalServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.crear(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public AdditionalServiceResponse actualizar(@PathVariable Long id, @Valid @RequestBody AdditionalServiceRequest request) {
        return catalogService.actualizar(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        catalogService.eliminar(id);
        return ResponseEntity.ok().build();
    }
}
