package com.example.demo.domain.port.in;


import com.example.demo.domain.model.User;
import reactor.core.publisher.Mono;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │              PUERTO DE ENTRADA: AuthUseCase                  │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  ¿Qué es un Puerto de Entrada (Driving Port)?               │
 * │                                                             │
 * │  Es una INTERFAZ que define QUÉ puede hacer la aplicación.  │
 * │  El Controller HTTP la llama → el Use Case la implementa.  │
 * │                                                             │
 * │  Flujo:                                                     │
 * │  HTTP Request → Controller → [este puerto] → Use Case       │
 * │                                                             │
 * │  ¿Por qué Mono<T>?                                          │
 * │  Porque usamos WebFlux (reactivo). Mono<T> = 0 o 1 valor    │
 * │  asíncrono. Es como una promesa (Promise en JS).            │
 * │                                                             │
 * │  Los Commands (records) son objetos inmutables que          │
 * │  llevan los datos de entrada de cada operación.             │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface AuthUseCase {

    /**
     * Registra un nuevo usuario en el sistema.
     * Retorna el usuario creado (sin la contraseña).
     */
    Mono<AuthResult> register(RegisterCommand command);

    /**
     * Autentica un usuario y genera un token JWT.
     */
    Mono<AuthResult> login(LoginCommand command);

    /**
     * Invalida el token del usuario (logout).
     */
    Mono<Void> logout(String userId);

    /**
     * Refresca el token JWT antes de que expire.
     */
    Mono<AuthResult> refreshToken(String refreshToken);

    // ══════════════════════════════════════════
    // COMMANDS — objetos de entrada (inmutables)
    // Los records de Java 16+ son perfectos para esto:
    // son inmutables, tienen equals/hashCode/toString automáticos
    // ══════════════════════════════════════════

    record RegisterCommand(
            String username,
            String email,
            String password,
            String displayName,
            String phone
    ) {}

    record LoginCommand(
            String email,
            String password
    ) {}

    // ══════════════════════════════════════════
    // RESULT — lo que devuelve el login/register
    // ══════════════════════════════════════════

    record AuthResult(
            User user,
            String accessToken,   // token JWT de corta duración (1h)
            String refreshToken,  // token de larga duración (7 días)
            long expiresIn        // segundos hasta que expira el accessToken
    ) {}
}