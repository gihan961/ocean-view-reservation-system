package com.oceanview.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ReservationResponseDTO for returning reservation data in API responses.
 * 
 * Used for: GET /api/reservations, GET /api/reservations/{id}, POST /api/reservations
 * 
 * Contains:
 * - Reservation details (ID, dates, guest info, status, price)
 * - Room information (ID, type, capacity, price per night)
 * - Audit information (created/updated timestamps)
 * 
 * Note: Password and sensitive data are never included in responses.
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationResponseDTO {

    /**
     * Reservation ID.
     */
    private Long id;

    /**
     * Associated room ID.
     */
    private Long roomId;

    /**
     * Room type (e.g., SINGLE, DOUBLE, SUITE).
     */
    private String roomType;

    /**
     * Room number/identifier.
     */
    private String roomNumber;

    /**
     * Room capacity (max guests).
     */
    private Integer roomCapacity;

    /**
     * Price per night in USD.
     */
    private java.math.BigDecimal pricePerNight;

    /**
     * Guest name.
     */
    private String guestName;

    /**
     * Guest email.
     */
    private String guestEmail;

    /**
     * Guest phone.
     */
    private String guestPhone;

    /**
     * Check-in date.
     */
    private LocalDate checkInDate;

    /**
     * Check-out date.
     */
    private LocalDate checkOutDate;

    /**
     * Number of guests.
     */
    private Integer numberOfGuests;

    /**
     * Reservation status (PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED).
     */
    private String status;

    /**
     * Total price for entire stay (calculated as pricePerNight * numberOfNights).
     */
    private Double totalPrice;

    /**
     * Guest notes about reservation.
     */
    private String notes;

    /**
     * When reservation was created.
     */
    private LocalDateTime createdAt;

    /**
     * When reservation was last updated.
     */
    private LocalDateTime updatedAt;
}
