package com.oceanview.reservation.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * ValidDateRange is a custom validation annotation for checking that checkout date is after check-in date.
 * 
 * This annotation can be applied to classes to validate date range constraints.
 * It uses ValidDateRangeValidator to perform the actual validation.
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidDateRangeValidator.class)
@Documented
public @interface ValidDateRange {

    /**
     * Error message to be returned if validation fails.
     *
     * @return error message
     */
    String message() default "Check-out date must be after check-in date";

    /**
     * Allows the specification of validation groups to which this constraint belongs.
     *
     * @return groups
     */
    Class<?>[] groups() default {};

    /**
     * Can be used by clients of the Bean Validation API to assign custom payload objects to a constraint.
     *
     * @return payload
     */
    Class<? extends Payload>[] payload() default {};
}
