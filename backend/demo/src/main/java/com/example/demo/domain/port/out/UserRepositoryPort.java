package com.example.demo.domain.port.out;


import com.example.demo.domain.model.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │           PUERTO DE SALIDA: UserRepositoryPort              │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  ¿Qué es un Puerto de Salida (Driven Port)?                 │
 * │                                                             │
 * │  Es una INTERFAZ que el DOMINIO define para comunicarse     │
 * │  con el mundo exterior (base de datos, APIs externas, etc.) │
 * │                                                             │
 * │  El dominio dice: "necesito poder guardar y buscar users"   │
 * │  La infraestructura (MongoDB) implementa esa interfaz.      │
 * │                                                             │
 * │  Flujo:                                                     │
 * │  Use Case → [este puerto] → MongoAdapter → MongoDB          │
 * │                                                             │
 * │  Ventaja clave: si mañana cambiamos MongoDB por             │
 * │  PostgreSQL, solo cambiamos el Adapter, el dominio          │
 * │  no se toca.                                                │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface UserRepositoryPort {

    Mono<User> findById(String id);
    Mono<User> findByEmail(String email);
    Mono<User> findByUsername(String username);
    Mono<Boolean> existsByEmail(String email);
    Mono<Boolean> existsByUsername(String username);
    Flux<User> searchByUsernameOrDisplayName(String query);
    Flux<User> findByStatus(User.UserStatus status);
    Mono<User> save(User user);
    Mono<User> update(User user);
    Mono<Void> delete(String id);
}