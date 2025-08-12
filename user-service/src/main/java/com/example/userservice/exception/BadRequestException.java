package com.example.userservice.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String messageKey) {
        super(messageKey);
    }
}