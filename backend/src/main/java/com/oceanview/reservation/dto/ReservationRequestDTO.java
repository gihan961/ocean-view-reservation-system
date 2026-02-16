package com.oceanview.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

/**
 * ReservationRequestDTO for creating or updating reservations.
 * 
 * Used for: POST /api/reservations, PUT /api/reservations/{id}
 * 
 * Validation:
 * - Room ID: Required, positive
 * - Guest Name: Required, 2-100 characters
 * - Guest Email: Required, valid email format
 * - Guest Phone: Required, valid phone format
 * - Check-in/out Dates: Required, check-out after check-in
 * - Number of Guests: Required, positive, <= room capacity
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequestDTO {

    @NotNull(message = "Room ID is required")
    @Positive(message = "Room ID must be positive")
    private Long roomId;

    @NotBlank(message = "Guest name is required")
    @Size(min = 2, max = 100, message = "Guest name must be 2-100 characters")
    private String guestName;

    @NotBlank(message = "Guest email is required")
    @Email(message = "Guest email should be valid")
    private String guestEmail;

    @NotBlank(message = "Guest phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,}$", message = "Guest phone must be valid")
    private String guestPhone;

    @NotNull(message = "Check-in date is required")
    @FutureOrPresent(message = "Check-in date must be today or in future")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    @NotNull(message = "Number of guests is required")
    @Positive(message = "Number of guests must be positive")
    @Max(value = 6, message = "Number of guests cannot exceed 6")
    private Integer numberOfGuests;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    /**
     * Validate that check-out date is after check-in date.
     * 
     * @return true if valid, false otherwise
     */
    public boolean isValidDateRange() {
        return checkOutDate != null && checkOutDate.isAfter(checkInDate);
    }
}
