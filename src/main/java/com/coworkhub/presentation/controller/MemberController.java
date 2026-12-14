package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.MemberService;
import com.coworkhub.persistence.entity.MemberStatus;
import com.coworkhub.presentation.dto.ConsumptionResponse;
import com.coworkhub.presentation.dto.MemberRequest;
import com.coworkhub.presentation.dto.MemberResponse;
import com.coworkhub.presentation.dto.MemberUpdateRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Miembros", description = "Miembros del coworking y su consumo mensual")
@RestController
@RequestMapping("/api/miembros")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @GetMapping
    public List<MemberResponse> listar(@RequestParam(required = false) String nombre,
                                       @RequestParam(required = false) MemberStatus estado) {
        return memberService.listar(nombre, estado);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}")
    public MemberResponse obtener(@PathVariable Long id) {
        return memberService.obtenerPorId(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @PostMapping
    public ResponseEntity<MemberResponse> crear(@Valid @RequestBody MemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.crear(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @PutMapping("/{id}")
    public MemberResponse actualizar(@PathVariable Long id, @Valid @RequestBody MemberUpdateRequest request) {
        return memberService.actualizar(id, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @PatchMapping("/{id}/suspender")
    public MemberResponse suspender(@PathVariable Long id) {
        return memberService.suspender(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @PatchMapping("/{id}/activar")
    public MemberResponse activar(@PathVariable Long id) {
        return memberService.activar(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        memberService.eliminar(id);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST', 'MEMBER')")
    @GetMapping("/{id}/consumo")
    public ConsumptionResponse consumo(@PathVariable Long id,
                                       @RequestParam(required = false) String mes) {
        return memberService.consumo(id, mes);
    }
}
