package com.hms.exception;

import io.jsonwebtoken.JwtException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.logging.Logger;

@RestControllerAdvice
public class ExceptionHandlerAdvice {

    private static final Logger logger = Logger.getLogger(ExceptionHandlerAdvice.class.getName());

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception ex) {
        logger.warning("Error: " + ex.getMessage());
        String message = ex.getMessage() != null ? ex.getMessage() : "An error occurred";

        if (ex instanceof JwtException || message.contains("Authorization header")) {
            return ResponseEntity.status(401).body(message);
        } else if (message.contains("Insufficient permissions")) {
            return ResponseEntity.status(403).body(message);
        } else if (message.contains("conflict") || message.contains("exists")) {
            return ResponseEntity.status(409).body(message);
        } else if (ex instanceof NullPointerException || ex instanceof IllegalStateException) {
            return ResponseEntity.status(500).body("Internal server error");
        }
        return ResponseEntity.status(404).body(message);
    }
}