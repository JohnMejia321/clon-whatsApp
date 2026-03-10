package com.example.demo.domain.exception;


public class UserAlreadyExistsException extends DomainException {

    public UserAlreadyExistsException(String identifier) {
        super("Ya existe un usuario con: " + identifier);
    }
}