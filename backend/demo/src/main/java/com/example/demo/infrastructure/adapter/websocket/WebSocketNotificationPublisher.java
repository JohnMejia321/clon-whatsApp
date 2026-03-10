package com.example.demo.infrastructure.adapter.websocket;

import com.example.demo.domain.model.Notification;
import com.example.demo.domain.port.out.NotificationPublisherPort;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketSession;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// ══════════════════════════════════════════════════════════════
// WEBSOCKET NOTIFICATION PUBLISHER
// Implementa NotificationPublisherPort — envía mensajes via WebSocket
// ══════════════════════════════════════════════════════════════
@Slf4j
@Component
public class WebSocketNotificationPublisher implements NotificationPublisherPort {

    private final ObjectMapper objectMapper;

    // userId → su canal de mensajes WebSocket
    private final Map<String, Sinks.Many<String>> sessions = new ConcurrentHashMap<>();

    WebSocketNotificationPublisher(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void registerSession(String userId, Sinks.Many<String> sink) {
        sessions.put(userId, sink);
        log.info("WebSocket conectado - userId: {}", userId);
    }

    public void removeSession(String userId) {
        sessions.remove(userId);
        log.info("WebSocket desconectado - userId: {}", userId);
    }

    @Override
    public Mono<Void> publishToUser(String userId, Notification notification) {
        Sinks.Many<String> sink = sessions.get(userId);
        if (sink == null) {
            log.debug("Usuario {} no conectado, notificación descartada", userId);
            return Mono.empty();
        }
        try {
            String json = objectMapper.writeValueAsString(buildPayload(notification));
            sink.tryEmitNext(json);
        } catch (JsonProcessingException e) {
            log.error("Error serializando notificación: {}", e.getMessage());
            return Mono.error(e);
        }
        return Mono.empty();
    }

    @Override
    public Mono<Void> publishToUsers(Set<String> userIds, Notification notification) {
        userIds.forEach(userId -> publishToUser(userId, notification).subscribe());
        return Mono.empty();
    }

    @Override
    public boolean isUserConnected(String userId) {
        return sessions.containsKey(userId);
    }

    private Map<String, Object> buildPayload(Notification notification) {
        return Map.of(
                "type",      notification.getType().name(),
                "senderId",  notification.getSenderId()  != null ? notification.getSenderId()  : "",
                "chatId",    notification.getChatId()    != null ? notification.getChatId()    : "",
                "payload",   notification.getPayload()   != null ? notification.getPayload()   : "",
                "timestamp", notification.getCreatedAt().toString()
        );
    }
}

// ══════════════════════════════════════════════════════════════
// CHAT WEBSOCKET HANDLER
// Maneja las conexiones WebSocket entrantes de Angular
// URL: ws://localhost:8080/ws/chat?userId=XXX
// ══════════════════════════════════════════════════════════════
@Slf4j
@Component
class ChatWebSocketHandler implements WebSocketHandler {

    private final WebSocketNotificationPublisher publisher;

    ChatWebSocketHandler(WebSocketNotificationPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public Mono<Void> handle(WebSocketSession session) {
        String userId = extractUserId(session);
        if (userId == null) {
            log.warn("Conexión WebSocket sin userId, rechazada");
            return session.close();
        }

        // Crear canal reactivo para este usuario
        Sinks.Many<String> sink = Sinks.many().multicast().onBackpressureBuffer();
        publisher.registerSession(userId, sink);

        // Pipeline de salida: canal → WebSocket
        Mono<Void> output = session.send(
                sink.asFlux().map(session::textMessage)
        );

        // Pipeline de entrada: recibir mensajes del cliente
        Mono<Void> input = session.receive()
                .doOnNext(msg -> log.debug("Recibido de {}: {}", userId, msg.getPayloadAsText()))
                .doOnError(e -> log.error("Error WebSocket {}: {}", userId, e.getMessage()))
                .then();

        // Ejecutar ambos y limpiar al desconectar
        return Mono.zip(input, output)
                .doFinally(signal -> publisher.removeSession(userId))
                .then();
    }

    private String extractUserId(WebSocketSession session) {
        String query = session.getHandshakeInfo().getUri().getQuery();
        if (query == null) return null;
        for (String param : query.split("&")) {
            String[] kv = param.split("=");
            if (kv.length == 2 && "userId".equals(kv[0])) return kv[1];
        }
        return null;
    }
}