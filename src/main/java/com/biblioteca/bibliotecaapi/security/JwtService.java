package com.biblioteca.bibliotecaapi.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    private static final Duration EXPIRACION = Duration.ofHours(24);

    private final SecretKey clave;
    private final JwtParser parser;

    public JwtService(@Value("${BIBLIOTECA_JWT_SECRET}") String secreto) {
        byte[] bytes = Decoders.BASE64.decode(secreto);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("BIBLIOTECA_JWT_SECRET debe contener al menos 32 bytes en Base64");
        }
        clave = new SecretKeySpec(bytes, "HmacSHA256");
        parser = Jwts.parser()
                .verifyWith(clave)
                .sig().clear().add(Jwts.SIG.HS256).and()
                .build();
    }

    public String generarToken(String username) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(EXPIRACION)))
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    public String obtenerUsername(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        String username = claims.getSubject();
        if (claims.getExpiration() == null || username == null || username.isBlank()) {
            throw new JwtException("El token requiere usuario y fecha de expiración");
        }
        return username;
    }

    public boolean esTokenValido(String token) {
        return buscarUsername(token).isPresent();
    }

    Optional<String> buscarUsername(String token) {
        try {
            return Optional.of(obtenerUsername(token));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
