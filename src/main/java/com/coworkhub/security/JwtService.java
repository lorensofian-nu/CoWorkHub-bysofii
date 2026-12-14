package com.coworkhub.security;

import com.coworkhub.persistence.entity.UserAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Date;

/**
 * Modulo 08: emision y validacion de JWT stateless (vence en 60 minutos).
 * El secreto se inyecta con @Qualifier("jwtSecret") y la hora con @Qualifier("jwtClock").
 */
@Service
public class JwtService {

    private final SecretKey signingKey;
    private final Clock clock;
    private final long expirationMs;

    public JwtService(@Qualifier("jwtSecret") String secret,
                      @Qualifier("jwtClock") Clock clock,
                      @Value("${app.jwt.expiration-ms:3600000}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.clock = clock;
        this.expirationMs = expirationMs;
    }

    public String generarToken(UserAccount cuenta) {
        Long miembroId = cuenta.getMember() == null ? null : cuenta.getMember().getId();
        return Jwts.builder()
                .subject(cuenta.getUsername())
                .claim("role", cuenta.getRole().name())
                .claim("memberId", miembroId)
                .issuedAt(Date.from(clock.instant()))
                .expiration(new Date(clock.millis() + expirationMs))
                .signWith(signingKey)
                .compact();
    }

    public Claims parsearClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .clock(() -> Date.from(clock.instant()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extraerUsername(String token) {
        return parsearClaims(token).getSubject();
    }

    public boolean esValido(String token, String username) {
        return username != null && username.equals(extraerUsername(token));
    }
}
