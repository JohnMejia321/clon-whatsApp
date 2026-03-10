package com.example.demo.application.usecase;


import com.example.demo.domain.exception.ChatNotFoundException;
import com.example.demo.domain.exception.UnauthorizedException;
import com.example.demo.domain.exception.UserNotFoundException;
import com.example.demo.domain.model.Chat;
import com.example.demo.domain.port.in.ChatUseCase;
import com.example.demo.domain.port.out.ChatRepositoryPort;
import com.example.demo.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           CASO DE USO: ChatUseCaseImpl                      │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Maneja la lógica de chats privados y grupos.               │
 * │                                                             │
 * │  findOrCreatePrivateChat:                                   │
 * │  Primero busca si ya existe un chat entre los dos usuarios. │
 * │  Si existe → lo devuelve.                                   │
 * │  Si no existe → lo crea nuevo.                              │
 * │  Esto es crucial para no tener chats duplicados.            │
 * │                                                             │
 * │  Operador switchIfEmpty:                                    │
 * │  switchIfEmpty(alternativa) → si el Mono viene vacío        │
 * │  (no encontró datos), ejecuta la alternativa.               │
 * └─────────────────────────────────────────────────────────────┘
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatUseCaseImpl implements ChatUseCase {

    private final ChatRepositoryPort chatRepository;
    private final UserRepositoryPort userRepository;

    @Override
    public Mono<Chat> findById(String chatId, String requestingUserId) {
        return chatRepository.findById(chatId)
                .switchIfEmpty(Mono.error(new ChatNotFoundException(chatId)))
                .flatMap(chat -> {
                    // Verificar que el usuario es miembro del chat
                    if (!chat.hasMember(requestingUserId)) {
                        return Mono.error(new UnauthorizedException("ver este chat"));
                    }
                    return Mono.just(chat);
                });
    }

    @Override
    public Flux<Chat> findChatsByUser(String userId) {
        return chatRepository.findByMemberId(userId);
    }

    @Override
    public Mono<Chat> findOrCreatePrivateChat(String userId1, String userId2) {
        log.info("Buscando/creando chat privado entre {} y {}", userId1, userId2);

        // Intentar encontrar el chat existente
        return chatRepository.findPrivateChatBetween(userId1, userId2)
                .switchIfEmpty(
                        // No existe → crearlo
                        Mono.zip(
                                userRepository.findById(userId1)
                                        .switchIfEmpty(Mono.error(new UserNotFoundException(userId1))),
                                userRepository.findById(userId2)
                                        .switchIfEmpty(Mono.error(new UserNotFoundException(userId2)))
                        ).flatMap(tuple -> {
                            Chat newChat = Chat.builder()
                                    .type(Chat.ChatType.PRIVATE)
                                    .memberIds(Set.of(userId1, userId2))
                                    .createdBy(userId1)
                                    .createdAt(LocalDateTime.now())
                                    .active(true)
                                    .build();
                            return chatRepository.save(newChat);
                        })
                );
    }

    @Override
    public Mono<Chat> createGroup(CreateGroupCommand command) {
        log.info("Creando grupo: {}", command.name());

        // Asegurarse de que el creador esté en la lista de miembros y admins
        Set<String> allMembers = new HashSet<>(command.memberIds());
        allMembers.add(command.createdBy());

        Chat group = Chat.builder()
                .type(Chat.ChatType.GROUP)
                .name(command.name())
                .description(command.description())
                .memberIds(allMembers)
                .adminIds(Set.of(command.createdBy())) // solo el creador es admin al inicio
                .createdBy(command.createdBy())
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();

        return chatRepository.save(group);
    }

    @Override
    public Mono<Chat> updateGroup(String chatId, String requestingUserId, UpdateGroupCommand command) {
        return chatRepository.findById(chatId)
                .switchIfEmpty(Mono.error(new ChatNotFoundException(chatId)))
                .flatMap(chat -> {
                    if (!chat.isAdmin(requestingUserId)) {
                        return Mono.error(new UnauthorizedException("editar este grupo"));
                    }
                    Chat updated = chat.toBuilder()
                            .name(command.name() != null ? command.name() : chat.getName())
                            .description(command.description() != null ? command.description() : chat.getDescription())
                            .avatarUrl(command.avatarUrl() != null ? command.avatarUrl() : chat.getAvatarUrl())
                            .build();
                    return chatRepository.update(updated);
                });
    }

    @Override
    public Mono<Chat> addMembersToGroup(String chatId, String requestingUserId, Set<String> newMemberIds) {
        return chatRepository.findById(chatId)
                .switchIfEmpty(Mono.error(new ChatNotFoundException(chatId)))
                .flatMap(chat -> {
                    // Usar la regla de negocio del dominio
                    if (!chat.canAddMembers(requestingUserId)) {
                        return Mono.error(new UnauthorizedException("agregar miembros a este grupo"));
                    }
                    Set<String> updatedMembers = new HashSet<>(chat.getMemberIds());
                    updatedMembers.addAll(newMemberIds);
                    return chatRepository.update(chat.toBuilder().memberIds(updatedMembers).build());
                });
    }

    @Override
    public Mono<Void> removeMemberFromGroup(String chatId, String requestingUserId, String memberToRemoveId) {
        return chatRepository.findById(chatId)
                .switchIfEmpty(Mono.error(new ChatNotFoundException(chatId)))
                .flatMap(chat -> {
                    boolean isSelf = requestingUserId.equals(memberToRemoveId);
                    boolean isAdmin = chat.isAdmin(requestingUserId);
                    if (!isSelf && !isAdmin) {
                        return Mono.error(new UnauthorizedException("eliminar miembros de este grupo"));
                    }
                    Set<String> updatedMembers = new HashSet<>(chat.getMemberIds());
                    updatedMembers.remove(memberToRemoveId);
                    return chatRepository.update(chat.toBuilder().memberIds(updatedMembers).build());
                })
                .then();
    }

    @Override
    public Mono<Void> leaveGroup(String chatId, String userId) {
        return removeMemberFromGroup(chatId, userId, userId);
    }

    @Override
    public Mono<Void> deleteChat(String chatId, String userId) {
        return chatRepository.findById(chatId)
                .switchIfEmpty(Mono.error(new ChatNotFoundException(chatId)))
                .flatMap(chat -> {
                    if (!chat.hasMember(userId)) {
                        return Mono.error(new UnauthorizedException("eliminar este chat"));
                    }
                    return chatRepository.delete(chatId);
                });
    }
}