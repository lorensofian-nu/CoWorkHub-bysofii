package com.coworkhub.business.service;

import com.coworkhub.presentation.dto.AuthResponse;
import com.coworkhub.presentation.dto.LoginRequest;
import com.coworkhub.presentation.dto.PerfilResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    PerfilResponse perfil();
}
