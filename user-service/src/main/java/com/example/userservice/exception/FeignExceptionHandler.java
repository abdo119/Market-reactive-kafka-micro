package com.example.userservice.exception;

import feign.FeignException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FeignExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> handleFeign(FeignException ex) {
        // Propagate product-service status
        HttpStatus status = HttpStatus.resolve(ex.status());
        if (status == null) status = HttpStatus.BAD_GATEWAY;

        // Body from product-service (e.g. {"status":401,...})
        String body = ex.contentUTF8();
        if (body == null || body.isBlank()) {
            body = "{\"status\":" + status.value() + ",\"error\":\"" + status.getReasonPhrase() + "\"}";
        }

        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
