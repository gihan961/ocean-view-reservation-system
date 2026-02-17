package com.oceanview.reservation.service;

import com.oceanview.reservation.dto.AuthRequestDTO;
import com.oceanview.reservation.dto.AuthResponseDTO;
import com.oceanview.reservation.exception.InvalidReservationException;
import com.oceanview.reservation.model.Role;
import com.oceanview.reservation.model.User;
import com.oceanview.reservation.repository.RoleRepository;
import com.oceanview.reservation.repository.UserRepository;
import com.oceanview.reservation.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;

/**
 * AuthenticationService handles user authentication and registration.
 * 
 * Features:
 * - User login with email and password validation
 * - User registration with email uniqueness check
 * - Password hashing using BCrypt
 * - JWT token generation on successful authentication
 * - Role assignment during registration (default: GUEST)
 * 
 * Singleton Pattern:
 * - @Service annotation ensures Spring creates single instance (Singleton)
 * - Spring manages lifecycle and dependency injection
 * - All beans are reused across application
 * 
 * Transactions:
 * - @Transactional ensures database consistency
 * - User registration is atomic operation
 * - Rollback on validation failures
 * 
 * Security:
 * - Passwords hashed using BCrypt (salt rounds >= 10)
 * - Never stores or returns plaintext passwords
 * - JWT tokens expire after 24 hours
 * - Email must be unique in system
 * 
 * Error Handling:
 * - InvalidReservationException for invalid credentials/emails
 * - Custom messages for different failure scenarios
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationService implements UserDetailsService {

    /**
     * UserRepository for database access (DAO pattern).
     * Injected via constructor by Spring.
     */
    private final UserRepository userRepository;

    /**
     * RoleRepository for role lookups.
     * Injected via constructor by Spring.
     */
    private final RoleRepository roleRepository;

    /**
     * JwtUtil for JWT token generation and validation.
     * Injected via constructor by Spring.
     */
    private final JwtUtil jwtUtil;

    /**
     * PasswordEncoder for password hashing and verification.
     * Spring Security provides this bean automatically (BCryptPasswordEncoder).
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * Authenticate user with email and password.
     * 
     * Process:
     * 1. Find user by email (must be active)
     * 2. Verify password using BCrypt
     * 3. Generate JWT token on success
     * 4. Return authentication response with user info and token
     * 
     * Security:
     * - Password verified using BCrypt.matches()
     * - Token includes userId, email, role, and expiration
     * - Token expires after 24 hours
     * 
     * @param authRequest Login credentials (email + password)
     * @return AuthResponseDTO with JWT token and user info on success
     * @throws InvalidReservationException if email not found or password invalid
     */
    @Transactional(readOnly = true)
    public AuthResponseDTO login(AuthRequestDTO authRequest) {
        // Validation
        if (authRequest.getEmail() == null || authRequest.getEmail().isBlank()) {
            throw new InvalidReservationException("Email is required");
        }
        if (authRequest.getPassword() == null || authRequest.getPassword().isBlank()) {
            throw new InvalidReservationException("Password is required");
        }

        // Find active user by email
        User user = userRepository.findByEmailAndIsActiveTrue(authRequest.getEmail())
                .orElseThrow(() -> new InvalidReservationException("Invalid email or password"));

        // Verify password using BCrypt
        if (!passwordEncoder.matches(authRequest.getPassword(), user.getPassword())) {
            throw new InvalidReservationException("Invalid email or password");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getId(),
                user.getRole().getName()
        );

        // Return successful authentication response
        return new AuthResponseDTO(
                token,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole().getName(),
                "Login successful"
        );
    }

    /**
     * Register new user with email and password.
     * 
     * Process:
     * 1. Validate input (email and password required)
     * 2. Check if email already exists (uniqueness)
     * 3. Hash password using BCrypt
     * 4. Assign GUEST role by default
     * 5. Create and save new user
     * 6. Generate JWT token for auto-login
     * 7. Return registration response with token
     * 
     * Validation:
     * - Email must be unique
     * - Email must be valid format
     * - Password must be 8-255 characters
     * - First name and last name required
     * 
     * @param authRequest Registration credentials (email, password, firstName, lastName)
     * @return AuthResponseDTO with JWT token for new user
     * @throws InvalidReservationException if validation fails or email exists
     */
    public AuthResponseDTO register(AuthRequestDTO authRequest) {
        // Validate registration request
        if (!authRequest.isRegistrationRequest()) {
            throw new InvalidReservationException("First name and last name are required for registration");
        }

        if (authRequest.getEmail() == null || authRequest.getEmail().isBlank()) {
            throw new InvalidReservationException("Email is required");
        }

        if (authRequest.getPassword() == null || authRequest.getPassword().length() < 8) {
            throw new InvalidReservationException("Password must be at least 8 characters");
        }

        // Check email uniqueness
        if (userRepository.existsByEmail(authRequest.getEmail())) {
            throw new InvalidReservationException("Email already exists in the system");
        }

        // Get GUEST role (default role for new users)
        Role guestRole = roleRepository.findByName("GUEST")
                .orElseThrow(() -> new InvalidReservationException("GUEST role not found in system"));

        // Hash password using BCrypt
        String hashedPassword = passwordEncoder.encode(authRequest.getPassword());

        // Create new user
        User newUser = new User();
        newUser.setFirstName(authRequest.getFirstName());
        newUser.setLastName(authRequest.getLastName());
        newUser.setEmail(authRequest.getEmail());
        newUser.setPassword(hashedPassword);
        newUser.setRole(guestRole);
        newUser.setIsActive(true);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(LocalDateTime.now());

        // Save user to database
        User savedUser = userRepository.save(newUser);

        // Generate JWT token for auto-login
        String token = jwtUtil.generateToken(
                savedUser.getEmail(),
                savedUser.getId(),
                savedUser.getRole().getName()
        );

        // Return successful registration response
        return new AuthResponseDTO(
                token,
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getRole().getName(),
                "Registration successful"
        );
    }

    /**
     * Validate JWT token.
     * 
     * @param token JWT token to validate
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    /**
     * Extract email from JWT token.
     * 
     * @param token JWT token
     * @return Email address from token claims
     */
    public String getEmailFromToken(String token) {
        return jwtUtil.getEmailFromToken(token);
    }

    /**
     * Extract user ID from JWT token.
     * 
     * @param token JWT token
     * @return User ID from token claims
     */
    public Long getUserIdFromToken(String token) {
        return jwtUtil.getUserIdFromToken(token);
    }

    /**
     * Extract role from JWT token.
     * 
     * @param token JWT token
     * @return User role from token claims
     */
    public String getRoleFromToken(String token) {
        return jwtUtil.getRoleFromToken(token);
    }

    /**
     * Load user by username (email) for Spring Security authentication.
     * Implements UserDetailsService.loadUserByUsername(String username).
     * 
     * Spring Security calls this method during authentication to load user details.
     * The returned UserDetails object contains credentials and authorities for authentication.
     * 
     * @param username User email address (used as username in authentication)
     * @return UserDetails object with authorities and credentials
     * @throws UsernameNotFoundException if user not found or inactive
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Find active user by email
        User user = userRepository.findByEmailAndIsActiveTrue(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                "User not found with email: " + username));
        
        // Create authority from user's role
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(
            "ROLE_" + user.getRole().getName().toUpperCase());
        
        // Return user details for Spring Security
        return new org.springframework.security.core.userdetails.User(
            user.getEmail(),
            user.getPassword(),
            Collections.singletonList(authority)
        );
    }
}

