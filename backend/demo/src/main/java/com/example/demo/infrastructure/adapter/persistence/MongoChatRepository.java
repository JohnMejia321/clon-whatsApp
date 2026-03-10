package com.example.demo.infrastructure.adapter.persistence;

import com.example.demo.domain.model.Chat;
import com.example.demo.domain.port.out.ChatRepositoryPort;
import com.example.demo.infrastructure.adapter.persistence.document.ChatDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;

/**
 * Implementación de ChatRepositoryPort usando MongoDB reactivo.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class MongoChatRepository implements ChatRepositoryPort {

    private final ReactiveMongoTemplate mongoTemplate;

    @Override
    public Mono<Chat> findById(String id) {
        return mongoTemplate.findById(id, ChatDocument.class)
                .map(ChatDocument::toDomain);
    }

    @Override
    public Flux<Chat> findByMemberId(String userId) {
        Query query = new Query(Criteria.where("memberIds").is(userId));
        return mongoTemplate.find(query, ChatDocument.class)
                .map(ChatDocument::toDomain);
    }

    @Override
    public Mono<Chat> findPrivateChatBetween(String userId1, String userId2) {
        // Busca un chat privado que tenga exactamente esos dos miembros
        // Usamos $and para combinar las condiciones del array en una sola Criteria
        Query query = new Query();
        query.addCriteria(Criteria.where("type").is("PRIVATE"));
        query.addCriteria(new Criteria().andOperator(
            Criteria.where("memberIds").all(userId1, userId2),
            Criteria.where("memberIds").is(Arrays.asList(userId1, userId2))
        ));
        return mongoTemplate.findOne(query, ChatDocument.class)
                .map(ChatDocument::toDomain);
    }

    @Override
    public Mono<Boolean> existsById(String id) {
        Query query = new Query(Criteria.where("id").is(id));
        return mongoTemplate.exists(query, ChatDocument.class);
    }

    @Override
    public Mono<Chat> save(Chat chat) {
        ChatDocument document = ChatDocument.fromDomain(chat);
        return mongoTemplate.save(document)
                .map(ChatDocument::toDomain);
    }

    @Override
    public Mono<Chat> update(Chat chat) {
        ChatDocument document = ChatDocument.fromDomain(chat);
        return mongoTemplate.save(document)
                .map(ChatDocument::toDomain);
    }

    @Override
    public Mono<Void> delete(String id) {
        Query query = new Query(Criteria.where("id").is(id));
        return mongoTemplate.remove(query, ChatDocument.class)
                .then();
    }
}
