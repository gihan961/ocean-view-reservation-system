package com.oceanview.reservation.util;

import com.oceanview.reservation.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * InputValidatorTest tests all validation methods in InputValidator.
 * 
 * Test Coverage:
 * - Required field validation
 * - Email validation
 * - Phone number validation
 * - Date range validation
 * - String length validation
 * - Numeric range validation
 * - Guest count validation
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
@DisplayName("InputValidator Tests")
class InputValidatorTest {

    // ==================== REQUIRED FIELD VALIDATION ====================

    @Test
    @DisplayName("Should pass when required string field is provided")
    void testValidateRequiredWithValidString() {
        assertDoesNotThrow(() -> InputValidator.validateRequired("John Doe", "Name"));
    }

    @Test
    @DisplayName("Should throw ValidationException when required string is null")
    void testValidateRequiredWithNull() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateRequired(null, "Email")
        );
        assertEquals("Email is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ValidationException when required string is empty")
    void testValidateRequiredWithEmpty() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateRequired("", "Name")
        );
        assertEquals("Name is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ValidationException when required string is whitespace only")
    void testValidateRequiredWithWhitespace() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateRequired("   ", "Name")
        );
        assertEquals("Name is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should pass when non-null object is provided")
    void testValidateNotNullWithValidObject() {
        assertDoesNotThrow(() -> InputValidator.validateNotNull(1L, "ID"));
    }

    @Test
    @DisplayName("Should throw ValidationException when object is null")
    void testValidateNotNullWithNull() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateNotNull(null, "RoomID")
        );
        assertEquals("RoomID is required", exception.getMessage());
    }

    // ==================== EMAIL VALIDATION ====================

    @Test
    @DisplayName("Should pass for valid email formats")
    void testValidEmailFormats() {
        assertDoesNotThrow(() -> InputValidator.validateEmail("user@example.com"));
        assertDoesNotThrow(() -> InputValidator.validateEmail("john.doe@company.co.uk"));
        assertDoesNotThrow(() -> InputValidator.validateEmail("test+tag@subdomain.example.com"));
    }

    @Test
    @DisplayName("Should throw ValidationException for invalid email formats")
    void testInvalidEmailFormats() {
        assertThrows(ValidationException.class, () -> InputValidator.validateEmail("invalid-email"));
        assertThrows(ValidationException.class, () -> InputValidator.validateEmail("@example.com"));
        assertThrows(ValidationException.class, () -> InputValidator.validateEmail("user@"));
        assertThrows(ValidationException.class, () -> InputValidator.validateEmail("user@example"));
    }

    // ==================== PHONE VALIDATION ====================

    @Test
    @DisplayName("Should pass for valid phone number formats")
    void testValidPhoneFormats() {
        assertDoesNotThrow(() -> InputValidator.validatePhoneNumber("+1 (555) 123-4567"));
        assertDoesNotThrow(() -> InputValidator.validatePhoneNumber("+1-555-123-4567"));
        assertDoesNotThrow(() -> InputValidator.validatePhoneNumber("+1 555 123 4567"));
        assertDoesNotThrow(() -> InputValidator.validatePhoneNumber("15551234567"));
        assertDoesNotThrow(() -> InputValidator.validatePhoneNumber("+44 20 7946 0958"));
        assertDoesNotThrow(() -> InputValidator.validatePhoneNumber("+886 2 1234 5678"));
    }

    @Test
    @DisplayName("Should throw ValidationException for invalid phone formats")
    void testInvalidPhoneFormats() {
        assertThrows(ValidationException.class, () -> InputValidator.validatePhoneNumber("123"));
        assertThrows(ValidationException.class, () -> InputValidator.validatePhoneNumber("abc-def-ghij"));
        assertThrows(ValidationException.class, () -> InputValidator.validatePhoneNumber(""));
    }

    // ==================== STRING LENGTH VALIDATION ====================

    @Test
    @DisplayName("Should pass for strings within length range")
    void testValidLength() {
        assertDoesNotThrow(() -> InputValidator.validateLength("John Doe", 2, 100, "Name"));
    }

    @Test
    @DisplayName("Should throw ValidationException for strings too short")
    void testStringTooShort() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateLength("J", 2, 100, "Name")
        );
        assertTrue(exception.getMessage().contains("between 2 and 100"));
    }

    @Test
    @DisplayName("Should throw ValidationException for strings too long")
    void testStringTooLong() {
        String longString = "A".repeat(501);
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateLength(longString, 1, 500, "Notes")
        );
        assertTrue(exception.getMessage().contains("between 1 and 500"));
    }

    // ==================== POSITIVE NUMBER VALIDATION ====================

    @Test
    @DisplayName("Should pass for positive long numbers")
    void testValidPositiveLong() {
        assertDoesNotThrow(() -> InputValidator.validatePositive(1L, "ID"));
        assertDoesNotThrow(() -> InputValidator.validatePositive(999L, "ID"));
    }

    @Test
    @DisplayName("Should throw ValidationException for non-positive long numbers")
    void testInvalidPositiveLong() {
        assertThrows(ValidationException.class, () -> InputValidator.validatePositive(0L, "ID"));
        assertThrows(ValidationException.class, () -> InputValidator.validatePositive(-1L, "ID"));
    }

    @Test
    @DisplayName("Should pass for positive int numbers")
    void testValidPositiveInt() {
        assertDoesNotThrow(() -> InputValidator.validatePositive(1, "Guests"));
        assertDoesNotThrow(() -> InputValidator.validatePositive(6, "Guests"));
    }

    @Test
    @DisplayName("Should throw ValidationException for non-positive int numbers")
    void testInvalidPositiveInt() {
        assertThrows(ValidationException.class, () -> InputValidator.validatePositive(0, "Guests"));
        assertThrows(ValidationException.class, () -> InputValidator.validatePositive(-5, "Guests"));
    }

    // ==================== NUMERIC RANGE VALIDATION ====================

    @Test
    @DisplayName("Should pass for numbers within range")
    void testValidRange() {
        assertDoesNotThrow(() -> InputValidator.validateRange(3, 1, 6, "Guests"));
    }

    @Test
    @DisplayName("Should pass for numbers at range boundaries")
    void testRangeBoundaries() {
        assertDoesNotThrow(() -> InputValidator.validateRange(1, 1, 6, "Guests")); // min
        assertDoesNotThrow(() -> InputValidator.validateRange(6, 1, 6, "Guests")); // max
    }

    @Test
    @DisplayName("Should throw ValidationException for numbers outside range")
    void testInvalidRange() {
        assertThrows(ValidationException.class, () -> InputValidator.validateRange(0, 1, 6, "Guests"));
        assertThrows(ValidationException.class, () -> InputValidator.validateRange(7, 1, 6, "Guests"));
    }

    // ==================== DATE RANGE VALIDATION ====================

    @Test
    @DisplayName("Should pass for valid date ranges")
    void testValidDateRange() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(3);
        assertDoesNotThrow(() -> InputValidator.validateDateRange(checkIn, checkOut));
    }

    @Test
    @DisplayName("Should throw ValidationException when checkout is before checkin")
    void testInvalidDateRange() {
        LocalDate checkIn = LocalDate.now().plusDays(5);
        LocalDate checkOut = checkIn.minusDays(1);
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateDateRange(checkIn, checkOut)
        );
        assertEquals("Check-out date must be after check-in date", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ValidationException when dates are equal")
    void testEqualDates() {
        LocalDate checkIn = LocalDate.now().plusDays(5);
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateDateRange(checkIn, checkIn)
        );
        assertEquals("Check-out date must be after check-in date", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw ValidationException when checkin is in past")
    void testCheckInInPast() {
        LocalDate checkIn = LocalDate.now().minusDays(1);
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateCheckInDateNotInPast(checkIn)
        );
        assertEquals("Check-in date cannot be in the past", exception.getMessage());
    }

    @Test
    @DisplayName("Should pass for checkin today or in future")
    void testCheckInTodayOrFuture() {
        assertDoesNotThrow(() -> InputValidator.validateCheckInDateNotInPast(LocalDate.now()));
        assertDoesNotThrow(() -> InputValidator.validateCheckInDateNotInPast(LocalDate.now().plusDays(1)));
    }

    @Test
    @DisplayName("Should throw ValidationException for stays less than 1 night")
    void testMinimumStayValidation() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOutSameDay = checkIn; // Same day (0 nights)
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateMinimumStay(checkIn, checkOutSameDay)
        );
        assertEquals("Minimum stay is 1 night", exception.getMessage());
    }

    @Test
    @DisplayName("Should pass for stays of 1 or more nights")
    void testValidMinimumStay() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOutOneNight = checkIn.plusDays(1); // 1 night
        assertDoesNotThrow(() -> InputValidator.validateMinimumStay(checkIn, checkOutOneNight));

        LocalDate checkOutFiveNights = checkIn.plusDays(5); // 5 nights
        assertDoesNotThrow(() -> InputValidator.validateMinimumStay(checkIn, checkOutFiveNights));
    }

    @Test
    @DisplayName("Should throw ValidationException for dates more than 2 years in future")
    void testMaximumFutureDateValidation() {
        LocalDate tooFar = LocalDate.now().plusYears(3);
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateMaximumFutureDate(tooFar)
        );
        assertEquals("Check-out date cannot be more than 2 years in the future", exception.getMessage());
    }

    @Test
    @DisplayName("Should pass for dates within 2 years")
    void testValidMaximumFutureDate() {
        assertDoesNotThrow(() -> InputValidator.validateMaximumFutureDate(LocalDate.now().plusYears(1)));
        assertDoesNotThrow(() -> InputValidator.validateMaximumFutureDate(LocalDate.now().plusYears(2)));
    }

    // ==================== GUEST COUNT VALIDATION ====================

    @Test
    @DisplayName("Should pass for valid guest counts")
    void testValidGuestCount() {
        assertDoesNotThrow(() -> InputValidator.validateNumberOfGuests(1));
        assertDoesNotThrow(() -> InputValidator.validateNumberOfGuests(3));
        assertDoesNotThrow(() -> InputValidator.validateNumberOfGuests(6));
    }

    @Test
    @DisplayName("Should throw ValidationException for invalid guest counts")
    void testInvalidGuestCount() {
        assertThrows(ValidationException.class, () -> InputValidator.validateNumberOfGuests(0));
        assertThrows(ValidationException.class, () -> InputValidator.validateNumberOfGuests(-1));
        assertThrows(ValidationException.class, () -> InputValidator.validateNumberOfGuests(7));
    }

    @Test
    @DisplayName("Should throw ValidationException when guests exceed room capacity")
    void testGuestCountExceedsCapacity() {
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateGuestCountAgainstCapacity(5, 4)
        );
        assertTrue(exception.getMessage().contains("exceeds room capacity"));
    }

    @Test
    @DisplayName("Should pass when guests are within room capacity")
    void testGuestCountWithinCapacity() {
        assertDoesNotThrow(() -> InputValidator.validateGuestCountAgainstCapacity(2, 4));
        assertDoesNotThrow(() -> InputValidator.validateGuestCountAgainstCapacity(4, 4));
    }

    // ==================== GUEST NAME VALIDATION ====================

    @Test
    @DisplayName("Should pass for valid guest names")
    void testValidGuestName() {
        assertDoesNotThrow(() -> InputValidator.validateGuestName("John Doe"));
        assertDoesNotThrow(() -> InputValidator.validateGuestName("Maria García López"));
    }

    @Test
    @DisplayName("Should throw ValidationException for invalid guest names")
    void testInvalidGuestName() {
        assertThrows(ValidationException.class, () -> InputValidator.validateGuestName("J")); // too short
        assertThrows(ValidationException.class, () -> InputValidator.validateGuestName("")); // empty
    }

    // ==================== NOTES VALIDATION ====================

    @Test
    @DisplayName("Should pass for valid or null notes")
    void testValidNotes() {
        assertDoesNotThrow(() -> InputValidator.validateNotes(null));
        assertDoesNotThrow(() -> InputValidator.validateNotes("Please leave at front desk"));
    }

    @Test
    @DisplayName("Should throw ValidationException for notes exceeding max length")
    void testNotesTooLong() {
        String longNotes = "A".repeat(501);
        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> InputValidator.validateNotes(longNotes)
        );
        assertEquals("Notes cannot exceed 500 characters", exception.getMessage());
    }

    // ==================== RESERVATION NUMBER VALIDATION ====================

    @Test
    @DisplayName("Should pass for valid reservation numbers")
    void testValidReservationNumber() {
        assertDoesNotThrow(() -> InputValidator.validateReservationNumber("RES12345678"));
        assertDoesNotThrow(() -> InputValidator.validateReservationNumber("BOOKING1234"));
    }

    @Test
    @DisplayName("Should throw ValidationException for invalid reservation numbers")
    void testInvalidReservationNumber() {
        // Too short
        assertThrows(ValidationException.class, () -> InputValidator.validateReservationNumber("RES123"));
        
        // Too long
        assertThrows(ValidationException.class, () -> InputValidator.validateReservationNumber("RES1234567890ABCD1"));
        
        // Contains lowercase
        assertThrows(ValidationException.class, () -> InputValidator.validateReservationNumber("res12345678"));
        
        // Contains special characters
        assertThrows(ValidationException.class, () -> InputValidator.validateReservationNumber("RES-123456"));
    }
}
