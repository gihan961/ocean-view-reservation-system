package com.oceanview.reservation.controller;

import com.oceanview.reservation.dto.AuthRequestDTO;
import com.oceanview.reservation.dto.AuthResponseDTO;
import com.oceanview.reservation.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * AuthenticationController handles authentication REST API endpoints.
 * 
 * Endpoints:
 * - POST /api/auth/login - User login with email and password
 * - POST /api/auth/register - User registration with credentials
 * 
 * MVC Pattern (Controller Role):
 * - Receives HTTP requests from clients
 * - Delegates business logic to AuthenticationService
 * - Returns structured JSON responses with appropriate HTTP status codes
 * - Validates request DTOs
 * - Maps entities to DTOs
 * 
 * DTO Pattern:
 * - AuthRequestDTO: Input validation and data transfer
 * - AuthResponseDTO: Structured response with token and user info
 * - Prevents exposing internal entity structure
 * 
 * Factory Pattern:
 * - AuthenticationService creates User objects during registration
 * - AuthenticationService generates JWT tokens
 * 
 * Error Handling:
 * - Returns 400 Bad Request for invalid input
 * - Returns 409 Conflict for duplicate email
 * - Returns 500 Internal Server Error for unexpected errors
 * - Error messages are user-friendly
 * 
 * HTTP Status Codes:
 * - 200 OK: Successful login or registration
 * - 400 Bad Request: Validation failure, invalid credentials
 * - 409 Conflict: Email already exists
 * - 500 Internal Server Error: Server error
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8080", maxAge = 3600)
public class AuthenticationController {

    /**
     * AuthenticationService for handling login and registration.
     * Injected via constructor (Singleton pattern - Spring manages).
     */
    private final AuthenticationService authenticationService;

    /**
     * Login endpoint - authenticate user with email and password.
     * 
     * Endpoint: POST /api/auth/login
     * 
     * Request Body:
     * {
     *   "email": "user@example.com",
     *   "password": "password123"
     * }
     * 
     * Response (Success - 200 OK):
     * {
     *   "token": "eyJhbGciOiJIUzUxMiJ9...",
     *   "userId": 1,
     *   "email": "user@example.com",
     *   "firstName": "John",
     *   "lastName": "Doe",
     *   "role": "GUEST",
     *   "message": "Login successful",
     *   "success": true
     * }
     * 
     * Response (Invalid Credentials - 400 Bad Request):
     * {
     *   "message": "Invalid email or password",
     *   "success": false
     * }
     * 
     * Process:
     * 1. Validate request DTO (@Valid annotation)
     * 2. Call AuthenticationService.login()
     * 3. Generate JWT token on success
     * 4. Return response with token and user info
     * 
     * Security:
     * - Password is not returned in response
     * - Token should be stored securely by client
     * - Token must be sent in Authorization header for protected endpoints
     * - HTTPS only in production
     * 
     * @param authRequest Login credentials
     * @param bindingResult Validation results
     * @return ResponseEntity with AuthResponseDTO and JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody AuthRequestDTO authRequest,
            BindingResult bindingResult) {

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getFieldError() != null
                    ? bindingResult.getFieldError().getDefaultMessage()
                    : "Validation failed";
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponseDTO(errorMessage, false));
        }

        try {
            // Call service to authenticate user
            AuthResponseDTO response = authenticationService.login(authRequest);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // Invalid credentials
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponseDTO(e.getMessage(), false));
        } catch (Exception e) {
            // Unexpected error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponseDTO("Login failed: " + e.getMessage(), false));
        }
    }

    /**
     * Register endpoint - create new user account.
     * 
     * Endpoint: POST /api/auth/register
     * 
     * Request Body:
     * {
     *   "email": "newuser@example.com",
     *   "password": "securePassword123",
     *   "firstName": "Jane",
     *   "lastName": "Smith"
     * }
     * 
     * Response (Success - 200 OK):
     * {
     *   "token": "eyJhbGciOiJIUzUxMiJ9...",
     *   "userId": 2,
     *   "email": "newuser@example.com",
     *   "firstName": "Jane",
     *   "lastName": "Smith",
     *   "role": "GUEST",
     *   "message": "Registration successful",
     *   "success": true
     * }
     * 
     * Response (Email Exists - 409 Conflict):
     * {
     *   "message": "Email already exists in the system",
     *   "success": false
     * }
     * 
     * Response (Validation Failed - 400 Bad Request):
     * {
     *   "message": "Password must be at least 8 characters",
     *   "success": false
     * }
     * 
     * Process:
     * 1. Validate request DTO (@Valid annotation)
     * 2. Check email uniqueness
     * 3. Hash password using BCrypt
     * 4. Assign GUEST role
     * 5. Create and save user
     * 6. Generate JWT token for auto-login
     * 7. Return response with token and user info
     * 
     * Validation Rules:
     * - Email: Required, valid format, max 150 characters, unique
     * - Password: Required, 8-255 characters
     * - FirstName: Required, max 100 characters
     * - LastName: Required, max 100 characters
     * 
     * Security:
     * - Password is hashed using BCrypt (not plaintext)
     * - Email must be unique in system
     * - New users get GUEST role by default
     * - Token expires after 24 hours
     * 
     * @param authRequest Registration credentials
     * @param bindingResult Validation results
     * @return ResponseEntity with AuthResponseDTO and JWT token
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(
            @Valid @RequestBody AuthRequestDTO authRequest,
            BindingResult bindingResult) {

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getFieldError() != null
                    ? bindingResult.getFieldError().getDefaultMessage()
                    : "Validation failed";
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponseDTO(errorMessage, false));
        }

        try {
            // Call service to register new user
            AuthResponseDTO response = authenticationService.register(authRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            // Check if it's email already exists error
            if (e.getMessage().contains("Email already exists")) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new AuthResponseDTO(e.getMessage(), false));
            }
            // Validation error
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponseDTO(e.getMessage(), false));
        } catch (Exception e) {
            // Unexpected error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthResponseDTO("Registration failed: " + e.getMessage(), false));
        }
    }

    /**
     * Health check endpoint for testing API availability.
     * 
     * Endpoint: GET /api/auth/health
     * 
     * Response (200 OK):
     * {
     *   "status": "OK",
     *   "message": "Authentication API is running"
     * }
     * 
     * @return ResponseEntity with health status
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Authentication API is running");
    }
}
