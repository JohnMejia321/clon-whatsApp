package com.example.demo.application.usecase;


import com.example.demo.domain.exception.ChatNotFoundException;
import com.example.demo.domain.exception.MessageNotFoundException;
import com.example.demo.domain.exception.UnauthorizedException;
import com.example.demo.domain.model.Chat;
import com.example.demo.domain.model.Message;
import com.example.demo.domain.model.Notification;
import com.example.demo.domain.port.in.MessageUseCase;
import com.example.demo.domain.port.out.ChatRepositoryPort;
import com.example.demo.domain.port.out.MessageRepositoryPort;
import com.example.demo.domain.port.out.NotificationPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           CASO DE USO: MessageUseCaseImpl                   │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  El más importante: maneja el envío y recepción de mensajes │
 * │                                                             │
 * │  FLUJO DE sendMessage:                                      │
 * │  1. Buscar el chat → verificar que existe                   │
 * │  2. Verificar que el sender es miembro del chat             │
 * │  3. Crear el objeto Message (dominio, inmutable)            │
 * │  4. Guardarlo en MongoDB                                    │
 * │  5. Actualizar el "último mensaje" del chat                 │
 * │  6. Publicar notificación WebSocket a todos los miembros    │
 * │     del chat excepto al sender                              │
 * │  7. Devolver el mensaje guardado                            │
 * │                                                             │
 * │  El paso 6 es lo que hace que WhatsApp sea "tiempo real":   │
 * │  cuando guardamos en BD, inmediatamente avisamos via        │
 * │  WebSocket a todos los que deberían recibir el mensaje.     │
 * └─────────────────────────────────────────────────────────────┘
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageUseCaseImpl implements MessageUseCase {

    private final MessageRepositoryPort messageRepository;
    private final ChatRepositoryPort chatRepository;
    private final NotificationPublisherPort notificationPublisher;

    @Override
    public Mono<Message> sendMessage(SendMessageCommand command) {
        log.info("Enviando mensaje en chat {} de usuario {}", command.chatId(), command.senderId());

        return chatRepository.findById(command.chatId())
                .switchIfEmpty(Mono.error(new ChatNotFoundException(command.chatId())))
                .flatMap(chat -> {
                    // Verificar permisos usando la regla del dominio
                    if (!chat.canSendMessages(command.senderId())) {
                        return Mono.error(new UnauthorizedException("enviar mensajes en este chat"));
                    }

                    // Construir el mensaje (modelo de dominio)
                    Message message = Message.builder()
                            .chatId(command.chatId())
                            .senderId(command.senderId())
                            .content(command.content())
                            .type(command.type() != null ? command.type() : Message.MessageType.TEXT)
                            .status(Message.MessageStatus.SENT)
                            .sentAt(LocalDateTime.now())
                            .replyToMessageId(command.replyToMessageId())
                            .mediaUrls(command.mediaUrls())
                            .deleted(false)
                            .build();

                    // Guardar el mensaje
                    return messageRepository.save(message)
                            .flatMap(savedMessage ->
                                    // Actualizar el último mensaje del chat
                                    updateChatLastMessage(chat, savedMessage)
                                            .thenReturn(savedMessage)
                            )
                            .flatMap(savedMessage -> {
                                // Notificar a los otros miembros via WebSocket
                                Set<String> recipients = new java.util.HashSet<>(chat.getMemberIds());
                                recipients.remove(command.senderId()); // no notificarse a sí mismo

                                if (recipients.isEmpty()) {
                                    return Mono.just(savedMessage);
                                }

                                Notification notification = Notification.builder()
                                        .type(Notification.NotificationType.NEW_MESSAGE)
                                        .senderId(command.senderId())
                                        .chatId(command.chatId())
                                        .payload(buildMessagePayload(savedMessage))
                                        .createdAt(LocalDateTime.now())
                                        .build();

                                return notificationPublisher
                                        .publishToUsers(recipients, notification)
                                        .thenReturn(savedMessage);
                            });
                });
    }

    @Override
    public Flux<Message> getChatHistory(String chatId, String userId, String beforeMessageId, int limit) {
        // Verificar que el usuario es miembro del chat
        return chatRepository.findById(chatId)
                .switchIfEmpty(Mono.error(new ChatNotFoundException(chatId)))
                .flatMapMany(chat -> {
                    if (!chat.hasMember(userId)) {
                        return Flux.error(new UnauthorizedException("ver este chat"));
                    }
                    // Si beforeMessageId es null, trae los últimos mensajes
                    if (beforeMessageId == null || beforeMessageId.isBlank()) {
                        return messageRepository.findByChatId(chatId, limit <= 0 ? 50 : limit);
                    }
                    return messageRepository.findByChatIdBefore(chatId, beforeMessageId, limit <= 0 ? 50 : limit);
                });
    }

    @Override
    public Mono<Long> markMessagesAsRead(String chatId, String userId) {
        return chatRepository.findById(chatId)
                .flatMap(chat -> {
                    Set<String> recipients = new java.util.HashSet<>(chat.getMemberIds());
                            .type(Notification.NotificationType.MESSAGE_READ)
                            .senderId(userId)
                            .chatId(chatId)
                            .payload("{\"chatId\":\"" + chatId + "\",\"readBy\":\"" + userId + "\"}")
                            .createdAt(LocalDateTime.now())
                            .build();

                    return notificationPublisher
                            .publishToUsers(recipients, notification)
                            .thenReturn(count);
                });
    }

    @Override
    public Mono<Long> countUnreadMessages(String chatId, String userId) {(String chatId, String userId) {
        return messageRepository.countUnreadByChatIdAndNotSender(chatId, userId);
    }

    @Override
    public Mono<Void> deleteMessage(String messageId, String requestingUserId) {
        return messageRepository.findById(messageId)
                .switchIfEmpty(Mono.error(new MessageNotFoundException(messageId)))
                .flatMap(message -> {
                    // Usar la regla del dominio
                    if (!message.canBeDeletedBy(requestingUserId)) {
                        return Mono.error(new UnauthorizedException("eliminar este mensaje"));
                    }
                    // Marcar como eliminado (soft delete)
                    Message deleted = message.toBuilder()
                            .deleted(true)
                            .content("[Mensaje eliminado]")
                            .build();
                    return messageRepository.update(deleted);
                })
                .then();
    }

    @Override
    public Mono<Void> notifyTyping(String chatId, String userId, boolean isTyping) {
        return chatRepository.findById(chatId)
                .flatMap(chat -> {
                    Set<String> recipients = new java.util.HashSet<>(chat.getMemberIds());
                    recipients.remove(userId);

                    Notification notification = Notification.builder()
                            .type(isTyping
                                    ? Notification.NotificationType.TYPING
                                    : Notification.NotificationType.STOP_TYPING)
                            .senderId(userId)
                            .chatId(chatId)
                            .payload("{\"chatId\":\"" + chatId + "\",\"userId\":\"" + userId + "\"}")
                            .createdAt(LocalDateTime.now())
                            .build();

                    return notificationPublisher.publishToUsers(recipients, notification);
                });
    }

    // ══════════════════════════════════════════
    // MÉTODOS PRIVADOS AUXILIARES
    // ══════════════════════════════════════════

    private Mono<Chat> updateChatLastMessage(Chat chat, Message message) {
        // Trunca el preview a 50 caracteres
        String preview = message.getContent() != null && message.getContent().length() > 50
                ? message.getContent().substring(0, 47) + "..."
                : message.getContent();

        if (message.getType() != Message.MessageType.TEXT) {
            preview = getMediaPreview(message.getType());
        }

        Chat updatedChat = chat.updateLastMessage(message.getId(), preview, message.getSentAt());
        return chatRepository.update(updatedChat);
    }

    private String getMediaPreview(Message.MessageType type) {
        return switch (type) {
            case IMAGE -> "📷 Imagen";
            case AUDIO -> "🎵 Audio";
            case VIDEO -> "🎥 Video";
            case FILE  -> "📎 Archivo";
            default    -> "Mensaje";
        };
    }

    private String buildMessagePayload(Message message) {
        return String.format(
                "{\"id\":\"%s\",\"chatId\":\"%s\",\"senderId\":\"%s\",\"content\":\"%s\",\"type\":\"%s\",\"sentAt\":\"%s\"}",
                message.getId(),
                message.getChatId(),
                message.getSenderId(),
                message.getContent() != null ? message.getContent().replace("\"", "\\\"") : "",
                message.getType(),
                message.getSentAt()
        );
    }
}