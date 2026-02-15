-- =====================================================
-- Ocean View Reservation System - Database Schema
-- =====================================================
-- Version: 2.0.0
-- Date: February 15, 2026
-- Database: oceanview_db
-- Normalized Design with Relationships
-- =====================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS oceanview_db;
USE oceanview_db;

-- =====================================================
-- 1. ROLES TABLE - User role management
-- =====================================================
CREATE TABLE roles (
    role_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_role_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- 2. USERS TABLE - User accounts and authentication
-- =====================================================
CREATE TABLE users (
    user_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    address VARCHAR(255),
    city VARCHAR(100),
    state_province VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    role_id INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_roles FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE RESTRICT,
    INDEX idx_email (email),
    INDEX idx_user_role (role_id),
    INDEX idx_active_users (is_active),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- 3. ROOMS TABLE - Hotel room inventory
-- =====================================================
CREATE TABLE rooms (
    room_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(10) NOT NULL UNIQUE,
    room_type ENUM('SINGLE', 'DOUBLE', 'SUITE', 'DELUXE', 'PENTHOUSE') NOT NULL,
    floor_number INT NOT NULL,
    capacity INT NOT NULL DEFAULT 2,
    price_per_night DECIMAL(10, 2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    description TEXT,
    amenities TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_room_number (room_number),
    INDEX idx_room_type (room_type),
    INDEX idx_availability (is_available),
    INDEX idx_floor (floor_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- 4. RESERVATIONS TABLE - Booking information
-- =====================================================
CREATE TABLE reservations (
    reservation_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    reservation_number VARCHAR(50) NOT NULL UNIQUE,
    user_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    number_of_guests INT NOT NULL,
    special_requests TEXT,
    reservation_status ENUM('PENDING', 'CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED') DEFAULT 'PENDING',
    total_price DECIMAL(10, 2),
    payment_status ENUM('UNPAID', 'PARTIAL', 'PAID', 'REFUNDED') DEFAULT 'UNPAID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_reservations_users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_reservations_rooms FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE RESTRICT,
    CONSTRAINT chk_dates CHECK (check_out_date > check_in_date),
    CONSTRAINT chk_guests CHECK (number_of_guests > 0),
    INDEX idx_reservation_number (reservation_number),
    INDEX idx_user_id (user_id),
    INDEX idx_room_id (room_id),
    INDEX idx_check_in (check_in_date),
    INDEX idx_check_out (check_out_date),
    INDEX idx_status (reservation_status),
    INDEX idx_payment_status (payment_status),
    INDEX idx_created_at (created_at),
    INDEX idx_user_checkin (user_id, check_in_date),
    INDEX idx_room_dates (room_id, check_in_date, check_out_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- 5. ROOM_RATINGS TABLE - Guest feedback (Optional)
-- =====================================================
CREATE TABLE room_ratings (
    rating_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL,
    user_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ratings_reservations FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE,
    CONSTRAINT fk_ratings_users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_reservation_rating (reservation_id),
    INDEX idx_user_rating (user_id),
    INDEX idx_rating_value (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- INSERT INITIAL DATA - ROLES
-- =====================================================
INSERT INTO roles (role_name, description) VALUES
('ADMIN', 'Administrator - Full system access'),
('STAFF', 'Hotel staff - Reservation and room management'),
('GUEST', 'Regular guest - Booking access');

-- =====================================================
-- INSERT INITIAL DATA - USERS
-- =====================================================
-- Password: admin123 (hashed - in real app use bcrypt)
INSERT INTO users (email, password_hash, first_name, last_name, phone_number, address, city, state_province, postal_code, country, role_id, is_active) VALUES
('admin@oceanview.com', '$2a$10$dXJ3SW6G7P50eS3Bxq0he.dExAqrEKX3XEqkXPlyDjmG.lNQjHDAC', 'Admin', 'User', '+1-555-0100', '123 Main St', 'Miami', 'FL', '33101', 'USA', 1, TRUE),
('staff@oceanview.com', '$2a$10$dXJ3SW6G7P50eS3Bxq0he.dExAqrEKX3XEqkXPlyDjmG.lNQjHDAC', 'Staff', 'Member', '+1-555-0101', '456 Oak Ave', 'Miami', 'FL', '33102', 'USA', 2, TRUE),
('john.doe@example.com', '$2a$10$dXJ3SW6G7P50eS3Bxq0he.dExAqrEKX3XEqkXPlyDjmG.lNQjHDAC', 'John', 'Doe', '+1-555-0200', '789 Pine Rd', 'New York', 'NY', '10001', 'USA', 3, TRUE),
('jane.smith@example.com', '$2a$10$dXJ3SW6G7P50eS3Bxq0he.dExAqrEKX3XEqkXPlyDjmG.lNQjHDAC', 'Jane', 'Smith', '+1-555-0201', '321 Elm St', 'Los Angeles', 'CA', '90001', 'USA', 3, TRUE);

-- =====================================================
-- INSERT INITIAL DATA - ROOMS
-- =====================================================
INSERT INTO rooms (room_number, room_type, floor_number, capacity, price_per_night, is_available, description, amenities) VALUES
('101', 'SINGLE', 1, 1, 99.99, TRUE, 'Standard single room with ocean view', 'WiFi, AC, TV, Private Bathroom'),
('102', 'SINGLE', 1, 1, 99.99, TRUE, 'Standard single room', 'WiFi, AC, TV, Private Bathroom'),
('201', 'DOUBLE', 2, 2, 149.99, TRUE, 'Comfortable double room with balcony', 'WiFi, AC, TV, Minibar, Balcony'),
('202', 'DOUBLE', 2, 2, 149.99, TRUE, 'Double room with city view', 'WiFi, AC, TV, Minibar, City View'),
('301', 'SUITE', 3, 4, 249.99, TRUE, 'Spacious suite with living area', 'WiFi, AC, TV, Kitchenette, Living Room, Safe'),
('302', 'SUITE', 3, 4, 249.99, TRUE, 'Luxury suite with premium amenities', 'WiFi, AC, TV, Kitchenette, Living Room, Safe'),
('401', 'DELUXE', 4, 2, 199.99, TRUE, 'Deluxe room with premium furnishings', 'WiFi, AC, Premium TV, Minibar, Jacuzzi'),
('402', 'DELUXE', 4, 2, 199.99, TRUE, 'Deluxe room with ocean view', 'WiFi, AC, Premium TV, Minibar, Balcony'),
('501', 'PENTHOUSE', 5, 6, 499.99, TRUE, 'Luxurious penthouse with panoramic views', 'WiFi, AC, Smart TV, Full Kitchen, Jacuzzi, Terrace'),
('502', 'PENTHOUSE', 5, 6, 499.99, TRUE, 'Premium penthouse suite', 'WiFi, AC, Smart TV, Full Kitchen, Jacuzzi, Terrace');

-- =====================================================
-- INSERT INITIAL DATA - RESERVATIONS (Sample Data)
-- =====================================================
-- Note: Check-in dates are for demonstration purposes
INSERT INTO reservations (reservation_number, user_id, room_id, check_in_date, check_out_date, number_of_guests, special_requests, reservation_status, total_price, payment_status) VALUES
('RES-2026-0001', 3, 1, '2026-02-20', '2026-02-23', 1, 'Late check-in requested', 'CONFIRMED', 299.97, 'PAID'),
('RES-2026-0002', 4, 3, '2026-02-25', '2026-02-28', 2, 'Honeymoon suite requested', 'CONFIRMED', 449.97, 'PAID'),
('RES-2026-0003', 3, 5, '2026-03-05', '2026-03-08', 4, 'Business conference attendee', 'PENDING', 749.97, 'UNPAID');

-- =====================================================
-- CREATE INDEXES FOR PERFORMANCE
-- =====================================================
-- Composite index for finding available rooms for date range
CREATE INDEX idx_room_availability_dates ON rooms (is_available, room_id);

-- Composite index for reservations by user and date range
CREATE INDEX idx_reservations_user_dates ON reservations (user_id, check_in_date, reservation_status);

-- Index for overlapping reservation queries
CREATE INDEX idx_reservations_room_range ON reservations (room_id, check_in_date, check_out_date);

-- =====================================================
-- DATABASE VIEWS (Optional - for common queries)
-- =====================================================

-- View: Available rooms
CREATE OR REPLACE VIEW available_rooms AS
SELECT 
    r.room_id,
    r.room_number,
    r.room_type,
    r.capacity,
    r.price_per_night,
    r.floor_number
FROM rooms r
WHERE r.is_available = TRUE
ORDER BY r.floor_number, r.room_number;

-- View: Guest reservations
CREATE OR REPLACE VIEW guest_reservations AS
SELECT 
    res.reservation_id,
    res.reservation_number,
    u.first_name,
    u.last_name,
    u.email,
    r.room_number,
    r.room_type,
    res.check_in_date,
    res.check_out_date,
    res.reservation_status,
    res.payment_status,
    res.total_price
FROM reservations res
JOIN users u ON res.user_id = u.user_id
JOIN rooms r ON res.room_id = r.room_id
ORDER BY res.created_at DESC;

-- View: Room occupancy
CREATE OR REPLACE VIEW room_occupancy AS
SELECT 
    r.room_id,
    r.room_number,
    r.room_type,
    r.capacity,
    r.price_per_night,
    COUNT(DISTINCT res.reservation_id) as total_reservations,
    SUM(DATEDIFF(res.check_out_date, res.check_in_date)) as total_nights_booked
FROM rooms r
LEFT JOIN reservations res ON r.room_id = res.room_id 
    AND res.reservation_status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT')
GROUP BY r.room_id
ORDER BY r.room_number;

-- =====================================================
-- STORED PROCEDURES (Optional - for common operations)
-- =====================================================

-- Procedure: Check room availability
DELIMITER //
CREATE PROCEDURE check_room_availability(
    IN p_check_in_date DATE,
    IN p_check_out_date DATE,
    IN p_room_type VARCHAR(50)
)
BEGIN
    SELECT 
        r.room_id,
        r.room_number,
        r.room_type,
        r.capacity,
        r.price_per_night,
        r.is_available
    FROM rooms r
    WHERE r.room_type = p_room_type
        AND r.is_available = TRUE
        AND r.room_id NOT IN (
            SELECT room_id FROM reservations
            WHERE (check_in_date < p_check_out_date AND check_out_date > p_check_in_date)
                AND reservation_status IN ('CONFIRMED', 'CHECKED_IN')
        )
    ORDER BY r.price_per_night;
END //
DELIMITER ;

-- =====================================================
-- FINAL VALIDATION
-- =====================================================
-- Show all tables created
SHOW TABLES;

-- Show database statistics
SELECT 
    'Roles' as table_name, COUNT(*) as record_count FROM roles
UNION ALL
SELECT 'Users', COUNT(*) FROM users
UNION ALL
SELECT 'Rooms', COUNT(*) FROM rooms
UNION ALL
SELECT 'Reservations', COUNT(*) FROM reservations
UNION ALL
SELECT 'Room Ratings', COUNT(*) FROM room_ratings;
