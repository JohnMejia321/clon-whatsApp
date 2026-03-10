package com.example.demo.domain.port.out;


import com.example.demo.domain.model.Notification;
import reactor.core.publisher.Mono;
import java.util.Set;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │         PUERTO DE SALIDA: NotificationPublisherPort         │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  El dominio necesita poder PUBLICAR notificaciones en        │
 * │  tiempo real. No le importa cómo se hace (WebSocket,        │
 * │  SSE, etc.). Solo define el contrato.                       │
 * │                                                             │
 * │  La infraestructura implementa esto con WebSocket.          │
 * │                                                             │
 * │  publishToUser  → envía a UN usuario específico             │
 * │  publishToUsers → envía a VARIOS usuarios (broadcast)       │
 * │                   (usado para mensajes de grupo)            │
 * └─────────────────────────────────────────────────────────────┘
 */
public interface NotificationPublisherPort {

    /**
     * Envía una notificación a un usuario específico via WebSocket.
     */
    Mono<Void> publishToUser(String userId, Notification notification);

    /**
     * Envía la misma notificación a múltiples usuarios.
     * Útil para mensajes en grupos.
     */
    Mono<Void> publishToUsers(Set<String> userIds, Notification notification);

    /**
     * Verifica si un usuario tiene conexión WebSocket activa.
     */
    boolean isUserConnected(String userId);
}