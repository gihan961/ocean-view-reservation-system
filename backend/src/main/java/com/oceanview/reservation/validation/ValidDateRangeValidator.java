package com.oceanview.reservation.validation;

import com.oceanview.reservation.dto.ReservationRequestDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * ValidDateRangeValidator validates that check-out date is after check-in date.
 * 
 * This validator is used by the @ValidDateRange annotation to ensure that
 * reservation date ranges are valid (check-out after check-in).
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
public class ValidDateRangeValidator implements ConstraintValidator<ValidDateRange, ReservationRequestDTO> {

    /**
     * Initializes the validator. No initialization is needed for this validator.
     *
     * @param constraintAnnotation the annotation instance for a given constraint declaration
     */
    @Override
    public void initialize(ValidDateRange constraintAnnotation) {
        // No initialization needed
    }

    /**
     * Validates that check-out date is after check-in date.
     *
     * @param value   the ReservationRequestDTO to validate
     * @param context context in which the constraint is evaluated
     * @return true if check-in date is before check-out date, false otherwise
     */
    @Override
    public boolean isValid(ReservationRequestDTO value, ConstraintValidatorContext context) {
        if (value == null || value.getCheckInDate() == null || value.getCheckOutDate() == null) {
            // Let other validators handle null checks
            return true;
        }

        return value.getCheckOutDate().isAfter(value.getCheckInDate());
    }
}
