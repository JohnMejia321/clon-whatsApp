package com.example.demo.domain.model;


import lombok.Builder;
import lombok.Value;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │                  MODELO DE DOMINIO: Message                 │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Representa un mensaje enviado en un chat.                  │
 * │                                                             │
 * │  Tipos de mensaje (MessageType):                            │
 * │  - TEXT    → texto plano "Hola como estás?"                 │
 * │  - IMAGE   → imagen adjunta                                 │
 * │  - AUDIO   → nota de voz                                    │
 * │  - VIDEO   → video                                          │
 * │  - FILE    → cualquier archivo                              │
 * │  - SYSTEM  → mensajes del sistema "Juan se unió al grupo"  │
 * │                                                             │
 * │  Estados del mensaje (MessageStatus):                       │
 * │  SENT → llegó al servidor                                   │
 * │  DELIVERED → llegó al teléfono del destinatario (✓✓ gris)  │
 * │  READ → fue leído (✓✓ azul en WhatsApp)                    │
 * └─────────────────────────────────────────────────────────────┘
 */
@Value
@Builder(toBuilder = true)
public class Message {

    String id;
    String chatId;          // a qué chat pertenece
    String senderId;        // quién lo envió
    String content;         // texto del mensaje
    MessageType type;       // TEXT, IMAGE, AUDIO, etc.
    MessageStatus status;   // SENT, DELIVERED, READ
    LocalDateTime sentAt;
    LocalDateTime deliveredAt;
    LocalDateTime readAt;
    String replyToMessageId;        // si es respuesta a otro mensaje
    List<String> mediaUrls;         // URLs de archivos adjuntos
    boolean deleted;                // si fue eliminado
    String deletedForUserId;        // eliminado solo para un usuario

    // ══════════════════════════════════════════
    // REGLAS DE NEGOCIO
    // ══════════════════════════════════════════

    /**
     * ¿Puede este usuario eliminar el mensaje?
     * Solo el remitente puede eliminarlo para todos.
     * Cualquiera puede eliminarlo solo para sí mismo.
     */
    public boolean canBeDeletedBy(String userId) {
        return senderId.equals(userId);
    }

    /**
     * ¿El mensaje fue leído?
     */
    public boolean isRead() {
        return status == MessageStatus.READ;
    }

    /**
     * Marca el mensaje como entregado.
     * Devuelve una NUEVA instancia (inmutabilidad).
     */
    public Message markAsDelivered() {
        if (this.status == MessageStatus.SENT) {
            return this.toBuilder()
                    .status(MessageStatus.DELIVERED)
                    .deliveredAt(LocalDateTime.now())
                    .build();
        }
        return this;
    }

    /**
     * Marca el mensaje como leído.
     */
    public Message markAsRead() {
        if (this.status != MessageStatus.READ) {
            return this.toBuilder()
                    .status(MessageStatus.READ)
                    .readAt(LocalDateTime.now())
                    .build();
        }
        return this;
    }

    // ══════════════════════════════════════════
    // ENUMS
    // ══════════════════════════════════════════

    public enum MessageType {
        TEXT, IMAGE, AUDIO, VIDEO, FILE, SYSTEM
    }

    public enum MessageStatus {
        SENT,       // ✓ (un check)
        DELIVERED,  // ✓✓ gris (dos checks grises)
        READ        // ✓✓ azul (dos checks azules)
    }
}