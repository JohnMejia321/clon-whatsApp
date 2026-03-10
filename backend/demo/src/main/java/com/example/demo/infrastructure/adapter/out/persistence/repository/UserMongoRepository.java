package com.example.demo.infrastructure.adapter.out.persistence.repository;


import com.example.demo.infrastructure.adapter.out.persistence.entity.ChatDocument;
import com.example.demo.infrastructure.adapter.out.persistence.entity.MessageDocument;
import com.example.demo.infrastructure.adapter.out.persistence.entity.UserDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │       REPOSITORIOS SPRING DATA MONGODB REACTIVOS            │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  ReactiveMongoRepository<Documento, TipoId>                 │
 * │  Spring genera automáticamente la implementación.           │
 * │                                                             │
 * │  Solo con declarar el método, Spring lo implementa:         │
 * │  findByEmail → SELECT * FROM users WHERE email = ?          │
 * │  findByMemberIdsContaining → busca en array de MongoDB      │
 * │                                                             │
 * │  Para queries más complejas usamos @Query con JSON          │
 * │  (el lenguaje de queries de MongoDB).                       │
 * └─────────────────────────────────────────────────────────────┘
 */

// ══════════════════════════════════════════
// REPOSITORIO DE USUARIOS
// ══════════════════════════════════════════
@Repository
interface UserMongoRepository extends ReactiveMongoRepository<UserDocument, String> {
    Mono<UserDocument> findByEmail(String email);
    Mono<UserDocument> findByUsername(String username);
    Mono<Boolean> existsByEmail(String email);
    Mono<Boolean> existsByUsername(String username);
    Mono<Boolean> existsByUsernameAndIdNot(String username, String id);

    // Busca por username O displayName que contenga el texto (case-insensitive)
    @Query("{ $or: [ { 'username': { $regex: ?0, $options: 'i' } }, { 'displayName': { $regex: ?0, $options: 'i' } } ] }")
    Flux<UserDocument> searchByUsernameOrDisplayName(String query);

    Flux<UserDocument> findByStatus(String status);
}

// ══════════════════════════════════════════
// REPOSITORIO DE CHATS
// ══════════════════════════════════════════
@Repository
interface ChatMongoRepository extends ReactiveMongoRepository<ChatDocument, String> {
    // Busca chats donde el userId está en el array memberIds
    Flux<ChatDocument> findByMemberIdsContaining(String userId);

    // Busca el chat privado entre dos usuarios específicos
    @Query("{ 'type': 'PRIVATE', 'memberIds': { $all: [?0, ?1] } }")
    Mono<ChatDocument> findPrivateChatBetween(String userId1, String userId2);
}

// ══════════════════════════════════════════
// REPOSITORIO DE MENSAJES
// ══════════════════════════════════════════
@Repository
interface MessageMongoRepository extends ReactiveMongoRepository<MessageDocument, String> {
    // Últimos N mensajes de un chat, ordenados por fecha
    Flux<MessageDocument> findByChatIdOrderBySentAtDesc(String chatId);

    // Mensajes anteriores a una fecha (para paginación)
    @Query("{ 'chatId': ?0, 'sentAt': { $lt: ?1 } }")
    Flux<MessageDocument> findByChatIdAndSentAtBefore(String chatId, java.time.LocalDateTime sentAt);

    // Cuenta mensajes no leídos (no enviados por el usuario actual)
    @Query(value = "{ 'chatId': ?0, 'senderId': { $ne: ?1 }, 'status': { $ne: 'READ' } }",
            count = true)
    Mono<Long> countUnreadByChatIdAndNotSender(String chatId, String userId);

    // Busca mensaje por ID para obtener su fecha (para cursor pagination)
    Mono<MessageDocument> findFirstByIdAndChatId(String id, String chatId);
}
