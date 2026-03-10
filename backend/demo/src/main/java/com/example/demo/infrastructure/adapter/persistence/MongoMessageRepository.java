package com.example.demo.infrastructure.adapter.persistence;

import com.example.demo.domain.model.Message;
import com.example.demo.domain.port.out.MessageRepositoryPort;
import com.example.demo.infrastructure.adapter.persistence.document.MessageDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

/**
 * Implementación de MessageRepositoryPort usando MongoDB reactivo.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class MongoMessageRepository implements MessageRepositoryPort {

    private final ReactiveMongoTemplate mongoTemplate;

    @Override
    public Mono<Message> findById(String id) {
        return mongoTemplate.findById(id, MessageDocument.class)
                .map(MessageDocument::toDomain);
    }

    @Override
    public Flux<Message> findByChatId(String chatId, int limit) {
        Query query = new Query(
                Criteria.where("chatId").is(chatId)
                        .and("deleted").is(false)
        )
                .limit(limit)
                .addCriteria(Criteria.where("sentAt").exists(true));
        
        return mongoTemplate.find(query, MessageDocument.class)
                .map(MessageDocument::toDomain);
    }

    @Override
    public Flux<Message> findByChatIdBefore(String chatId, String beforeMessageId, int limit) {
        // Primero obtener el mensaje de referencia para saber la fecha
        return findById(beforeMessageId)
                .flatMapMany(beforeMessage -> {
                    Query query = new Query(
                            Criteria.where("chatId").is(chatId)
                                    .and("sentAt").lt(beforeMessage.getSentAt())
                                    .and("deleted").is(false)
                    )
                            .limit(limit);
                    
                    return mongoTemplate.find(query, MessageDocument.class)
                            .map(MessageDocument::toDomain);
                });
    }

    @Override
    public Mono<Long> countUnreadByChatIdAndNotSender(String chatId, String userId) {
        Query query = new Query(
                Criteria.where("chatId").is(chatId)
                        .and("senderId").ne(userId)
                        .and("status").ne(Message.MessageStatus.READ.name())
                        .and("deleted").is(false)
        );
        return mongoTemplate.count(query, MessageDocument.class);
    }

    @Override
    public Mono<Long> markAllAsReadInChat(String chatId, String readerUserId) {
        Query query = new Query(
                Criteria.where("chatId").is(chatId)
                        .and("senderId").ne(readerUserId)
                        .and("status").ne(Message.MessageStatus.READ.name())
        );
        
        Update update = new Update()
                .set("status", Message.MessageStatus.READ.name())
                .set("readAt", LocalDateTime.now());
        
        return mongoTemplate.updateMulti(query, update, MessageDocument.class)
                .map(result -> result.getModifiedCount());
    }

    @Override
    public Mono<Message> save(Message message) {
        MessageDocument document = MessageDocument.fromDomain(message);
        return mongoTemplate.save(document)
                .map(MessageDocument::toDomain);
    }

    @Override
    public Mono<Message> update(Message message) {
        MessageDocument document = MessageDocument.fromDomain(message);
        return mongoTemplate.save(document)
                .map(MessageDocument::toDomain);
    }

    @Override
    public Mono<Void> delete(String id) {
        Query query = new Query(Criteria.where("id").is(id));
        return mongoTemplate.remove(query, MessageDocument.class)
                .then();
    }
}
