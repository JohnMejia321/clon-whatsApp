package com.example.demo.domain.port.out;



import com.example.demo.domain.model.Message;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │         PUERTO DE SALIDA: MessageRepositoryPort             │
 * ├─────────────────────────────────────────────────────────────┤
 * │  El dominio define qué necesita de la persistencia          │
 * │  de mensajes.                                               │
 * │                                                             │
 * │  findByChatIdBefore → cursor pagination: trae mensajes      │
 * │  anteriores a un ID dado (para el scroll hacia arriba).     │
 * │                                                             │
 * │  markAllAsReadInChat → operación bulk: marca TODOS los      │
 * │  mensajes de un chat como leídos para un usuario.           │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface MessageRepositoryPort {

    Mono<Message> findById(String id);
    Flux<Message> findByChatId(String chatId, int limit);
    Flux<Message> findByChatIdBefore(String chatId, String beforeMessageId, int limit);
    Mono<Long> countUnreadByChatIdAndNotSender(String chatId, String userId);
    Mono<Long> markAllAsReadInChat(String chatId, String readerUserId);
    Mono<Message> save(Message message);
    Mono<Message> update(Message message);
    Mono<Void> delete(String id);
}