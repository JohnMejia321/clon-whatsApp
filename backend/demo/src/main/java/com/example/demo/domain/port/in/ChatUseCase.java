package com.example.demo.domain.port.in;


import com.example.demo.domain.model.Chat;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.Set;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │              PUERTO DE ENTRADA: ChatUseCase                  │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Maneja la creación y gestión de chats:                     │
 * │  - Crear chat privado entre dos usuarios                    │
 * │  - Crear grupo con múltiples usuarios                       │
 * │  - Añadir/eliminar miembros de un grupo                     │
 * │  - Obtener todos los chats de un usuario                    │
 * │                                                             │
 * │  Nota: "findOrCreatePrivateChat" es importante porque       │
 * │  no debemos crear dos chats privados entre las mismas       │
 * │  dos personas. Si ya existe, lo devolvemos.                 │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface ChatUseCase {

    Mono<Chat> findById(String chatId, String requestingUserId);
    Flux<Chat> findChatsByUser(String userId);
    Mono<Chat> findOrCreatePrivateChat(String userId1, String userId2);
    Mono<Chat> createGroup(CreateGroupCommand command);
    Mono<Chat> updateGroup(String chatId, String requestingUserId, UpdateGroupCommand command);
    Mono<Chat> addMembersToGroup(String chatId, String requestingUserId, Set<String> newMemberIds);
    Mono<Void> removeMemberFromGroup(String chatId, String requestingUserId, String memberToRemoveId);
    Mono<Void> leaveGroup(String chatId, String userId);
    Mono<Void> deleteChat(String chatId, String userId);

    record CreateGroupCommand(
            String name,
            String description,
            String createdBy,
            Set<String> memberIds
    ) {}

    record UpdateGroupCommand(
            String name,
            String description,
            String avatarUrl
    ) {}
}