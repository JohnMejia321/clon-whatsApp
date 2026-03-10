package com.example.demo.domain.port.out;


import com.example.demo.domain.model.User;
import reactor.core.publisher.Mono;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           PUERTO DE SALIDA: TokenServicePort                │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  El dominio necesita generar y validar tokens JWT,          │
 * │  pero no le importa cómo se implementa internamente         │
 * │  (qué librería se usa, qué algoritmo, etc.).                │
 * │                                                             │
 * │  La infraestructura implementa esto con la librería         │
 * │  jjwt (Java JWT).                                           │
 * │                                                             │
 * │  accessToken  → corta duración (1 hora), para autenticar   │
 * │  refreshToken → larga duración (7 días), para renovar      │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface TokenServicePort {

    String generateAccessToken(User user);
    String generateRefreshToken(User user);
    Mono<String> extractUserId(String token);
    Mono<Boolean> validateToken(String token);
    boolean isTokenExpired(String token);
    long getAccessTokenExpiration(); // en segundos
}