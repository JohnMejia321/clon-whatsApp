package com.example.demo.domain.port.out;


import com.example.demo.domain.model.Chat;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           PUERTO DE SALIDA: ChatRepositoryPort              │
 * ├─────────────────────────────────────────────────────────────┤
 * │  El dominio define qué necesita de la persistencia de Chat. │
 * │                                                             │
 * │  findPrivateChatBetween → busca si ya existe un chat        │
 * │  privado entre dos usuarios (para no duplicarlo).           │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface ChatRepositoryPort {

    Mono<Chat> findById(String id);
    Flux<Chat> findByMemberId(String userId);
    Mono<Chat> findPrivateChatBetween(String userId1, String userId2);
    Mono<Boolean> existsById(String id);
    Mono<Chat> save(Chat chat);
    Mono<Chat> update(Chat chat);
    Mono<Void> delete(String id);
}