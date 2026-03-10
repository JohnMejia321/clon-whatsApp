package com.example.demo.domain.exception;


public class UnauthorizedException extends DomainException {

    public UnauthorizedException(String action) {
        super("No tienes permisos para: " + action);
    }
}