package com.example.demo.infrastructure.adapter.out.persistence.mapper;


import com.example.demo.domain.model.Chat;
import com.example.demo.domain.model.Message;
import com.example.demo.domain.model.User;
import com.example.demo.infrastructure.adapter.out.persistence.entity.ChatDocument;
import com.example.demo.infrastructure.adapter.out.persistence.entity.MessageDocument;
import com.example.demo.infrastructure.adapter.out.persistence.entity.UserDocument;
import org.springframework.stereotype.Component;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │              MAPPER DE PERSISTENCIA                         │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Convierte entre:                                           │
 * │  - Modelo de Dominio  ←→  Documento de MongoDB              │
 * │                                                             │
 * │  ¿Por qué necesitamos esto?                                 │
 * │  Porque el dominio usa clases Java puras (sin anotaciones   │
 * │  de Mongo), y MongoDB necesita sus propias clases           │
 * │  anotadas con @Document.                                    │
 * │                                                             │
 * │  Este mapper es el "traductor" entre los dos mundos.        │
 * │                                                             │
 * │  Nota: toDomain vs toDocument                               │
 * │  toDomain   → MongoDB → Dominio (cuando leemos de BD)       │
 * │  toDocument → Dominio → MongoDB (cuando guardamos en BD)    │
 * └─────────────────────────────────────────────────────────────┘
 */
@Component
public class PersistenceMapper {

    // ══════════════════════════════════════════
    // USER MAPPER
    // ══════════════════════════════════════════

    public User toDomain(UserDocument doc) {
        if (doc == null) return null;
        return User.builder()
                .id(doc.getId())
                .username(doc.getUsername())
                .email(doc.getEmail())
                .password(doc.getPassword())
                .displayName(doc.getDisplayName())
                .avatarUrl(doc.getAvatarUrl())
                .about(doc.getAbout())
                .phone(doc.getPhone())
                .status(doc.getStatus() != null
                        ? User.UserStatus.valueOf(doc.getStatus())
                        : User.UserStatus.OFFLINE)
                .lastSeen(doc.getLastSeen())
                .createdAt(doc.getCreatedAt())
                .blockedUserIds(doc.getBlockedUserIds())
                .active(doc.isActive())
                .build();
    }

    public UserDocument toDocument(User user) {
        if (user == null) return null;
        return UserDocument.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .about(user.getAbout())
                .phone(user.getPhone())
                .status(user.getStatus() != null ? user.getStatus().name() : User.UserStatus.OFFLINE.name())
                .lastSeen(user.getLastSeen())
                .createdAt(user.getCreatedAt())
                .blockedUserIds(user.getBlockedUserIds())
                .active(user.isActive())
                .build();
    }

    // ══════════════════════════════════════════
    // CHAT MAPPER
    // ══════════════════════════════════════════

    public Chat toDomain(ChatDocument doc) {
        if (doc == null) return null;
        return Chat.builder()
                .id(doc.getId())
                .type(doc.getType() != null ? Chat.ChatType.valueOf(doc.getType()) : Chat.ChatType.PRIVATE)
                .name(doc.getName())
                .description(doc.getDescription())
                .avatarUrl(doc.getAvatarUrl())
                .memberIds(doc.getMemberIds())
                .adminIds(doc.getAdminIds())
                .createdBy(doc.getCreatedBy())
                .createdAt(doc.getCreatedAt())
                .lastMessageId(doc.getLastMessageId())
                .lastMessagePreview(doc.getLastMessagePreview())
                .lastMessageAt(doc.getLastMessageAt())
                .active(doc.isActive())
                .build();
    }

    public ChatDocument toDocument(Chat chat) {
        if (chat == null) return null;
        return ChatDocument.builder()
                .id(chat.getId())
                .type(chat.getType() != null ? chat.getType().name() : Chat.ChatType.PRIVATE.name())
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

    // ══════════════════════════════════════════
    // MESSAGE MAPPER
    // ══════════════════════════════════════════

    public Message toDomain(MessageDocument doc) {
        if (doc == null) return null;
        return Message.builder()
                .id(doc.getId())
                .chatId(doc.getChatId())
                .senderId(doc.getSenderId())
                .content(doc.getContent())
                .type(doc.getType() != null
                        ? Message.MessageType.valueOf(doc.getType())
                        : Message.MessageType.TEXT)
                .status(doc.getStatus() != null
                        ? Message.MessageStatus.valueOf(doc.getStatus())
                        : Message.MessageStatus.SENT)
                .sentAt(doc.getSentAt())
                .deliveredAt(doc.getDeliveredAt())
                .readAt(doc.getReadAt())
                .replyToMessageId(doc.getReplyToMessageId())
                .mediaUrls(doc.getMediaUrls())
                .deleted(doc.isDeleted())
                .deletedForUserId(doc.getDeletedForUserId())
                .build();
    }

    public MessageDocument toDocument(Message message) {
        if (message == null) return null;
        return MessageDocument.builder()
                .id(message.getId())
                .chatId(message.getChatId())
                .senderId(message.getSenderId())
                .content(message.getContent())
                .type(message.getType() != null ? message.getType().name() : Message.MessageType.TEXT.name())
                .status(message.getStatus() != null ? message.getStatus().name() : Message.MessageStatus.SENT.name())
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