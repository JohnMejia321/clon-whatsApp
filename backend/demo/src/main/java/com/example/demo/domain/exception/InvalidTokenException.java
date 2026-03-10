package com.example.demo.domain.exception;


public class InvalidTokenException extends DomainException {

    public InvalidTokenException() {
        super("Token inválido o expirado");
    }

    public InvalidTokenException(String detail) {
        super("Token inválido: " + detail);
    }
}