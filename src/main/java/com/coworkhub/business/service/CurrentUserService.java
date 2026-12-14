package com.coworkhub.business.service;

import com.coworkhub.business.exception.ForbiddenException;
import com.coworkhub.persistence.entity.Booking;
import com.coworkhub.persistence.entity.Role;
import com.coworkhub.persistence.entity.UserAccount;
import com.coworkhub.persistence.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Usuario autenticado a partir del SecurityContext (modulo 08).
 * Resuelve rol y miembroId para controlar el acceso a los recursos propios.
 */
@Service
public class CurrentUserService {

    private final UserAccountRepository userAccountRepository;

    public CurrentUserService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Transactional(readOnly = true)
    public Optional<UserAccount> cuentaActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return Optional.empty();
        }
        return userAccountRepository.findByUsername(authentication.getName());
    }

    @Transactional(readOnly = true)
    public Role rolActual() {
        return cuentaActual().map(UserAccount::getRole).orElse(null);
    }

    @Transactional(readOnly = true)
    public Optional<Long> miembroIdActual() {
        return cuentaActual()
                .map(UserAccount::getMember)
                .filter(java.util.Objects::nonNull)
                .map(m -> m.getId());
    }

    public boolean esStaff() {
        Role rol = rolActual();
        return rol == Role.ADMIN || rol == Role.RECEPTIONIST;
    }

    public boolean esMember() {
        return rolActual() == Role.MEMBER;
    }

    /** Un MEMBER solo puede acceder a sus propios datos (403 si pide los de otro). */
    public void verificarMiembroPropio(Long miembroId) {
        if (esMember()) {
            Optional<Long> propio = miembroIdActual();
            if (propio.isEmpty() || !propio.get().equals(miembroId)) {
                throw new ForbiddenException("Acceso denegado: solo puede acceder a sus propios datos");
            }
        }
    }

    public void verificarReservaPropia(Booking booking) {
        if (esMember()) {
            verificarMiembroPropio(booking.getMember().getId());
        }
    }
}
