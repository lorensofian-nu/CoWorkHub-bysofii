package com.coworkhub.business.service.impl;

import com.coworkhub.business.service.AuthService;
import com.coworkhub.business.service.CurrentUserService;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.UserAccountRepository;
import com.coworkhub.presentation.dto.AuthResponse;
import com.coworkhub.presentation.dto.LoginRequest;
import com.coworkhub.presentation.dto.PerfilResponse;
import com.coworkhub.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserAccountRepository userAccountRepository;
    private final CurrentUserService currentUserService;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService,
                           UserAccountRepository userAccountRepository, CurrentUserService currentUserService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userAccountRepository = userAccountRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserAccount cuenta = userAccountRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));
        String token = jwtService.generarToken(cuenta);
        Long miembroId = cuenta.getMember() == null ? null : cuenta.getMember().getId();
        return new AuthResponse(token, cuenta.getUsername(), cuenta.getRole().name(), miembroId);
    }

    @Override
    public PerfilResponse perfil() {
        UserAccount cuenta = currentUserService.cuentaActual()
                .orElseThrow(() -> new BadCredentialsException("No autenticado"));
        Long miembroId = currentUserService.miembroIdActual().orElse(null);
        return new PerfilResponse(cuenta.getUsername(), cuenta.getRole().name(), miembroId);
    }
}
