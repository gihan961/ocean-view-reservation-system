package com.oceanview.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AuthResponseDTO for authentication API responses.
 * 
 * Returned by:
 * 1. POST /api/auth/login - Successful login response
 * 2. POST /api/auth/register - Successful registration response
 * 
 * Contains:
 * - JWT token for subsequent authenticated requests
 * - User information (id, email, firstName, lastName, role)
 * - Authentication success status
 * - Message for client display
 * 
 * Security:
 * - Token should be stored securely by client (preferably in HttpOnly cookie)
 * - Token should be included in Authorization header for protected endpoints
 * - Token expiration: 24 hours (configurable in application.yml)
 * 
 * HTTP Status Codes:
 * - 200 OK: Successfully logged in or registered
 * - 400 Bad Request: Invalid credentials or validation failed
 * - 409 Conflict: Email already exists (registration only)
 * - 500 Internal Server Error: Server error during authentication
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {

    /**
     * JWT token for authenticating subsequent requests.
     * Must be included in Authorization header as "Bearer {token}".
     */
    private String token;

    /**
     * User ID from the database.
     */
    private Long userId;

    /**
     * User's email address.
     */
    private String email;

    /**
     * User's first name.
     */
    private String firstName;

    /**
     * User's last name.
     */
    private String lastName;

    /**
     * User's role (ADMIN, STAFF, GUEST).
     */
    private String role;

    /**
     * Success message for the client.
     * Examples: "Login successful", "Registration successful"
     */
    private String message;

    /**
     * Authentication success flag.
     */
    private Boolean success;

    /**
     * Constructor for successful authentication response.
     * 
     * @param token JWT token
     * @param userId User ID
     * @param email User email
     * @param firstName User first name
     * @param lastName User last name
     * @param role User role
     * @param message Success message
     */
    public AuthResponseDTO(String token, Long userId, String email, String firstName, 
                           String lastName, String role, String message) {
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.message = message;
        this.success = true;
    }

    /**
     * Constructor for unsuccessful response.
     * 
     * @param message Error message
     * @param success false
     */
    public AuthResponseDTO(String message, Boolean success) {
        this.message = message;
        this.success = success;
        this.token = null;
        this.userId = null;
        this.email = null;
        this.firstName = null;
        this.lastName = null;
        this.role = null;
    }
}
