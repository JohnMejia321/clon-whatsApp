package com.example.demo.domain.exception;


public class UserNotFoundException extends DomainException {

    public UserNotFoundException(String identifier) {
        super("Usuario no encontrado: " + identifier);
    }
}