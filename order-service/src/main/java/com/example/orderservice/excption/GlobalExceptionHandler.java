package com.example.orderservice.excption;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;
    public GlobalExceptionHandler(MessageSource messageSource) { this.messageSource = messageSource; }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBind(BindException ex) {
        String field = ex.getFieldError() != null ? ex.getFieldError().getField() : "field";
        String defaultMessage = ex.getFieldError() != null ? ex.getFieldError().getDefaultMessage() : "Invalid input";
        return ResponseEntity.badRequest().body(new ErrorResponse(field + ": " + defaultMessage));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> bad(BadRequestException ex) { return build(ex, HttpStatus.BAD_REQUEST); }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorResponse> nf(NotFoundException ex) { return build(ex, HttpStatus.NOT_FOUND); }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> rt(RuntimeException ex) { return build(ex, HttpStatus.INTERNAL_SERVER_ERROR); }

    private ResponseEntity<ErrorResponse> build(RuntimeException ex, HttpStatus status) {
        String msg = messageSource.getMessage(ex.getMessage(), null, ex.getMessage(), Locale.getDefault());
        return ResponseEntity.status(status).body(new ErrorResponse(msg));
    }

    @Data @AllArgsConstructor static class ErrorResponse { private String message; }
}
