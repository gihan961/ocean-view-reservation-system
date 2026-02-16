package com.oceanview.reservation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Room entity representing a hotel room available for reservation.
 * 
 * Features:
 * - Room inventory with status tracking (AVAILABLE, OCCUPIED, MAINTENANCE)
 * - Pricing information (nightly rate)
 * - Capacity and amenities tracking
 * - Audit timestamps
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Entity
@Table(name = "rooms", indexes = {
    @Index(name = "idx_room_number", columnList = "room_number", unique = true),
    @Index(name = "idx_room_type", columnList = "room_type"),
    @Index(name = "idx_room_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    /**
     * Primary key - auto-generated room ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long id;

    /**
     * Physical room number/identifier.
     * Example: "201", "301", "Suite A"
     */
    @NotBlank(message = "Room number is required")
    @Column(name = "room_number", nullable = false, unique = true, length = 10)
    private String roomNumber;

    /**
     * Room type classification.
     * Values: SINGLE, DOUBLE, SUITE, DELUXE, etc.
     */
    @NotBlank(message = "Room type is required")
    @Column(name = "room_type", nullable = false, length = 50)
    private String roomType;

    /**
     * Maximum guest capacity.
     * Typical values: 1-6 guests
     */
    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be positive")
    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    /**
     * Nightly rate in USD.
     * Example: 149.99 for standard room, 299.99 for deluxe
     */
    @NotNull(message = "Price per night is required")
    @Positive(message = "Price must be positive")
    @Column(name = "price_per_night", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    /**
     * Room description/amenities.
     * Example: "Ocean view with WiFi, Air conditioning, Mini bar"
     */
    @Column(name = "description", columnDefinition = "TEXT", length = 1000)
    private String description;

    /**
     * Room availability status.
     * Values: AVAILABLE, OCCUPIED, MAINTENANCE, RESERVED
     * Default: AVAILABLE
     */
    @Column(name = "status", nullable = false, length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'AVAILABLE'")
    private String status = "AVAILABLE";

    /**
     * Timestamp when room was created.
     * Set automatically by @PrePersist.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when room was last updated.
     * Set automatically by @PreUpdate.
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Constructor for creating a room with essential fields.
     * 
     * @param roomNumber room number/identifier
     * @param roomType type of room
     * @param capacity maximum guests
     * @param pricePerNight nightly rate
     */
    public Room(String roomNumber, String roomType, Integer capacity, BigDecimal pricePerNight) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.status = "AVAILABLE";
    }

    /**
     * Lifecycle method called before persisting (insert).
     * Sets creation and update timestamps.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = "AVAILABLE";
        }
    }

    /**
     * Lifecycle method called before updating (update).
     * Updates the modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Check if room is available for reservation.
     * 
     * @return true if status is AVAILABLE
     */
    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(this.status);
    }

    /**
     * Check if room is occupied.
     * 
     * @return true if status is OCCUPIED
     */
    public boolean isOccupied() {
        return "OCCUPIED".equalsIgnoreCase(this.status);
    }

    /**
     * Mark room as available.
     */
    public void markAvailable() {
        this.status = "AVAILABLE";
    }

    /**
     * Mark room as occupied.
     */
    public void markOccupied() {
        this.status = "OCCUPIED";
    }

    /**
     * Mark room for maintenance.
     */
    public void markMaintenance() {
        this.status = "MAINTENANCE";
    }

    /**
     * String representation of the room.
     * 
     * @return formatted string with room information
     */
    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", roomNumber='" + roomNumber + '\'' +
                ", roomType='" + roomType + '\'' +
                ", capacity=" + capacity +
                ", pricePerNight=" + pricePerNight +
                ", status='" + status + '\'' +
                '}';
    }
}
