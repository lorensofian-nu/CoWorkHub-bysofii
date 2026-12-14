package com.coworkhub.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;

/**
 * Modulo 02: configuracion con beans, @Value, @Primary/@Qualifier y @PostConstruct.
 * El Clock se inyecta en los servicios para poder fijar "ahora" en las pruebas
 * (RN-03 y RN-08 dependen de la hora actual).
 */
@Configuration
public class AppConfig {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms:3600000}")
    private long jwtExpirationMs;

    @PostConstruct
    public void validarConfiguracion() {
        if (jwtSecret == null || jwtSecret.length() < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret debe tener al menos 32 caracteres para firmar el JWT");
        }
        if (jwtExpirationMs <= 0) {
            throw new IllegalStateException("app.jwt.expiration-ms debe ser positivo");
        }
    }

    @Bean
    @Primary
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean("jwtClock")
    public Clock jwtClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Secreto accesible como bean con nombre; JwtService lo inyecta con @Qualifier("jwtSecret").
    @Bean("jwtSecret")
    public String jwtSecretValue(@Value("${app.jwt.secret}") String secret) {
        return secret;
    }
}
