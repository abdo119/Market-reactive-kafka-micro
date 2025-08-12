// UnauthorizedException.java
package com.example.userservice.exception;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String messageKey) {
        super(messageKey);
    }
}