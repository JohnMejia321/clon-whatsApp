package com.example.demo.domain.port.in;


import com.example.demo.domain.model.Message;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.List;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │            PUERTO DE ENTRADA: MessageUseCase                 │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Maneja toda la lógica de mensajes:                         │
 * │  - Enviar mensajes (texto, imagen, audio, etc.)             │
 * │  - Obtener historial de mensajes de un chat                 │
 * │  - Marcar mensajes como leídos                              │
 * │  - Eliminar mensajes                                        │
 * │  - Notificar "está escribiendo..."                          │
 * │                                                             │
 * │  Paginación:                                                │
 * │  Para chats con miles de mensajes, no podemos cargar todo.  │
 * │  Usamos "cursor-based pagination": damos el ID del          │
 * │  último mensaje visto y traemos los N anteriores.           │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface MessageUseCase {

    /**
     * Envía un mensaje. Devuelve el mensaje guardado con su ID.
     */
    Mono<Message> sendMessage(SendMessageCommand command);

    /**
     * Obtiene el historial de mensajes de un chat (paginado).
     * beforeMessageId → trae mensajes anteriores a este ID.
     * limit → cuántos mensajes traer (por defecto 50).
     */
    Flux<Message> getChatHistory(String chatId, String userId, String beforeMessageId, int limit);

    /**
     * Marca todos los mensajes de un chat como leídos para el usuario.
     * Retorna la cantidad de mensajes actualizados.
     */
    Mono<Long> markMessagesAsRead(String chatId, String userId);

    /**
     * Cuenta mensajes no leídos en un chat para un usuario.
     */
    Mono<Long> countUnreadMessages(String chatId, String userId);

    /**
     * Elimina un mensaje. Si senderId coincide, lo elimina para todos.
     */
    Mono<Void> deleteMessage(String messageId, String requestingUserId);

    /**
     * Notifica que el usuario está escribiendo en un chat.
     * Esta acción se propaga por WebSocket a los otros miembros.
     */
    Mono<Void> notifyTyping(String chatId, String userId, boolean isTyping);

    record SendMessageCommand(
            String chatId,
            String senderId,
            String content,
            Message.MessageType type,
            String replyToMessageId,
            List<String> mediaUrls
    ) {}
}