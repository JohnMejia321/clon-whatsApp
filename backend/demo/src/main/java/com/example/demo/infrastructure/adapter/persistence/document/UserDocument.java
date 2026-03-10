package com.example.demo.infrastructure.adapter.persistence.document;

import com.example.demo.domain.model.User;
import lombok.Builder;
import lombok.Value;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Documento de MongoDB para User.
 * Es la representación que se guarda en la base de datos.
 * 
 * @Value de Lombok hace que sea inmutable.
 */
@Value
@Builder(toBuilder = true)
@Document(collection = "users")
public class UserDocument {

    @Id
    String id;
    String username;
    String email;
    String password;
    String displayName;
    String avatarUrl;
    String about;
    String phone;
    String status; // ONLINE, OFFLINE, AWAY
    LocalDateTime lastSeen;
    LocalDateTime createdAt;
    Set<String> blockedUserIds;
    boolean active;

    /**
     * Convierte el documento de MongoDB al modelo de dominio.
     */
    public User toDomain() {
        return User.builder()
                .id(id)
                .username(username)
                .email(email)
                .password(password)
                .displayName(displayName)
                .avatarUrl(avatarUrl)
                .about(about)
                .phone(phone)
                .status(status != null ? User.UserStatus.valueOf(status) : User.UserStatus.OFFLINE)
                .lastSeen(lastSeen)
                .createdAt(createdAt)
                .blockedUserIds(blockedUserIds)
                .active(active)
                .build();
    }

    /**
     * Crea un documento desde el modelo de dominio.
     */
    public static UserDocument fromDomain(User user) {
        return UserDocument.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .about(user.getAbout())
                .phone(user.getPhone())
                .status(user.getStatus() != null ? user.getStatus().name() : "OFFLINE")
                .lastSeen(user.getLastSeen())
                .createdAt(user.getCreatedAt())
                .blockedUserIds(user.getBlockedUserIds())
                .active(user.isActive())
                .build();
    }
}
