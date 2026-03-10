package com.example.demo.infrastructure.adapter.persistence.document;

import com.example.demo.domain.model.Chat;
import lombok.Builder;
import lombok.Value;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Documento de MongoDB para Chat.
 */
@Value
@Builder(toBuilder = true)
@Document(collection = "chats")
public class ChatDocument {

    @Id
    String id;
    String type; // PRIVATE, GROUP
    String name;
    String description;
    String avatarUrl;
    Set<String> memberIds;
    Set<String> adminIds;
    String createdBy;
    LocalDateTime createdAt;
    String lastMessageId;
    String lastMessagePreview;
    LocalDateTime lastMessageAt;
    boolean active;

    /**
     * Convierte el documento de MongoDB al modelo de dominio.
     */
    public Chat toDomain() {
        return Chat.builder()
                .id(id)
                .type(type != null ? Chat.ChatType.valueOf(type) : Chat.ChatType.PRIVATE)
                .name(name)
                .description(description)
                .avatarUrl(avatarUrl)
                .memberIds(memberIds)
                .adminIds(adminIds)
                .createdBy(createdBy)
                .createdAt(createdAt)
                .lastMessageId(lastMessageId)
                .lastMessagePreview(lastMessagePreview)
                .lastMessageAt(lastMessageAt)
                .active(active)
                .build();
    }

    /**
     * Crea un documento desde el modelo de dominio.
     */
    public static ChatDocument fromDomain(Chat chat) {
        return ChatDocument.builder()
                .id(chat.getId())
                .type(chat.getType() != null ? chat.getType().name() : "PRIVATE")
                .name(chat.getName())
                .description(chat.getDescription())
                .avatarUrl(chat.getAvatarUrl())
                .memberIds(chat.getMemberIds())
                .adminIds(chat.getAdminIds())
                .createdBy(chat.getCreatedBy())
                .createdAt(chat.getCreatedAt())
                .lastMessageId(chat.getLastMessageId())
                .lastMessagePreview(chat.getLastMessagePreview())
                .lastMessageAt(chat.getLastMessageAt())
                .active(chat.isActive())
                .build();
    }
}
