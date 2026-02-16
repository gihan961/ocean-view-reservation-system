package com.oceanview.reservation.controller;

import com.oceanview.reservation.dto.BillingDTO;
import com.oceanview.reservation.dto.ReservationRequestDTO;
import com.oceanview.reservation.dto.ReservationResponseDTO;
import com.oceanview.reservation.exception.InvalidReservationException;
import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.Room;
import com.oceanview.reservation.repository.ReservationRepository;
import com.oceanview.reservation.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ReservationController handles reservation REST API endpoints.
 * 
 * Endpoints:
 * - POST /api/reservations - Create new reservation
 * - GET /api/reservations - Get all reservations
 * - GET /api/reservations/{id} - Get reservation by ID
 * - DELETE /api/reservations/{id} - Cancel reservation
 * - GET /api/reservations/{id}/bill - Get billing for reservation
 * 
 * MVC Pattern (Controller Role):
 * - Receives HTTP requests
 * - Validates request DTOs
 * - Delegates business logic to repositories/services
 * - Returns structured JSON responses with proper HTTP status codes
 * 
 * DTO Pattern:
 * - ReservationRequestDTO: Input validation and data transfer
 * - ReservationResponseDTO: API response structure
 * - BillingDTO: Billing calculation and display
 * 
 * Error Handling:
 * - 400 Bad Request: Validation failure
 * - 404 Not Found: Reservation or room not found
 * - 409 Conflict: Room not available for dates
 * - 500 Internal Server Error: Server error
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8080", maxAge = 3600)
public class ReservationController {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    /**
     * Create new reservation.
     * 
     * Endpoint: POST /api/reservations
     * HTTP Status: 201 Created on success, 400/409 on error
     * 
     * @param requestDTO Reservation request data
     * @param bindingResult Validation results
     * @return ResponseEntity with created reservation
     */
    @PostMapping
    public ResponseEntity<ReservationResponseDTO> createReservation(
            @Valid @RequestBody ReservationRequestDTO requestDTO,
            BindingResult bindingResult) {

        // Validate input
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getFieldError() != null
                    ? bindingResult.getFieldError().getDefaultMessage()
                    : "Validation failed";
            throw new InvalidReservationException(errorMessage);
        }

        // Validate date range
        if (!requestDTO.isValidDateRange()) {
            throw new InvalidReservationException("Check-out date must be after check-in date");
        }

        try {
            // Get room
            Room room = roomRepository.findById(requestDTO.getRoomId())
                    .orElseThrow(() -> new InvalidReservationException("Room not found"));

            // Check availability
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    requestDTO.getRoomId(),
                    requestDTO.getCheckInDate(),
                    requestDTO.getCheckOutDate()
            );

            if (!conflicts.isEmpty()) {
                throw new InvalidReservationException("Room is not available for selected dates");
            }

            // Create reservation
            Reservation reservation = new Reservation();
            reservation.setRoom(room);
            reservation.setGuestName(requestDTO.getGuestName());
            reservation.setGuestEmail(requestDTO.getGuestEmail());
            reservation.setGuestPhone(requestDTO.getGuestPhone());
            reservation.setCheckInDate(requestDTO.getCheckInDate());
            reservation.setCheckOutDate(requestDTO.getCheckOutDate());
            reservation.setNumberOfGuests(requestDTO.getNumberOfGuests());
            reservation.setStatus(Reservation.ReservationStatus.PENDING);
            reservation.setNotes(requestDTO.getNotes());

            // Calculate total price
            long nights = ChronoUnit.DAYS.between(
                    requestDTO.getCheckInDate(),
                    requestDTO.getCheckOutDate()
            );
            BigDecimal totalPrice = room.getPricePerNight()
                    .multiply(new BigDecimal(nights));
            reservation.setTotalPrice(totalPrice.doubleValue());

            // Set audit timestamps
            reservation.setCreatedAt(LocalDateTime.now());
            reservation.setUpdatedAt(LocalDateTime.now());

            // Save reservation
            Reservation savedReservation = reservationRepository.save(reservation);

