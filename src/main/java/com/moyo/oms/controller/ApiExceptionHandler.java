package com.moyo.oms.controller;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns common failures into a JSON body of the form {"message": "..."} with a fitting status. */
@RestControllerAdvice
public class ApiExceptionHandler {

   @ExceptionHandler(NoSuchElementException.class)
   public ResponseEntity<Map<String, String>> notFound(NoSuchElementException e) {
      return error(HttpStatus.NOT_FOUND, "Not found.");
   }

   @ExceptionHandler(MethodArgumentNotValidException.class)
   public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException e) {
      String message = e.getBindingResult().getFieldErrors().stream()
         .map(f -> f.getField() + " " + f.getDefaultMessage())
         .collect(Collectors.joining(", "));
      return error(HttpStatus.BAD_REQUEST, message.isEmpty() ? "Invalid request." : message);
   }

   @ExceptionHandler(HttpMessageNotReadableException.class)
   public ResponseEntity<Map<String, String>> unreadable(HttpMessageNotReadableException e) {
      return error(HttpStatus.BAD_REQUEST, "The request body is not valid JSON for this endpoint.");
   }

   @ExceptionHandler(DataIntegrityViolationException.class)
   public ResponseEntity<Map<String, String>> conflict(DataIntegrityViolationException e) {
      return error(HttpStatus.CONFLICT, "That would create a duplicate or break a link to other data.");
   }

   private static ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
      return ResponseEntity.status(status).body(Map.of("message", message));
   }
}
