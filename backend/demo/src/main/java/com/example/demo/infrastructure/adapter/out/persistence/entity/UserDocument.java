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
 * │              ENTIDAD MONGODB: UserDocument                  │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Esta clase SÍ tiene anotaciones de MongoDB.                │
 * │  Es la representación de cómo se guarda un User en Mongo.  │
 * │                                                             │
 * │  @Document("users") → colección en MongoDB                 │
 * │  @Id              → campo _id en MongoDB                    │
 * │  @Indexed(unique) → crea un índice único en MongoDB         │
 * │    (permite búsquedas rápidas y evita duplicados)           │
 * │                                                             │
 * │  Diferencia con el modelo de dominio (User.java):           │
 * │  - UserDocument tiene @Document, @Id, @Indexed              │
 * │  - User (dominio) no tiene ninguna anotación de infra       │
 * │                                                             │
 * │  El Mapper convierte entre los dos.                         │
 * └─────────────────────────────────────────────────────────────┘
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class UserDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    @Indexed(unique = true)
    private String email;

    private String password;        // BCrypt hash
    private String displayName;
    private String avatarUrl;
    private String about;
    private String phone;
    private String status;          // Guardamos el enum como String
    private LocalDateTime lastSeen;
    private LocalDateTime createdAt;
    private Set<String> blockedUserIds;
    private boolean active;
}