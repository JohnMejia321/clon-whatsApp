package com.example.demo.infrastructure.adapter.out.persistence.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │              ENTIDAD MONGODB: MessageDocument               │
 * ├─────────────────────────────────────────────────────────────┤
 * │  Representa un mensaje en MongoDB.                          │
 * │                                                             │
 * │  chatId es @Indexed porque la query más común es:           │
 * │  "dame todos los mensajes del chat X"                       │
 * │                                                             │
 * │  sentAt también está indexado para ordenar por fecha        │
 * │  y para la paginación por cursor.                           │
 * └─────────────────────────────────────────────────────────────┘
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "messages")
public class MessageDocument {

    @Id
    private String id;

    @Indexed
    private String chatId;

    @Indexed
    private String senderId;

    private String content;
    private String type;        // TEXT, IMAGE, AUDIO, etc.
    private String status;      // SENT, DELIVERED, READ

    @Indexed
    private LocalDateTime sentAt;

    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private String replyToMessageId;
    private List<String> mediaUrls;
    private boolean deleted;
    private String deletedForUserId;
}
