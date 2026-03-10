package com.example.demo.infrastructure.adapter.persistence.document;

import com.example.demo.domain.model.Message;
import lombok.Builder;
import lombok.Value;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Documento de MongoDB para Message.
 */
@Value
@Builder(toBuilder = true)
@Document(collection = "messages")
public class MessageDocument {

    @Id
    String id;
    String chatId;
    String senderId;
    String content;
    String type; // TEXT, IMAGE, AUDIO, VIDEO, FILE, SYSTEM
    String status; // SENT, DELIVERED, READ
    LocalDateTime sentAt;
    LocalDateTime deliveredAt;
    LocalDateTime readAt;
    String replyToMessageId;
    List<String> mediaUrls;
    boolean deleted;
    String deletedForUserId;

    /**
     * Convierte el documento de MongoDB al modelo de dominio.
     */
    public Message toDomain() {
        return Message.builder()
                .id(id)
                .chatId(chatId)
                .senderId(senderId)
                .content(content)
                .type(type != null ? Message.MessageType.valueOf(type) : Message.MessageType.TEXT)
                .status(status != null ? Message.MessageStatus.valueOf(status) : Message.MessageStatus.SENT)
                .sentAt(sentAt)
                .deliveredAt(deliveredAt)
                .readAt(readAt)
                .replyToMessageId(replyToMessageId)
                .mediaUrls(mediaUrls)
                .deleted(deleted)
                .deletedForUserId(deletedForUserId)
                .build();
    }

    /**
     * Crea un documento desde el modelo de dominio.
     */
    public static MessageDocument fromDomain(Message message) {
        return MessageDocument.builder()
                .id(message.getId())
                .chatId(message.getChatId())
                .senderId(message.getSenderId())
                .content(message.getContent())
                .type(message.getType() != null ? message.getType().name() : "TEXT")
                .status(message.getStatus() != null ? message.getStatus().name() : "SENT")
                .sentAt(message.getSentAt())
                .deliveredAt(message.getDeliveredAt())
                .readAt(message.getReadAt())
                .replyToMessageId(message.getReplyToMessageId())
                .mediaUrls(message.getMediaUrls())
                .deleted(message.isDeleted())
                .deletedForUserId(message.getDeletedForUserId())
                .build();
    }
}
