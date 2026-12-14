package com.coworkhub.security;

import com.coworkhub.persistence.repository.UserAccountRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoworkUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public CoworkUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return userAccountRepository.findByUsername(username)
                .map(cuenta -> User.builder()
                        .username(cuenta.getUsername())
                        .password(cuenta.getPassword())
                        .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + cuenta.getRole().name())))
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }
}
