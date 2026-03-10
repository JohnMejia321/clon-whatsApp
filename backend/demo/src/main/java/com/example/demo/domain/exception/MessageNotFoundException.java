package com.example.demo.domain.exception;


public class MessageNotFoundException extends DomainException {

    public MessageNotFoundException(String messageId) {
        super("Mensaje no encontrado: " + messageId);
    }
}