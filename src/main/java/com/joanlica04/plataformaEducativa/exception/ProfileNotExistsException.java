package com.joanlica04.plataformaEducativa.exception;

public class ProfileNotExistsException extends RuntimeException {
    public ProfileNotExistsException(String message) {
        super(message);
    }
}