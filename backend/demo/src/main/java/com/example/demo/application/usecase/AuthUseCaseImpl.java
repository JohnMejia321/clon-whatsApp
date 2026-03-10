package com.example.demo.application.usecase;


import com.example.demo.domain.exception.InvalidCredentialsException;
import com.example.demo.domain.exception.InvalidTokenException;
import com.example.demo.domain.exception.UserAlreadyExistsException;
import com.example.demo.domain.model.User;
import com.example.demo.domain.port.in.AuthUseCase;
import com.example.demo.domain.port.out.TokenServicePort;
import com.example.demo.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashSet;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           CASO DE USO: AuthUseCaseImpl                      │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Implementa AuthUseCase (Puerto de Entrada).                │
 * │  Usa UserRepositoryPort y TokenServicePort (Puertos Salida).│
 * │                                                             │
 * │  @Service → Spring lo registra como bean                    │
 * │  @RequiredArgsConstructor → Lombok genera constructor con   │
 * │    todos los campos final (inyección por constructor)       │
 * │  @Slf4j → Lombok genera un logger "log"                     │
 * │                                                             │
 * │  FLUJO DE REGISTRO:                                         │
 * │  1. Verificar que el email no existe                        │
 * │  2. Verificar que el username no existe                     │
 * │  3. Hashear la contraseña con BCrypt                        │
 * │  4. Crear el modelo de dominio User                         │
 * │  5. Guardar en la BD                                        │
 * │  6. Generar tokens JWT                                      │
 * │  7. Devolver AuthResult                                     │
 * │                                                             │
 * │  FLUJO DE LOGIN:                                            │
 * │  1. Buscar usuario por email                                │
 * │  2. Verificar contraseña con BCrypt                         │
 * │  3. Actualizar estado a ONLINE                              │
 * │  4. Generar tokens JWT                                      │
 * │  5. Devolver AuthResult                                     │
 * └─────────────────────────────────────────────────────────────┘
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthUseCaseImpl implements AuthUseCase {

    private final UserRepositoryPort userRepository;
    private final TokenServicePort tokenService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<AuthResult> register(RegisterCommand command) {
        log.info("Registrando nuevo usuario: {}", command.email());

        // Paso 1: verificar email único
        return userRepository.existsByEmail(command.email())
                .flatMap(emailExists -> {
                    if (emailExists) {
                        return Mono.error(new UserAlreadyExistsException(command.email()));
                    }
                    // Paso 2: verificar username único
                    return userRepository.existsByUsername(command.username());
                })
                .flatMap(usernameExists -> {
                    if (usernameExists) {
                        return Mono.error(new UserAlreadyExistsException(
                                "username: " + command.username()
                        ));
                    }
                    // Paso 3 y 4: hashear contraseña y construir el modelo de dominio
                    User newUser = User.builder()
                            .username(command.username())
                            .email(command.email())
                            .password(passwordEncoder.encode(command.password())) // BCrypt
                            .displayName(command.displayName())
                            .phone(command.phone())
                            .about("¡Hola! Estoy usando WhatsApp Clone")
                            .status(User.UserStatus.OFFLINE)
                            .lastSeen(LocalDateTime.now())
                            .createdAt(LocalDateTime.now())
                            .blockedUserIds(new HashSet<>())
                            .active(true)
                            .build();

                    // Paso 5: guardar en base de datos
                    return userRepository.save(newUser);
                })
                // Paso 6 y 7: generar tokens y devolver resultado
                .map(savedUser -> buildAuthResult(savedUser));
    }

    @Override
    public Mono<AuthResult> login(LoginCommand command) {
        log.info("Login intento para: {}", command.email());

        return userRepository.findByEmail(command.email())
                .switchIfEmpty(Mono.error(new InvalidCredentialsException()))
                .flatMap(user -> {
                    // Verificar contraseña: passwordEncoder.matches compara
                    // la contraseña plana con el hash guardado en BD
                    if (!passwordEncoder.matches(command.password(), user.getPassword())) {
                        log.warn("Contraseña incorrecta para: {}", command.email());
                        return Mono.error(new InvalidCredentialsException());
                    }
                    // Actualizar estado a ONLINE
                    User onlineUser = user.withStatus(User.UserStatus.ONLINE);
                    return userRepository.update(onlineUser);
                })
                .map(user -> buildAuthResult(user));
    }

    @Override
    public Mono<Void> logout(String userId) {
        log.info("Logout para usuario: {}", userId);
        return userRepository.findById(userId)
                .flatMap(user -> {
                    User offlineUser = user.withStatus(User.UserStatus.OFFLINE);
                    return userRepository.update(offlineUser);
                })
                .then(); // .then() convierte Mono<User> en Mono<Void>
    }

    @Override
    public Mono<AuthResult> refreshToken(String refreshToken) {
        return tokenService.validateToken(refreshToken)
                .flatMap(isValid -> {
                    if (!isValid) {
                        return Mono.error(new InvalidTokenException());
                    }
                    return tokenService.extractUserId(refreshToken);
                })
                .flatMap(userRepository::findById)
                .map(user -> buildAuthResult(user));
    }

    // ══════════════════════════════════════════
    // MÉTODO PRIVADO AUXILIAR
    // ══════════════════════════════════════════

    /**
     * Construye el AuthResult con los tokens JWT para un usuario.
     */
    private AuthResult buildAuthResult(User user) {
        String accessToken = tokenService.generateAccessToken(user);
        String refreshToken = tokenService.generateRefreshToken(user);
        return new AuthResult(
                user,
                accessToken,
                refreshToken,
                tokenService.getAccessTokenExpiration()
        );
    }
}