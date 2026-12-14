package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.BookingService;
import com.coworkhub.persistence.entity.BookingStatus;
import com.coworkhub.presentation.dto.AddServiceRequest;
import com.coworkhub.presentation.dto.BookingRequest;
import com.coworkhub.presentation.dto.BookingResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Reservas", description = "Reservas de salas con servicios adicionales")
@RestController
@RequestMapping("/api/reservas")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @PostMapping
    public ResponseEntity<BookingResponse> crear(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.crear(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}")
    public BookingResponse obtener(@PathVariable Long id) {
        return bookingService.obtenerPorId(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping
    public List<BookingResponse> listar(@RequestParam(required = false) Long miembroId,
                                        @RequestParam(required = false) Long salaId,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                        @RequestParam(required = false) BookingStatus estado) {
        return bookingService.listar(miembroId, salaId, fecha, estado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @PostMapping("/{id}/servicios")
    public BookingResponse agregarServicio(@PathVariable Long id, @Valid @RequestBody AddServiceRequest request) {
        return bookingService.agregarServicio(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @DeleteMapping("/{id}/servicios/{servicioId}")
    public ResponseEntity<Void> quitarServicio(@PathVariable Long id, @PathVariable Long servicioId) {
        // Tabla 11 del enunciado: todo DELETE responde 200 sin cuerpo.
        bookingService.quitarServicio(id, servicioId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @PostMapping("/{id}/confirmar")
    public BookingResponse confirmar(@PathVariable Long id) {
        return bookingService.confirmar(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @PostMapping("/{id}/cancelar")
    public BookingResponse cancelar(@PathVariable Long id) {
        return bookingService.cancelar(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @PostMapping("/{id}/completar")
    public BookingResponse completar(@PathVariable Long id) {
        return bookingService.completar(id);
    }
}
