package com.oceanview.reservation.exception;

/**
 * ValidationException is thrown when input validation fails.
 * 
 * Used for validation errors that don't fit other exception categories.
 * This exception is caught by the global exception handler and returns
 * a 400 Bad Request response with appropriate error message.
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
public class ValidationException extends RuntimeException {

    /**
     * Constructs a new ValidationException with the specified detail message.
     *
     * @param message the detail message explaining the validation error
     */
    public ValidationException(String message) {
        super(message);
    }

    /**
     * Constructs a new ValidationException with the specified detail message and cause.
     *
     * @param message the detail message explaining the validation error
     * @param cause   the cause of the exception
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
