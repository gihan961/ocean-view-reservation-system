package com.oceanview.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * BillingDTO for GET /api/reservations/{id}/bill endpoint.
 * 
 * Returns detailed billing information for a reservation including:
 * - Guest and room information
 * - Date range and number of nights
 * - Pricing breakdown (nightly rate, subtotal, taxes, total)
 * - Payment status
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BillingDTO {

    /**
     * Reservation ID.
     */
    private Long reservationId;

    /**
     * Guest name.
     */
    private String guestName;

    /**
     * Guest email.
     */
    private String guestEmail;

    /**
     * Room number/identifier.
     */
    private String roomNumber;

    /**
     * Room type (e.g., SINGLE, DOUBLE, SUITE).
     */
    private String roomType;

    /**
     * Check-in date.
     */
    private LocalDate checkInDate;

    /**
     * Check-out date.
     */
    private LocalDate checkOutDate;

    /**
     * Number of nights stayed or to be stayed.
     */
    private Long numberOfNights;

    /**
     * Nightly rate in USD.
     */
    private BigDecimal pricePerNight;

    /**
     * Subtotal before taxes (pricePerNight * numberOfNights).
     */
    private BigDecimal subtotal;

    /**
     * Tax amount (10% of subtotal).
     */
    private BigDecimal taxAmount;

    /**
     * Total bill amount (subtotal + taxes).
     */
    private BigDecimal totalAmount;

    /**
     * Current reservation status.
     */
    private String reservationStatus;

    /**
     * Payment status (PENDING, PAID, CANCELLED).
     */
    private String paymentStatus;

    /**
     * Additional notes or remarks.
     */
    private String notes;
}
