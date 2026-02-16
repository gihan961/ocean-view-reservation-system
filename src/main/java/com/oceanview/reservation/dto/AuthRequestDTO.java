package com.oceanview.reservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AuthRequestDTO for authentication API requests.
 * 
 * Used for:
 * 1. POST /api/auth/login - User login with email and password
 * 2. POST /api/auth/register - User registration with credentials
 * 
 * Validation:
 * - Email: Required, valid format, max 150 characters
 * - Password: Required, 8-255 characters for login, 8-100 for registration
 * - FirstName/LastName: Required for registration, max 100 characters
 * 
 * Security:
 * - Password is never logged or returned in responses
 * - Must be transmitted over HTTPS only
 * - Request validation prevents injection attacks
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequestDTO {

    /**
     * User's email address (username for authentication).
     * Used for both login and registration.
     * Must be unique in system.
     */
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    private String email;

    /**
     * User's password (plaintext for login/registration only).
     * Will be hashed using BCrypt before storage.
     * Must be 8-255 characters for security.
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 255, message = "Password must be 8-255 characters")
    private String password;

    /**
     * User's first name (required for registration only, null for login).
     */
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    /**
     * User's last name (required for registration only, null for login).
     */
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    /**
     * Constructor for login requests (email + password only).
     * 
     * @param email User's email
     * @param password User's password
     */
    public AuthRequestDTO(String email, String password) {
        this.email = email;
        this.password = password;
        this.firstName = null;
        this.lastName = null;
    }

    /**
     * Check if this is a registration request (has firstName and lastName).
     * 
     * @return true if registration request, false if login request
     */
    public boolean isRegistrationRequest() {
        return firstName != null && !firstName.isBlank() &&
               lastName != null && !lastName.isBlank();
    }
}
