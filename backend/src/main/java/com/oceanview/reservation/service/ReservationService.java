package com.oceanview.reservation.service;

import com.oceanview.reservation.dto.ReservationDTO;
import com.oceanview.reservation.dto.ReservationRequestDTO;
import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.Room;
import com.oceanview.reservation.exception.ResourceNotFoundException;
import com.oceanview.reservation.exception.InvalidReservationException;
import com.oceanview.reservation.exception.DuplicateReservationException;
import com.oceanview.reservation.repository.ReservationRepository;
import com.oceanview.reservation.repository.RoomRepository;
import com.oceanview.reservation.util.InputValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ReservationService handles business logic for reservations.
 * 
 * This service is responsible for:
 * - Creating new reservations with validation
 * - Checking room availability
 * - Preventing room double booking
 * - Managing reservation status transitions
 * - Calculating reservation pricing
 * 
 * All methods are transactional to ensure data consistency.
 * 
 * @author OceanView Dev Team
 * @version 2.0
 * @since 2026-02-16
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    /**
     * Creates a new reservation with comprehensive validation.
     *
     * Validation steps:
     * 1. Validates date range (checkout after checkin)
     * 2. Validates checkin is not in past
     * 3. Validates minimum stay (at least 1 night)
     * 4. Verifies room exists
     * 5. Checks guest count doesn't exceed room capacity
     * 6. Checks for conflicting reservations (room double booking)
     * 7. Calculates and stores total price
     *
     * @param dto the reservation request DTO with guest and date details
     * @return the created reservation as DTO
     * @throws InvalidReservationException if any validation fails
     * @throws ResourceNotFoundException if room not found
     * @throws DuplicateReservationException if room is already booked for dates
     */
    public ReservationDTO createReservation(ReservationRequestDTO dto) {
        // Validate required fields
        InputValidator.validateNotNull(dto.getRoomId(), "Room ID");
        InputValidator.validateGuestName(dto.getGuestName());
        InputValidator.validateEmail(dto.getGuestEmail());
        InputValidator.validatePhoneNumber(dto.getGuestPhone());
        InputValidator.validateNumberOfGuests(dto.getNumberOfGuests());
        InputValidator.validateNotes(dto.getNotes());

        // Validate date ranges
        InputValidator.validateNotNull(dto.getCheckInDate(), "Check-in date");
        InputValidator.validateNotNull(dto.getCheckOutDate(), "Check-out date");
        InputValidator.validateDateRange(dto.getCheckInDate(), dto.getCheckOutDate());
        InputValidator.validateCheckInDateNotInPast(dto.getCheckInDate());
        InputValidator.validateMinimumStay(dto.getCheckInDate(), dto.getCheckOutDate());
        InputValidator.validateMaximumFutureDate(dto.getCheckOutDate());

        // Verify room exists
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found with ID: " + dto.getRoomId()
                ));

        // Validate guest count against room capacity
        InputValidator.validateGuestCountAgainstCapacity(
                dto.getNumberOfGuests(),
                room.getCapacity()
        );

        // Check for conflicting reservations (room double booking prevention)
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                dto.getRoomId(),
                dto.getCheckInDate(),
                dto.getCheckOutDate()
        );

        if (!conflicts.isEmpty()) {
            throw new DuplicateReservationException(
                    "Room is already booked for the selected dates (" +
                    dto.getCheckInDate() + " to " + dto.getCheckOutDate() + ")"
            );
        }

        // Calculate total price
        long nights = ChronoUnit.DAYS.between(dto.getCheckInDate(), dto.getCheckOutDate());
        java.math.BigDecimal totalPrice = room.getPricePerNight()
                .multiply(new java.math.BigDecimal(nights));

        // Create and save reservation
        Reservation reservation = new Reservation();
        reservation.setRoom(room);
        reservation.setGuestName(dto.getGuestName());
        reservation.setGuestEmail(dto.getGuestEmail());
        reservation.setGuestPhone(dto.getGuestPhone());
        reservation.setCheckInDate(dto.getCheckInDate());
        reservation.setCheckOutDate(dto.getCheckOutDate());
        reservation.setNumberOfGuests(dto.getNumberOfGuests());
        reservation.setStatus(Reservation.ReservationStatus.PENDING);
        reservation.setTotalPrice(totalPrice.doubleValue());
        reservation.setNotes(dto.getNotes());

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToDTO(savedReservation);
    }

    /**
     * Retrieves a reservation by ID.
     *
     * @param id the reservation ID
     * @return the reservation as DTO
     * @throws ResourceNotFoundException if reservation not found
     */
    public ReservationDTO getReservationById(Long id) {
        InputValidator.validatePositive(id, "Reservation ID");

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with ID: " + id
                ));
        return mapToDTO(reservation);
    }

    /**
     * Retrieves all reservations.
     *
     * @return list of all reservations as DTOs
     */
    public List<ReservationDTO> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves reservations by guest email.
     *
     * @param email the guest email
     * @return list of reservations for the guest
     */
    public List<ReservationDTO> getReservationsByGuestEmail(String email) {
        InputValidator.validateEmail(email);

        return reservationRepository.findByGuestEmail(email)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves reservations by status.
     *
     * @param status the reservation status
     * @return list of reservations with the specified status
     */
    public List<ReservationDTO> getReservationsByStatus(String status) {
        InputValidator.validateRequired(status, "Status");

        return reservationRepository.findByStatus(status)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Updates reservation status with validation.
     *
     * @param id     the reservation ID
     * @param status the new status
     * @return the updated reservation as DTO
     * @throws ResourceNotFoundException if reservation not found
     * @throws InvalidReservationException if status is invalid
     */
    public ReservationDTO updateReservationStatus(Long id, String status) {
        InputValidator.validatePositive(id, "Reservation ID");
        InputValidator.validateRequired(status, "Status");

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with ID: " + id
                ));

        try {
            reservation.setStatus(Reservation.ReservationStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new InvalidReservationException(
                    "Invalid reservation status: " + status + 
                    ". Valid statuses are: PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED"
            );
        }

        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToDTO(updatedReservation);
    }

    /**
     * Updates reservation details.
     *
     * @param id  the reservation ID
     * @param dto the updated reservation details
     * @return the updated reservation as DTO
     * @throws ResourceNotFoundException if reservation not found
     */
    public ReservationDTO updateReservation(Long id, ReservationRequestDTO dto) {
        InputValidator.validatePositive(id, "Reservation ID");

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with ID: " + id
                ));

        // Validate updated fields
        InputValidator.validateGuestName(dto.getGuestName());
        InputValidator.validateEmail(dto.getGuestEmail());
        InputValidator.validatePhoneNumber(dto.getGuestPhone());
        InputValidator.validateNumberOfGuests(dto.getNumberOfGuests());
        InputValidator.validateNotes(dto.getNotes());

        reservation.setGuestName(dto.getGuestName());
        reservation.setGuestEmail(dto.getGuestEmail());
        reservation.setGuestPhone(dto.getGuestPhone());
        reservation.setNumberOfGuests(dto.getNumberOfGuests());
        reservation.setNotes(dto.getNotes());

        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToDTO(updatedReservation);
    }

    /**
     * Cancels a reservation (soft delete).
     *
     * @param id the reservation ID
     * @throws ResourceNotFoundException if reservation not found
     * @throws InvalidReservationException if reservation is already checked out
     */
    public void cancelReservation(Long id) {
        InputValidator.validatePositive(id, "Reservation ID");

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with ID: " + id
                ));

        if (reservation.getStatus() == Reservation.ReservationStatus.CHECKED_OUT) {
            throw new InvalidReservationException(
                    "Cannot cancel a checked-out reservation"
            );
        }

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    /**
     * Maps a Reservation entity to ReservationDTO.
     *
     * @param reservation the reservation entity
     * @return the mapped DTO
     */
    private ReservationDTO mapToDTO(Reservation reservation) {
        return new ReservationDTO(
                reservation.getId(),
                reservation.getRoom().getId(),
                reservation.getGuestName(),
                reservation.getGuestEmail(),
                reservation.getGuestPhone(),
                reservation.getCheckInDate(),
                reservation.getCheckOutDate(),
                reservation.getNumberOfGuests(),
                reservation.getStatus().toString(),
                reservation.getTotalPrice(),
                reservation.getNotes()
        );
    }
}

