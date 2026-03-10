package com.example.demo.domain.exception;


/**
 * ┌─────────────────────────────────────────────────────────────┐
 * │                  EXCEPCIONES DEL DOMINIO                    │
 * ├─────────────────────────────────────────────────────────────┤
 * │                                                             │
 * │  Las excepciones del dominio representan errores de         │
 * │  NEGOCIO, no errores técnicos.                              │
 * │                                                             │
 * │  Ejemplos de errores de negocio:                            │
 * │  - "El usuario no existe"                                   │
 * │  - "Las credenciales son incorrectas"                       │
 * │  - "Ya existe un usuario con ese email"                     │
 * │  - "No tienes permisos para hacer eso"                      │
 * │                                                             │
 * │  El GlobalExceptionHandler de la infraestructura            │
 * │  las captura y convierte en respuestas HTTP apropiadas.     │
 * └─────────────────────────────────────────────────────────────┘
 */

/** Base para todas las excepciones del dominio */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}