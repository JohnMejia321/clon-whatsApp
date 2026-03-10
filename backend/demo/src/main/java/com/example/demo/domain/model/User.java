package com.example.demo.domain.model;


import lombok.Builder;
import lombok.Value;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │                    MODELO DE DOMINIO: User                  │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  ¿Qué es esto?                                              │
 * │  Es la representación PURA de un usuario en nuestra app.   │
 * │  NO tiene anotaciones de MongoDB, NO tiene anotaciones     │
 * │  de Spring. Es Java puro.                                   │
 * │                                                             │
 * │  ¿Por qué @Value y @Builder de Lombok?                      │
 * │  @Value → hace la clase INMUTABLE (todos los campos son     │
 * │           final). En arquitectura hexagonal, los modelos   │
 * │           de dominio suelen ser inmutables para evitar      │
 * │           efectos secundarios.                              │
 * │  @Builder → nos permite crear objetos así:                  │
 * │    User.builder().name("Juan").email("j@j.com").build()    │
 * │                                                             │
 * │  Reglas de negocio que viven AQUÍ:                          │
 * │  - isOnline() → lógica para saber si está en línea          │
 * │  - canSendMessageTo() → lógica de permisos                 │
 * └─────────────────────────────────────────────────────────────┘
 */
@Value
@Builder(toBuilder = true)
public class User {

    String id;
    String username;        // nombre único, ej: "juan_perez"
    String email;
    String password;        // hasheado con BCrypt, nunca en texto plano
    String displayName;     // nombre que ven los demás, ej: "Juan Pérez"
    String avatarUrl;       // URL de la foto de perfil
    String about;           // estado/bio, ej: "Disponible"
    String phone;           // número de teléfono
    UserStatus status;      // ONLINE, OFFLINE, AWAY
    LocalDateTime lastSeen; // cuándo fue la última vez que estuvo activo
    LocalDateTime createdAt;
    Set<String> blockedUserIds; // IDs de usuarios que ha bloqueado
    boolean active;         // si la cuenta está activa o fue eliminada

    // ══════════════════════════════════════════
    // REGLAS DE NEGOCIO DEL DOMINIO
    // ══════════════════════════════════════════

    /**
     * Un usuario está "en línea" si su status es ONLINE
     * y su último visto fue hace menos de 5 minutos.
     */
    public boolean isOnline() {
        if (status == UserStatus.ONLINE) return true;
        if (lastSeen == null) return false;
        return lastSeen.isAfter(LocalDateTime.now().minusMinutes(5));
    }

    /**
     * Verifica si este usuario puede enviar mensajes a otro.
     * No puede si lo tiene bloqueado.
     */
    public boolean canSendMessageTo(User target) {
        if (blockedUserIds != null && blockedUserIds.contains(target.getId())) {
            return false;
        }
        if (target.getBlockedUserIds() != null && target.getBlockedUserIds().contains(this.id)) {
            return false;
        }
        return target.isActive();
    }

    /**
     * Actualiza el estado del usuario (devuelve una nueva instancia
     * porque el objeto es inmutable — patrón funcional).
     */
    public User withStatus(UserStatus newStatus) {
        return this.toBuilder()
                .status(newStatus)
                .lastSeen(LocalDateTime.now())
                .build();
    }

    // ══════════════════════════════════════════
    // ENUM: posibles estados del usuario
    // ══════════════════════════════════════════
    public enum UserStatus {
        ONLINE,   // conectado ahora mismo
        OFFLINE,  // desconectado
        AWAY      // ausente (sin actividad por un tiempo)
    }
}