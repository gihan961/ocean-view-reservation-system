package com.oceanview.reservation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * GlobalExceptionHandler provides centralized exception handling for the entire application.
 * 
 * This handler catches all exceptions thrown by controllers, services, and repositories,
 * and returns appropriate HTTP responses with consistent error formatting.
 * 
 * Supported exceptions:
 * - ValidationException: 400 Bad Request
 * - ResourceNotFoundException: 404 Not Found
 * - InvalidReservationException: 400 Bad Request
 * - DuplicateReservationException: 409 Conflict
 * - MethodArgumentNotValidException: 400 Bad Request (JSR-303 validation)
 * - Exception: 500 Internal Server Error
 * 
 * @author OceanView Dev Team
 * @version 2.0
 * @since 2026-02-16
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles ValidationException - thrown when input validation fails.
     * Returns 400 Bad Request response.
     *
     * @param ex      the ValidationException
     * @param request the web request context
     * @return ResponseEntity with 400 status and error details
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            ValidationException ex,
            WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Error");
        body.put("message", ex.getMessage());
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles ResourceNotFoundException - thrown when requested resource is not found.
     * Returns 404 Not Found response.
     *
     * @param ex      the ResourceNotFoundException
     * @param request the web request context
     * @return ResponseEntity with 404 status and error details
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFoundException(
            ResourceNotFoundException ex,
            WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("error", "Not Found");
        body.put("message", ex.getMessage());
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }

    /**
     * Handles InvalidReservationException - thrown for business logic violations.
     * Returns 400 Bad Request response.
     *
     * @param ex      the InvalidReservationException
     * @param request the web request context
     * @return ResponseEntity with 400 status and error details
     */
    @ExceptionHandler(InvalidReservationException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidReservationException(
            InvalidReservationException ex,
            WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Invalid Reservation");
        body.put("message", ex.getMessage());
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles DuplicateReservationException - thrown when attempting to create a duplicate.
     * Returns 409 Conflict response.
     *
     * @param ex      the DuplicateReservationException
     * @param request the web request context
     * @return ResponseEntity with 409 status and error details
     */
    @ExceptionHandler(DuplicateReservationException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateReservationException(
            DuplicateReservationException ex,
            WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.CONFLICT.value());
        body.put("error", "Conflict");
        body.put("message", ex.getMessage());
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.CONFLICT);
    }

    /**
     * Handles MethodArgumentNotValidException - thrown by Spring's JSR-303 validation.
     * Returns 400 Bad Request with field-level error details.
     *
     * @param ex      the MethodArgumentNotValidException
     * @param request the web request context
     * @return ResponseEntity with 400 status and field error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Validation Error");
        body.put("message", "Request validation failed");

        // Extract field errors
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (existing, replacement) -> existing + "; " + replacement
                ));

        // Extract global errors
        List<String> globalErrors = ex.getBindingResult()
                .getGlobalErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.toList());

        body.put("fieldErrors", fieldErrors);
        if (!globalErrors.isEmpty()) {
            body.put("globalErrors", globalErrors);
        }
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles all other exceptions not covered by specific handlers.
     * Returns 500 Internal Server Error response.
     *
     * @param ex      the Exception
     * @param request the web request context
     * @return ResponseEntity with 500 status and error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex,
            WebRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", "Internal Server Error");
        body.put("message", ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred");
        body.put("path", request.getDescription(false).replace("uri=", ""));

        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
