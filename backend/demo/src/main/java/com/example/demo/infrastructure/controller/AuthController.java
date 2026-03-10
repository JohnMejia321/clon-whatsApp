package com.example.demo.infrastructure.controller;

import com.example.demo.domain.port.in.AuthUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Controlador REST para autenticación.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCase authUseCase;

    @PostMapping("/register")
    public Mono<ResponseEntity<?>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Solicitud de registro para: {}", request.email());
        
        AuthUseCase.RegisterCommand command = new AuthUseCase.RegisterCommand(
                request.username(),
                request.email(),
                request.password(),
                request.displayName(),
                request.phone()
        );
        
        return authUseCase.register(command)
                .map(result -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(AuthResponse.fromAuthResult(result)));
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<?>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Solicitud de login para: {}", request.email());
        
        AuthUseCase.LoginCommand command = new AuthUseCase.LoginCommand(
                request.email(),
                request.password()
        );
        
        return authUseCase.login(command)
                .map(result -> ResponseEntity.ok(AuthResponse.fromAuthResult(result)));
    }

    @PostMapping("/refresh")
    public Mono<ResponseEntity<?>> refreshToken(@RequestBody RefreshTokenRequest request) {
        log.info("Solicitud de refresh token");
        
        return authUseCase.refreshToken(request.refreshToken())
                .map(result -> ResponseEntity.ok(AuthResponse.fromAuthResult(result)));
    }

    @PostMapping("/logout")
    public Mono<ResponseEntity<?>> logout(@RequestHeader("Authorization") String authHeader) {
        String userId = extractUserIdFromHeader(authHeader);
        log.info("Logout para usuario: {}", userId);
        
        return authUseCase.logout(userId)
                .thenReturn(ResponseEntity.ok(Map.of("message", "Logged out successfully")));
    }

    private String extractUserIdFromHeader(String authHeader) {
        // Extraer userId del token JWT
        // En una implementación real, esto vendría del SecurityContext
        return "extracted-user-id";
    }

    // ═══════════════════════════════════════════════════════════════
    // REQUEST DTOs
    // ═══════════════════════════════════════════════════════════════

    public record RegisterRequest(
            String username,
            String email,
            String password,
            String displayName,
            String phone
    ) {}

    public record LoginRequest(
            String email,
            String password
    ) {}

    public record RefreshTokenRequest(
            String refreshToken
    ) {}

    // ═══════════════════════════════════════════════════════════════
    // RESPONSE DTO
    // ═══════════════════════════════════════════════════════════════

    public record AuthResponse(
            String userId,
            String username,
            String email,
            String displayName,
            String avatarUrl,
            String accessToken,
            String refreshToken,
            long expiresIn
    ) {
        public static AuthResponse fromAuthResult(AuthUseCase.AuthResult result) {
            return new AuthResponse(
                    result.user().getId(),
                    result.user().getUsername(),
                    result.user().getEmail(),
                    result.user().getDisplayName(),
                    result.user().getAvatarUrl(),
                    result.accessToken(),
                    result.refreshToken(),
                    result.expiresIn()
            );
        }
    }
}
