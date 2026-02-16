package com.oceanview.reservation.util;

import com.oceanview.reservation.exception.ValidationException;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * InputValidator provides static utility methods for validating input data.
 * 
 * This class centralizes all validation logic for the application, including:
 * - Email validation
 * - Phone number validation
 * - Date range validation
 * - Required field validation
 * - String length validation
 * 
 * All validation methods throw ValidationException with descriptive messages
 * if validation fails.
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
public class InputValidator {

    // Email pattern: RFC 5322 simplified
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$"
    );

    // Phone pattern: +1-999-999-9999 or +1 999 999 9999 or 1-999-999-9999 or 10+ digits
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[0-9]{1,3}?[-\\s]?[(]?[0-9]{1,4}[)]?[-\\s]?[0-9]{1,4}[-\\s]?[0-9]{1,9}$|^[+]?[0-9]{10,}$"
    );

    /**
     * Private constructor to prevent instantiation.
     * This is a utility class with only static methods.
     */
    private InputValidator() {
        throw new AssertionError("Cannot instantiate InputValidator");
    }

    /**
     * Validates that a value is not null or empty.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if value is null or empty
     */
    public static void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    /**
     * Validates that a value is not null.
     *
     * @param value     the value to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if value is null
     */
    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(fieldName + " is required");
        }
    }

    /**
     * Validates string length is within specified range.
     *
     * @param value     the string to validate
     * @param minLength the minimum length (inclusive)
     * @param maxLength the maximum length (inclusive)
     * @param fieldName the name of the field for error message
     * @throws ValidationException if length is out of range
     */
    public static void validateLength(String value, int minLength, int maxLength, String fieldName) {
        if (value != null && (value.length() < minLength || value.length() > maxLength)) {
            throw new ValidationException(
                    fieldName + " must be between " + minLength + " and " + maxLength + " characters"
            );
        }
    }

    /**
     * Validates that a string is a valid email address.
     *
     * @param email the email address to validate
     * @throws ValidationException if email format is invalid
     */
    public static void validateEmail(String email) {
        validateRequired(email, "Email");
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ValidationException("Email format is invalid: " + email);
        }
    }

    /**
     * Validates that a string is a valid phone number.
     * 
     * Accepts formats like:
     * - +1 (555) 123-4567
     * - +1-555-123-4567
     * - +1 555 123 4567
     * - 15551234567
     * - +44 20 7946 0958
     *
     * @param phoneNumber the phone number to validate
     * @throws ValidationException if phone number format is invalid
     */
    public static void validatePhoneNumber(String phoneNumber) {
        validateRequired(phoneNumber, "Phone number");
        if (!PHONE_PATTERN.matcher(phoneNumber).matches()) {
            throw new ValidationException("Phone number format is invalid: " + phoneNumber);
        }
    }

    /**
     * Validates that a number is positive.
     *
     * @param value     the number to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if number is not positive
     */
    public static void validatePositive(long value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be positive");
        }
    }

    /**
     * Validates that a number is positive.
     *
     * @param value     the number to validate
     * @param fieldName the name of the field for error message
     * @throws ValidationException if number is not positive
     */
    public static void validatePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new ValidationException(fieldName + " must be positive");
        }
    }

    /**
     * Validates that a number is within a range.
     *
     * @param value     the number to validate
     * @param minValue  the minimum value (inclusive)
     * @param maxValue  the maximum value (inclusive)
     * @param fieldName the name of the field for error message
     * @throws ValidationException if value is out of range
     */
    public static void validateRange(int value, int minValue, int maxValue, String fieldName) {
        if (value < minValue || value > maxValue) {
            throw new ValidationException(
                    fieldName + " must be between " + minValue + " and " + maxValue
            );
        }
    }

    /**
     * Validates that check-in date is before check-out date.
     *
     * @param checkInDate  the check-in date
     * @param checkOutDate the check-out date
     * @throws ValidationException if check-in date is not before check-out date
     */
    public static void validateDateRange(LocalDate checkInDate, LocalDate checkOutDate) {
        validateNotNull(checkInDate, "Check-in date");
        validateNotNull(checkOutDate, "Check-out date");

        if (!checkInDate.isBefore(checkOutDate)) {
            throw new ValidationException("Check-out date must be after check-in date");
        }
    }

    /**
     * Validates that check-in date is not in the past.
     *
     * @param checkInDate the check-in date
     * @throws ValidationException if check-in date is in the past
     */
    public static void validateCheckInDateNotInPast(LocalDate checkInDate) {
        validateNotNull(checkInDate, "Check-in date");

        if (checkInDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Check-in date cannot be in the past");
        }
    }

    /**
     * Validates that check-out date is after check-in date (minimum 1 day).
     *
     * @param checkInDate  the check-in date
     * @param checkOutDate the check-out date
     * @throws ValidationException if difference is less than 1 day
     */
    public static void validateMinimumStay(LocalDate checkInDate, LocalDate checkOutDate) {
        validateDateRange(checkInDate, checkOutDate);

        // At least 1 day stay required
        if (!checkOutDate.isAfter(checkInDate.plusDays(1))) {
            throw new ValidationException("Minimum stay is 1 night");
        }
    }

    /**
     * Validates that check-out date is not too far in future (max 2 years).
     *
     * @param checkOutDate the check-out date
     * @throws ValidationException if check-out date is too far in future
     */
    public static void validateMaximumFutureDate(LocalDate checkOutDate) {
        validateNotNull(checkOutDate, "Check-out date");

        LocalDate maxDate = LocalDate.now().plusYears(2);
        if (checkOutDate.isAfter(maxDate)) {
            throw new ValidationException("Check-out date cannot be more than 2 years in the future");
        }
    }

    /**
     * Validates reservation number format (alphanumeric, 8-16 characters).
     *
     * @param reservationNumber the reservation number to validate
     * @throws ValidationException if format is invalid
     */
    public static void validateReservationNumber(String reservationNumber) {
        validateRequired(reservationNumber, "Reservation number");
        validateLength(reservationNumber, 8, 16, "Reservation number");

        if (!reservationNumber.matches("^[A-Z0-9]+$")) {
            throw new ValidationException("Reservation number must be alphanumeric (uppercase)");
        }
    }

    /**
     * Validates that number of guests is within acceptable range.
     * Typical hotel rooms accommodate 1-6 guests.
     *
     * @param numberOfGuests the number of guests
     * @throws ValidationException if number is invalid
     */
    public static void validateNumberOfGuests(int numberOfGuests) {
        validatePositive(numberOfGuests, "Number of guests");
        validateRange(numberOfGuests, 1, 6, "Number of guests");
    }

    /**
     * Validates that number of guests doesn't exceed room capacity.
     *
     * @param numberOfGuests the number of guests
     * @param roomCapacity   the room's maximum capacity
     * @throws ValidationException if guests exceed capacity
     */
    public static void validateGuestCountAgainstCapacity(int numberOfGuests, int roomCapacity) {
        if (numberOfGuests > roomCapacity) {
            throw new ValidationException(
                    "Number of guests (" + numberOfGuests + ") exceeds room capacity (" + roomCapacity + ")"
            );
        }
    }

    /**
     * Validates guest name format.
     *
     * @param guestName the guest name to validate
     * @throws ValidationException if format is invalid
     */
    public static void validateGuestName(String guestName) {
        validateRequired(guestName, "Guest name");
        validateLength(guestName, 2, 100, "Guest name");
    }

    /**
     * Validates notes field (if provided).
     *
     * @param notes the notes to validate
     * @throws ValidationException if notes exceed maximum length
     */
    public static void validateNotes(String notes) {
        if (notes != null && notes.length() > 500) {
            throw new ValidationException("Notes cannot exceed 500 characters");
        }
    }
}
