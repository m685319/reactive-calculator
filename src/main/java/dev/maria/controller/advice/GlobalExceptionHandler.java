package dev.maria.controller.advice;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Flux;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Flux<String>> handle(ConstraintViolationException exception) {
        return ResponseEntity.badRequest().body(Flux.just(exception.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Flux<String>> handle(Exception exception) {
        return ResponseEntity.internalServerError().body(Flux.just("Internal server error"));
    }

}
