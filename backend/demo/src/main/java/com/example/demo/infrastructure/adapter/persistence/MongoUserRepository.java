package com.example.demo.infrastructure.adapter.persistence;

import com.example.demo.domain.model.User;
import com.example.demo.domain.port.out.UserRepositoryPort;
import com.example.demo.infrastructure.adapter.persistence.document.UserDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementación de UserRepositoryPort usando MongoDB reactivo.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class MongoUserRepository implements UserRepositoryPort {

    private final ReactiveMongoTemplate mongoTemplate;

    @Override
    public Mono<User> findById(String id) {
        return mongoTemplate.findById(id, UserDocument.class)
                .map(UserDocument::toDomain);
    }

    @Override
    public Mono<User> findByEmail(String email) {
        Query query = new Query(Criteria.where("email").is(email));
        return mongoTemplate.findOne(query, UserDocument.class)
                .map(UserDocument::toDomain);
    }

    @Override
    public Mono<User> findByUsername(String username) {
        Query query = new Query(Criteria.where("username").is(username));
        return mongoTemplate.findOne(query, UserDocument.class)
                .map(UserDocument::toDomain);
    }

    @Override
    public Mono<Boolean> existsByEmail(String email) {
        Query query = new Query(Criteria.where("email").is(email));
        return mongoTemplate.exists(query, UserDocument.class);
    }

    @Override
    public Mono<Boolean> existsByUsername(String username) {
        Query query = new Query(Criteria.where("username").is(username));
        return mongoTemplate.exists(query, UserDocument.class);
    }

    @Override
    public Flux<User> searchByUsernameOrDisplayName(String query) {
        Query searchQuery = new Query(
                new Criteria().orOperator(
                        Criteria.where("username").regex(query, "i"),
                        Criteria.where("displayName").regex(query, "i")
                )
        );
        return mongoTemplate.find(searchQuery, UserDocument.class)
                .map(UserDocument::toDomain);
    }

    @Override
    public Flux<User> findByStatus(User.UserStatus status) {
        Query query = new Query(Criteria.where("status").is(status.name()));
        return mongoTemplate.find(query, UserDocument.class)
                .map(UserDocument::toDomain);
    }

    @Override
    public Mono<User> save(User user) {
        UserDocument document = UserDocument.fromDomain(user);
        return mongoTemplate.save(document)
                .map(UserDocument::toDomain);
    }

    @Override
    public Mono<User> update(User user) {
        UserDocument document = UserDocument.fromDomain(user);
        return mongoTemplate.save(document)
                .map(UserDocument::toDomain);
    }

    @Override
    public Mono<Void> delete(String id) {
        Query query = new Query(Criteria.where("id").is(id));
        return mongoTemplate.remove(query, UserDocument.class)
                .then();
    }
}