            // Return response
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(mapToResponseDTO(savedReservation));

        } catch (InvalidReservationException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidReservationException("Failed to create reservation: " + e.getMessage());
        }
    }

    /**
     * Get all reservations.
     * 
     * Endpoint: GET /api/reservations
     * HTTP Status: 200 OK
     * 
     * @return ResponseEntity with list of reservations
     */
    @GetMapping
    public ResponseEntity<List<ReservationResponseDTO>> getAllReservations() {
        try {
            List<Reservation> reservations = reservationRepository.findAll();
            List<ReservationResponseDTO> responses = reservations.stream()
                    .map(this::mapToResponseDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            throw new InvalidReservationException("Failed to fetch reservations: " + e.getMessage());
        }
    }

    /**
     * Get reservation by ID.
     * 
     * Endpoint: GET /api/reservations/{id}
     * HTTP Status: 200 OK on success, 404 Not Found if not exists
     * 
     * @param id Reservation ID
     * @return ResponseEntity with reservation details
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> getReservationById(@PathVariable Long id) {
        try {
            Reservation reservation = reservationRepository.findById(id)
                    .orElseThrow(() -> new InvalidReservationException("Reservation not found with ID: " + id));
            return ResponseEntity.ok(mapToResponseDTO(reservation));
        } catch (InvalidReservationException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidReservationException("Failed to fetch reservation: " + e.getMessage());
        }
    }

    /**
     * Delete/Cancel reservation.
     * 
     * Endpoint: DELETE /api/reservations/{id}
     * HTTP Status: 204 No Content on success, 404 Not Found if not exists
     * 
     * Note: Performs soft delete (marks as CANCELLED)
     * 
     * @param id Reservation ID
     * @return ResponseEntity with no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        try {
            Reservation reservation = reservationRepository.findById(id)
                    .orElseThrow(() -> new InvalidReservationException("Reservation not found with ID: " + id));

            // Cancel instead of delete (soft delete pattern)
            reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
            reservation.setUpdatedAt(LocalDateTime.now());
            reservationRepository.save(reservation);

            return ResponseEntity.noContent().build();
        } catch (InvalidReservationException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidReservationException("Failed to delete reservation: " + e.getMessage());
        }
    }

    /**
     * Get billing information for reservation.
     * 
     * Endpoint: GET /api/reservations/{id}/bill
     * HTTP Status: 200 OK on success, 404 Not Found if not exists
     * 
     * @param id Reservation ID
     * @return ResponseEntity with billing information
     */
    @GetMapping("/{id}/bill")
    public ResponseEntity<BillingDTO> getBillingForReservation(@PathVariable Long id) {
        try {
            Reservation reservation = reservationRepository.findById(id)
                    .orElseThrow(() -> new InvalidReservationException("Reservation not found with ID: " + id));

            // Calculate billing information
            long numberOfNights = ChronoUnit.DAYS.between(
                    reservation.getCheckInDate(),
                    reservation.getCheckOutDate()
            );

            BigDecimal pricePerNight = reservation.getRoom().getPricePerNight();
            BigDecimal subtotal = pricePerNight.multiply(new BigDecimal(numberOfNights));
            BigDecimal taxAmount = subtotal.multiply(new BigDecimal("0.10")); // 10% tax
            BigDecimal totalAmount = subtotal.add(taxAmount);

            // Build billing DTO
            BillingDTO billingDTO = BillingDTO.builder()
                    .reservationId(reservation.getId())
                    .guestName(reservation.getGuestName())
                    .guestEmail(reservation.getGuestEmail())
                    .roomNumber(reservation.getRoom().getRoomNumber())
                    .roomType(reservation.getRoom().getRoomType())
                    .checkInDate(reservation.getCheckInDate())
                    .checkOutDate(reservation.getCheckOutDate())
                    .numberOfNights(numberOfNights)
                    .pricePerNight(pricePerNight)
                    .subtotal(subtotal)
                    .taxAmount(taxAmount)
                    .totalAmount(totalAmount)
                    .reservationStatus(reservation.getStatus().toString())
                    .paymentStatus("PENDING")
                    .notes(reservation.getNotes())
                    .build();

            return ResponseEntity.ok(billingDTO);

        } catch (InvalidReservationException e) {
            throw e;
        } catch (Exception e) {
            throw new InvalidReservationException("Failed to fetch billing: " + e.getMessage());
        }
    }

    /**
     * Map Reservation entity to ReservationResponseDTO.
     */
    private ReservationResponseDTO mapToResponseDTO(Reservation reservation) {
        return ReservationResponseDTO.builder()
                .id(reservation.getId())
                .roomId(reservation.getRoom().getId())
                .roomType(reservation.getRoom().getRoomType())
                .roomNumber(reservation.getRoom().getRoomNumber())
                .roomCapacity(reservation.getRoom().getCapacity())
                .pricePerNight(reservation.getRoom().getPricePerNight())
                .guestName(reservation.getGuestName())
                .guestEmail(reservation.getGuestEmail())
                .guestPhone(reservation.getGuestPhone())
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .numberOfGuests(reservation.getNumberOfGuests())
                .status(reservation.getStatus().toString())
                .totalPrice(reservation.getTotalPrice())
                .notes(reservation.getNotes())
                .createdAt(reservation.getCreatedAt())
                .updatedAt(reservation.getUpdatedAt())
                .build();
    }
}
