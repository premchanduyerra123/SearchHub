package com.codewalnut.auth.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class AuthErrors {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ErrorResponse> invalid() {
    return ResponseEntity.badRequest().body(
      new ErrorResponse("Username and password are required")
    );
  }

  @ExceptionHandler(ResponseStatusException.class)
  ResponseEntity<ErrorResponse> status(ResponseStatusException error) {
    return ResponseEntity.status(error.getStatusCode()).body(
      new ErrorResponse(error.getReason())
    );
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ErrorResponse> malformed() {
    return ResponseEntity.badRequest().body(
      new ErrorResponse("Invalid request body")
    );
  }
}
