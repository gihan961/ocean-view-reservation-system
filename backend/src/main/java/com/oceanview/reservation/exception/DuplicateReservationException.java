package com.oceanview.reservation.exception;

/**
 * DuplicateReservationException is thrown when attempting to create a duplicate reservation.
 * 
 * This can occur in two scenarios:
 * 1. Attempting to use a reservation number that already exists
 * 2. Attempting to double book a room for the same date range
 * 
 * This exception is caught by the global exception handler and returns
 * a 409 Conflict response to indicate resource conflict.
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
public class DuplicateReservationException extends RuntimeException {

    /**
     * Constructs a new DuplicateReservationException with the specified detail message.
     *
     * @param message the detail message explaining the duplicate reservation error
     */
    public DuplicateReservationException(String message) {
        super(message);
    }

    /**
     * Constructs a new DuplicateReservationException with the specified detail message and cause.
     *
     * @param message the detail message explaining the duplicate reservation error
     * @param cause   the cause of the exception
     */
    public DuplicateReservationException(String message, Throwable cause) {
        super(message, cause);
    }
}
