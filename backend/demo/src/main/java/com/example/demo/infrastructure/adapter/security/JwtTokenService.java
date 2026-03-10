package com.example.demo.infrastructure.adapter.security;

import com.example.demo.domain.model.User;
import com.example.demo.domain.port.out.TokenServicePort;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Implementación de TokenServicePort usando JWT (jjwt).
 */
@Slf4j
@Service
public class JwtTokenService implements TokenServicePort {

    // Clave secreta - en producción debe venir de variables de entorno
    @Value("${jwt.secret:mySuperSecretKeyThatIsAtLeast256BitsLongForHS256Algorithm}")
    private String secret;

    @Value("${jwt.access-token-expiration:3600000}") // 1 hora en ms
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration:604800000}") // 7 días en ms
    private long refreshTokenExpiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String generateAccessToken(User user) {
        return generateToken(user, accessTokenExpiration, "access");
    }

    @Override
    public String generateRefreshToken(User user) {
        return generateToken(user, refreshTokenExpiration, "refresh");
    }

    private String generateToken(User user, long expiration, String type) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(user.getId())
                .claim("email", user.getEmail())
                .claim("username", user.getUsername())
                .claim("type", type)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    @Override
    public Mono<String> extractUserId(String token) {
        return Mono.fromCallable(() -> {
            try {
                Claims claims = Jwts.parser()
                        .verifyWith(getSigningKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();
                return claims.getSubject();
            } catch (JwtException e) {
                log.error("Error extracting userId from token: {}", e.getMessage());
                throw new IllegalArgumentException("Invalid token");
            }
        });
    }

    @Override
    public Mono<Boolean> validateToken(String token) {
        return Mono.fromCallable(() -> {
            try {
                Jwts.parser()
                        .verifyWith(getSigningKey())
                        .build()
                        .parseSignedClaims(token);
                return true;
            } catch (JwtException e) {
                log.error("Token validation failed: {}", e.getMessage());
                return false;
            }
        });
    }

    @Override
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getExpiration().before(new Date());
        } catch (JwtException e) {
            return true;
        }
    }

    @Override
    public long getAccessTokenExpiration() {
        return accessTokenExpiration / 1000; // Convertir a segundos
    }
}
