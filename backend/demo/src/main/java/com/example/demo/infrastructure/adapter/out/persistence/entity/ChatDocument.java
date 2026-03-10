package com.example.demo.infrastructure.adapter.out.persistence.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │              ENTIDAD MONGODB: ChatDocument                  │
 * ├─────────────────────────────────────────────────────────────┤
 * │  Representa un chat (privado o grupal) en MongoDB.          │
 * │                                                             │
 * │  memberIds usa @Indexed para búsquedas rápidas:             │
 * │  "dame todos los chats donde yo soy miembro"                │
 * │  es una query muy común, el índice la acelera.              │
 * └─────────────────────────────────────────────────────────────┘
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chats")
public class ChatDocument {

    @Id
    private String id;

    private String type;            // "PRIVATE" o "GROUP"
    private String name;
    private String description;
    private String avatarUrl;

    @Indexed
    private Set<String> memberIds;

    private Set<String> adminIds;
    private String createdBy;
    private LocalDateTime createdAt;
    private String lastMessageId;
    private String lastMessagePreview;
    private LocalDateTime lastMessageAt;
    private boolean active;
}