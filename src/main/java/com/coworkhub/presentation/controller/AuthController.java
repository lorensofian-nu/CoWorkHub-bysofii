package com.coworkhub.presentation.controller;

import com.coworkhub.business.service.AuthService;
import com.coworkhub.presentation.dto.AuthResponse;
import com.coworkhub.presentation.dto.LoginRequest;
import com.coworkhub.presentation.dto.PerfilResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Autenticacion", description = "Login con JWT (60 minutos) y perfil del usuario")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Iniciar sesion", description = "Devuelve un JWT valido por 60 minutos (RF-11)")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Perfil", description = "Usuario, rol y miembroId del token (RF-14)")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/perfil")
    public PerfilResponse perfil() {
        return authService.perfil();
    }
}
