package com.example.demo.domain.model;


import lombok.Builder;
import lombok.Value;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │                    MODELO DE DOMINIO: Chat                  │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Un Chat puede ser de dos tipos:                            │
 * │                                                             │
 * │  PRIVATE → entre dos personas                              │
 * │    - memberIds tiene exactamente 2 IDs                      │
 * │    - no tiene nombre ni foto (se muestra el otro usuario)  │
 * │                                                             │
 * │  GROUP → entre múltiples personas                          │
 * │    - memberIds puede tener muchos IDs                       │
 * │    - tiene nombre, foto, descripción                        │
 * │    - tiene adminIds → quiénes pueden gestionar el grupo    │
 * │                                                             │
 * │  lastMessage → guardamos el último mensaje aquí para       │
 * │  mostrarlo en la lista de chats sin hacer otra query.       │
 * └─────────────────────────────────────────────────────────────┘
 */
@Value
@Builder(toBuilder = true)
public class Chat {

    String id;
    ChatType type;              // PRIVATE o GROUP
    String name;                // solo para grupos
    String description;         // solo para grupos
    String avatarUrl;           // foto del grupo
    Set<String> memberIds;      // IDs de todos los miembros
    Set<String> adminIds;       // IDs de los admins (solo grupos)
    String createdBy;           // ID del usuario que creó el chat
    LocalDateTime createdAt;
    String lastMessageId;       // ID del último mensaje
    String lastMessagePreview;  // texto del último mensaje (ej: "Hola!")
    LocalDateTime lastMessageAt; // cuándo fue el último mensaje
    boolean active;

    // ══════════════════════════════════════════
    // REGLAS DE NEGOCIO
    // ══════════════════════════════════════════

    /**
     * ¿Este usuario es miembro del chat?
     */
    public boolean hasMember(String userId) {
        return memberIds != null && memberIds.contains(userId);
    }

    /**
     * ¿Este usuario es admin del grupo?
     */
    public boolean isAdmin(String userId) {
        return adminIds != null && adminIds.contains(userId);
    }

    /**
     * ¿Este usuario puede añadir nuevos miembros?
     * Solo admins pueden añadir en grupos.
     */
    public boolean canAddMembers(String userId) {
        if (type == ChatType.PRIVATE) return false;
        return isAdmin(userId);
    }

    /**
     * ¿Este usuario puede enviar mensajes en este chat?
     */
    public boolean canSendMessages(String userId) {
        return hasMember(userId) && active;
    }

    /**
     * Actualiza el preview del último mensaje.
     * Se llama cada vez que llega un mensaje nuevo.
     */
    public Chat updateLastMessage(String messageId, String preview, LocalDateTime sentAt) {
        return this.toBuilder()
                .lastMessageId(messageId)
                .lastMessagePreview(preview)
                .lastMessageAt(sentAt)
                .build();
    }

    // ══════════════════════════════════════════
    // ENUMS
    // ══════════════════════════════════════════

    public enum ChatType {
        PRIVATE,  // chat entre dos personas
        GROUP     // grupo con múltiples personas
    }
}