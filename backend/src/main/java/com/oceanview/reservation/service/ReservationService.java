package com.oceanview.reservation.service;

import com.oceanview.reservation.dto.ReservationDTO;
import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.Room;
import com.oceanview.reservation.exception.ResourceNotFoundException;
import com.oceanview.reservation.exception.InvalidReservationException;
import com.oceanview.reservation.repository.ReservationRepository;
import com.oceanview.reservation.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    public ReservationDTO createReservation(ReservationDTO reservationDTO) {
        // Validate dates
        if (reservationDTO.getCheckInDate().isAfter(reservationDTO.getCheckOutDate())) {
            throw new InvalidReservationException("Check-in date must be before check-out date");
        }

        if (reservationDTO.getCheckInDate().isBefore(LocalDate.now())) {
            throw new InvalidReservationException("Check-in date cannot be in the past");
        }

        // Get room
        Room room = roomRepository.findById(reservationDTO.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + reservationDTO.getRoomId()));

        // Check for conflicting reservations
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                reservationDTO.getRoomId(),
                reservationDTO.getCheckInDate(),
                reservationDTO.getCheckOutDate()
        );

        if (!conflicts.isEmpty()) {
            throw new InvalidReservationException("Room is not available for the selected dates");
        }

        // Calculate total price
        long nights = ChronoUnit.DAYS.between(
                reservationDTO.getCheckInDate(),
                reservationDTO.getCheckOutDate()
        );
        java.math.BigDecimal totalPrice = room.getPricePerNight()
                .multiply(new java.math.BigDecimal(nights));

        Reservation reservation = new Reservation();
        reservation.setRoom(room);
        reservation.setGuestName(reservationDTO.getGuestName());
        reservation.setGuestEmail(reservationDTO.getGuestEmail());
        reservation.setGuestPhone(reservationDTO.getGuestPhone());
        reservation.setCheckInDate(reservationDTO.getCheckInDate());
        reservation.setCheckOutDate(reservationDTO.getCheckOutDate());
        reservation.setNumberOfGuests(reservationDTO.getNumberOfGuests());
        reservation.setStatus(Reservation.ReservationStatus.PENDING);
        reservation.setTotalPrice(totalPrice.doubleValue());
        reservation.setNotes(reservationDTO.getNotes());

        Reservation savedReservation = reservationRepository.save(reservation);
        return mapToDTO(savedReservation);
    }

    public ReservationDTO getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));
        return mapToDTO(reservation);
    }

    public List<ReservationDTO> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ReservationDTO> getReservationsByGuestEmail(String email) {
        return reservationRepository.findByGuestEmail(email)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ReservationDTO> getReservationsByStatus(String status) {
        return reservationRepository.findByStatus(status)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ReservationDTO updateReservationStatus(Long id, String status) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        try {
            reservation.setStatus(Reservation.ReservationStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new InvalidReservationException("Invalid reservation status: " + status);
        }

        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToDTO(updatedReservation);
    }

    public ReservationDTO updateReservation(Long id, ReservationDTO reservationDTO) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        reservation.setGuestName(reservationDTO.getGuestName());
        reservation.setGuestEmail(reservationDTO.getGuestEmail());
        reservation.setGuestPhone(reservationDTO.getGuestPhone());
        reservation.setNumberOfGuests(reservationDTO.getNumberOfGuests());
        reservation.setNotes(reservationDTO.getNotes());

        Reservation updatedReservation = reservationRepository.save(reservation);
        return mapToDTO(updatedReservation);
    }

    public void cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (reservation.getStatus() == Reservation.ReservationStatus.CHECKED_OUT) {
            throw new InvalidReservationException("Cannot cancel a checked-out reservation");
        }

        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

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
