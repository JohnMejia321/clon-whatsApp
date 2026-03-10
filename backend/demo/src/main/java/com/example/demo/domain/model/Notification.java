package com.example.demo.domain.model;


import lombok.Builder;
import lombok.Value;
import java.time.LocalDateTime;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │               MODELO DE DOMINIO: Notification               │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Representa un evento en tiempo real que se envía via       │
 * │  WebSocket al cliente Angular.                              │
 * │                                                             │
 * │  Tipos de notificación:                                     │
 * │  NEW_MESSAGE     → llegó un mensaje nuevo                   │
 * │  MESSAGE_READ    → alguien leyó tu mensaje                  │
 * │  USER_ONLINE     → un contacto se conectó                   │
 * │  USER_OFFLINE    → un contacto se desconectó                │
 * │  TYPING          → alguien está escribiendo...              │
 * │  STOP_TYPING     → dejó de escribir                         │
 * │  ADDED_TO_GROUP  → te añadieron a un grupo                  │
 * └─────────────────────────────────────────────────────────────┘
 */
@Value
@Builder
public class Notification {

    String id;
    String recipientId;         // a quién va dirigida
    NotificationType type;      // qué tipo de evento es
    String payload;             // datos en JSON (flexible)
    String chatId;              // relacionado a qué chat (si aplica)
    String senderId;            // quién generó el evento
    LocalDateTime createdAt;
    boolean read;

    public enum NotificationType {
        NEW_MESSAGE,
        MESSAGE_READ,
        MESSAGE_DELIVERED,
        USER_ONLINE,
        USER_OFFLINE,
        TYPING,
        STOP_TYPING,
        ADDED_TO_GROUP,
        REMOVED_FROM_GROUP,
        GROUP_UPDATED
    }
}