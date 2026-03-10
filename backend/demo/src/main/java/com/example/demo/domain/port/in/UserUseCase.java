package com.example.demo.domain.port.in;

import com.example.demo.domain.model.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │              PUERTO DE ENTRADA: UserUseCase                  │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Define todas las operaciones relacionadas con usuarios:    │
 * │  - ver perfil                                               │
 * │  - actualizar perfil                                        │
 * │  - buscar contactos                                         │
 * │  - cambiar estado (online/offline)                          │
 * │  - bloquear/desbloquear usuarios                            │
 * │                                                             │
 * │  Nota sobre Flux<T> vs Mono<T>:                             │
 * │  Mono<T>  = 0 o 1 resultado (como Optional<T> reactivo)    │
 * │  Flux<T>  = 0 a N resultados (como Stream<T> reactivo)     │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface UserUseCase {

    Mono<User> findById(String userId);
    Mono<User> findByEmail(String email);
    Flux<User> searchUsers(String query, String currentUserId);
    Flux<User> findOnlineUsers(String currentUserId);
    Mono<User> updateProfile(String userId, UpdateProfileCommand command);
    Mono<User> updateStatus(String userId, User.UserStatus status);
    Mono<User> updateLastSeen(String userId);
    Mono<Void> blockUser(String userId, String userToBlockId);
    Mono<Void> unblockUser(String userId, String userToUnblockId);
    Flux<User> getContacts(String userId);

    record UpdateProfileCommand(
            String displayName,
            String about,
            String avatarUrl,
            String phone
    ) {}
}