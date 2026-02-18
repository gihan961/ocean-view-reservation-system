package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository provides Data Access Object (DAO) pattern for User entities.
 * 
 * Features:
 * - CRUD operations via JpaRepository
 * - Custom @Query methods for authentication and user lookup
 * - Constructor-based dependency injection ready
 * 
 * Custom Queries:
 * - findByEmail(email) - Find user by email for authentication
 * - findByEmailAndIsActiveTrue(email) - Find active user by email
 * - existsByEmail(email) - Check if email exists (registration validation)
 * 
 * DAO Pattern:
 * - Encapsulates all database access logic for User entity
 * - Spring Data JPA provides implementation automatically
 * - Used by AuthenticationService for login/registration
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by email address.
     * 
     * Query: SELECT u FROM User u WHERE u.email = :email
     * 
     * @param email User's email address
     * @return Optional containing user if found, empty otherwise
     */
    Optional<User> findByEmail(@Param("email") String email);

    /**
     * Find an active user by email address.
     * 
     * Query: SELECT u FROM User u WHERE u.email = :email AND u.isActive = true
     * 
     * Used for authentication to ensure user account is not deactivated.
     * 
     * @param email User's email address
     * @return Optional containing active user if found, empty otherwise
     */
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.isActive = true")
    Optional<User> findByEmailAndIsActiveTrue(@Param("email") String email);

    /**
     * Check if email already exists in the system.
     * 
     * Used during registration to validate email uniqueness.
     * 
     * @param email Email to check
     * @return true if email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Find a user by username (alias for email).
     * Provides compatibility with different naming conventions.
     * 
     * @param username User's username (email)
     * @return Optional containing user if found, empty otherwise
     */
    default Optional<User> findByUsername(String username) {
        return findByEmail(username);
    }

    /**
     * Check if username (email) already exists.
     * Provides compatibility with different naming conventions.
     * 
     * @param username Username (email) to check
     * @return true if username exists, false otherwise
     */
    default boolean existsByUsername(String username) {
        return existsByEmail(username);
    }
}
