package com.example.demo.domain.exception;


public class ChatNotFoundException extends DomainException {

    public ChatNotFoundException(String chatId) {
        super("Chat no encontrado: " + chatId);
    }
}