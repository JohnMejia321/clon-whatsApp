package com.example.demo.application.usecase;


import com.example.demo.domain.exception.UnauthorizedException;
import com.example.demo.domain.exception.UserNotFoundException;
import com.example.demo.domain.model.User;
import com.example.demo.domain.port.in.UserUseCase;
import com.example.demo.domain.port.out.NotificationPublisherPort;
import com.example.demo.domain.port.out.UserRepositoryPort;
import com.example.demo.domain.model.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashSet;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           CASO DE USO: UserUseCaseImpl                      │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Maneja todas las operaciones de usuarios.                  │
 * │                                                             │
 * │  Cosas importantes aquí:                                    │
 * │                                                             │
 * │  1. updateStatus notifica via WebSocket a todos los         │
 * │     usuarios que estén en línea cuando alguien cambia       │
 * │     su estado. Así el frontend puede mostrar "en línea".    │
 * │                                                             │
 * │  2. blockUser/unblockUser usa el modelo inmutable:          │
 * │     creamos un nuevo Set con/sin el ID bloqueado y          │
 * │     devolvemos un nuevo User con ese Set.                   │
 * └─────────────────────────────────────────────────────────────┘
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserUseCaseImpl implements UserUseCase {

    private final UserRepositoryPort userRepository;
    private final NotificationPublisherPort notificationPublisher;

    @Override
    public Mono<User> findById(String userId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException(userId)));
    }

    @Override
    public Mono<User> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new UserNotFoundException(email)));
    }

    @Override
    public Flux<User> searchUsers(String query, String currentUserId) {
        // Busca usuarios por username o displayName, excluyendo al propio usuario
        return userRepository.searchByUsernameOrDisplayName(query)
                .filter(user -> !user.getId().equals(currentUserId));
    }

    @Override
    public Flux<User> findOnlineUsers(String currentUserId) {
        return userRepository.findByStatus(User.UserStatus.ONLINE)
                .filter(user -> !user.getId().equals(currentUserId));
    }

    @Override
    public Mono<User> updateProfile(String userId, UpdateProfileCommand command) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException(userId)))
                .map(existing -> existing.toBuilder()
                        .displayName(command.displayName() != null ? command.displayName() : existing.getDisplayName())
                        .about(command.about() != null ? command.about() : existing.getAbout())
                        .avatarUrl(command.avatarUrl() != null ? command.avatarUrl() : existing.getAvatarUrl())
                        .phone(command.phone() != null ? command.phone() : existing.getPhone())
                        .build())
                .flatMap(userRepository::update);
    }

    @Override
    public Mono<User> updateStatus(String userId, User.UserStatus status) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException(userId)))
                .map(user -> user.withStatus(status))
                .flatMap(userRepository::update)
                .flatMap(updatedUser -> {
                    // Notificar a todos los usuarios online del cambio de estado
                    // Esto dispara un evento WebSocket a los clientes conectados
                    Notification.NotificationType notifType = status == User.UserStatus.ONLINE
                            ? Notification.NotificationType.USER_ONLINE
                            : Notification.NotificationType.USER_OFFLINE;

                    Notification notification = Notification.builder()
                            .recipientId("broadcast") // para todos
                            .type(notifType)
                            .senderId(userId)
                            .payload("{\"userId\":\"" + userId + "\",\"status\":\"" + status + "\"}")
                            .createdAt(LocalDateTime.now())
                            .build();

                    // Publicar y retornar el usuario actualizado
                    return notificationPublisher.publishToUsers(
                            java.util.Set.of(userId), // simplificado: en prod notificarías a contactos
                            notification
                    ).thenReturn(updatedUser);
                });
    }

    @Override
    public Mono<User> updateLastSeen(String userId) {
        return userRepository.findById(userId)
                .map(user -> user.toBuilder()
                        .lastSeen(LocalDateTime.now())
                        .build())
                .flatMap(userRepository::update);
    }

    @Override
    public Mono<Void> blockUser(String userId, String userToBlockId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException(userId)))
                .map(user -> {
                    // HashSet para poder modificar (el Set original puede ser inmutable)
                    var blocked = new HashSet<>(
                            user.getBlockedUserIds() != null ? user.getBlockedUserIds() : new HashSet<>()
                    );
                    blocked.add(userToBlockId);
                    return user.toBuilder().blockedUserIds(blocked).build();
                })
                .flatMap(userRepository::update)
                .then();
    }

    @Override
    public Mono<Void> unblockUser(String userId, String userToUnblockId) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException(userId)))
                .map(user -> {
                    var blocked = new HashSet<>(
                            user.getBlockedUserIds() != null ? user.getBlockedUserIds() : new HashSet<>()
                    );
                    blocked.remove(userToUnblockId);
                    return user.toBuilder().blockedUserIds(blocked).build();
                })
                .flatMap(userRepository::update)
                .then();
    }

    @Override
    public Flux<User> getContacts(String userId) {
        // En una app real, tendríamos una tabla de contactos.
        // Por simplicidad, retornamos todos los usuarios excepto el actual.
        return userRepository.searchByUsernameOrDisplayName("")
                .filter(user -> !user.getId().equals(userId));
    }
}