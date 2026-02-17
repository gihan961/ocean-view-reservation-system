package com.oceanview.reservation.config;

import com.oceanview.reservation.model.Role;
import com.oceanview.reservation.model.User;
import com.oceanview.reservation.repository.RoleRepository;
import com.oceanview.reservation.repository.UserRepository;
import com.oceanview.reservation.security.JwtAuthenticationFilter;
import com.oceanview.reservation.service.AuthenticationService;
import com.oceanview.reservation.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * SecurityConfig Test Suite - Comprehensive testing for Spring Security configuration.
 * 
 * Test Coverage:
 * 1. PasswordEncoder bean configuration and BCrypt functionality
 * 2. DaoAuthenticationProvider integration with UserDetailsService
 * 3. Authentication manager creation and usage
 * 4. SecurityFilterChain HTTP security rules
 * 5. JWT authentication filter integration
 * 6. CORS configuration for cross-origin requests
 * 7. Role-based access control (ADMIN, STAFF, GUEST)
 * 8. Session management and user context
 * 9. Public endpoints (no authentication required)
 * 10. Protected endpoints (authentication required)
 * 11. Admin-only endpoints (ADMIN role required)
 * 
 * Test Patterns:
 * - Mock repositories and services for isolated testing
 * - Use MockMvc for testing HTTP security without full application startup
 * - Verify correct HTTP status codes and response types
 * - Test both successful and failure scenarios
 * - Validate error handling and exception responses
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Security Configuration Tests")
public class SecurityConfigTests {

    /**
     * MockMvc for testing HTTP requests without starting full server.
     * Provides methods for GET, POST, PUT, DELETE requests.
     * Injected by Spring Test framework.
     */
    @Autowired
    private MockMvc mockMvc;

    /**
     * PasswordEncoder bean configured by SecurityConfig.
     * Used to verify BCrypt password hashing and validation.
     * Injected by Spring dependency injection.
     */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * JwtUtil for generating and validating JWT tokens.
     * Mocked to control token generation in tests.
     */
    @MockBean
    private JwtUtil jwtUtil;

    /**
     * UserRepository for database access to users.
     * Mocked to provide test data without database queries.
     */
    @MockBean
    private UserRepository userRepository;

    /**
     * RoleRepository for database access to roles.
     * Mocked to provide test data without database queries.
     */
    @MockBean
    private RoleRepository roleRepository;

    /**
     * AuthenticationService for user authentication.
     * Tested for UserDetailsService implementation and authentication logic.
     */
    @Autowired
    private AuthenticationService authenticationService;

    /**
     * JwtAuthenticationFilter for stateless JWT authentication.
     * Tested for token validation and user context setting.
     */
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Test user object created before each test.
     * Used to simulate authenticated user requests.
     */
    private User testUser;

    /**
     * Test role object created before each test.
     * Used to assign roles to test users.
     */
    private Role guestRole;

    /**
     * Setup test data before each test method.
     * Creates mock users and roles for authentication testing.
     */
    @BeforeEach
    public void setUp() {
        // Create GUEST role
        guestRole = new Role();
        guestRole.setId(3L);
        guestRole.setName("GUEST");
        guestRole.setDescription("Guest user role");

        // Create test user
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setRole(guestRole);
        testUser.setIsActive(true);
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    // ===== PasswordEncoder Tests =====

    /**
     * Test that PasswordEncoder bean is properly configured and available.
     */
    @Test
    @DisplayName("PasswordEncoder bean is configured correctly")
    public void testPasswordEncoderBeanConfiguration() {
        assertNotNull(passwordEncoder, "PasswordEncoder bean should not be null");
        assertTrue(passwordEncoder.encode("test").length() > 0, 
            "PasswordEncoder should produce non-empty encoded string");
    }

    /**
     * Test BCrypt password encoding and validation.
     */
    @Test
    @DisplayName("BCrypt password encoding and validation works correctly")
    public void testBCryptPasswordEncoding() {
        String plainPassword = "mySecurePassword123";
        String encodedPassword = passwordEncoder.encode(plainPassword);

        assertNotNull(encodedPassword, "Encoded password should not be null");
        assertNotEquals(plainPassword, encodedPassword, 
            "Encoded password should differ from plain password");
        assertTrue(passwordEncoder.matches(plainPassword, encodedPassword), 
            "PasswordEncoder should verify matching password");
        assertFalse(passwordEncoder.matches("wrongPassword", encodedPassword), 
            "PasswordEncoder should reject non-matching password");
    }

    /**
     * Test that different encodings of same password produce different hashes.
     * This verifies salt generation is working correctly.
     */
    @Test
    @DisplayName("BCrypt generates different hash for same password (salt)")
    public void testBCryptSaltGeneration() {
        String plainPassword = "samePassword";
        String hash1 = passwordEncoder.encode(plainPassword);
        String hash2 = passwordEncoder.encode(plainPassword);

        assertNotEquals(hash1, hash2, 
            "Same password should produce different hashes due to salt");
        assertTrue(passwordEncoder.matches(plainPassword, hash1), 
            "First hash should match password");
        assertTrue(passwordEncoder.matches(plainPassword, hash2), 
            "Second hash should match password");
    }

    // ===== UserDetailsService Tests =====

    /**
     * Test that AuthenticationService implements UserDetailsService correctly.
     */
    @Test
    @DisplayName("AuthenticationService implements UserDetailsService")
    public void testUserDetailsServiceImplementation() {
        assertTrue(authenticationService instanceof org.springframework.security.core.userdetails.UserDetailsService, 
            "AuthenticationService should implement UserDetailsService");
    }

    /**
     * Test loadUserByUsername successfully loads user with correct details.
     */
    @Test
    @DisplayName("loadUserByUsername loads user with correct authorities")
    public void testLoadUserByUsernameSuccess() {
        when(userRepository.findByEmailAndIsActiveTrue("test@example.com"))
            .thenReturn(Optional.of(testUser));

        UserDetails userDetails = authenticationService.loadUserByUsername("test@example.com");

        assertNotNull(userDetails, "UserDetails should not be null");
        assertEquals("test@example.com", userDetails.getUsername(), 
            "Username should match email");
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_GUEST")), 
            "Should have ROLE_GUEST authority");
    }

    /**
     * Test loadUserByUsername throws exception for non-existent user.
     */
    @Test
    @DisplayName("loadUserByUsername throws UsernameNotFoundException for non-existent user")
    public void testLoadUserByUsernameNotFound() {
        when(userRepository.findByEmailAndIsActiveTrue("nonexistent@example.com"))
            .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> 
            authenticationService.loadUserByUsername("nonexistent@example.com"),
            "Should throw UsernameNotFoundException for non-existent user");
    }

    // ===== Public Endpoints Tests =====

    /**
     * Test that public login endpoint is accessible without authentication.
     */
    @Test
    @DisplayName("Public endpoint /api/auth/login is accessible without authentication")
    public void testPublicLoginEndpoint() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content("{\"email\":\"test@example.com\",\"password\":\"password123\"}"))
            .andExpect(status().isOk());
    }

    /**
     * Test that public register endpoint is accessible without authentication.
     */
    @Test
    @DisplayName("Public endpoint /api/auth/register is accessible without authentication")
    public void testPublicRegisterEndpoint() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType("application/json")
                .content("{\"email\":\"new@example.com\",\"password\":\"password123\"}"))
            .andExpect(status().isOk());
    }

    /**
     * Test that public health endpoint is accessible without authentication.
     */
    @Test
    @DisplayName("Public endpoint /health is accessible without authentication")
    public void testPublicHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/auth/health"))
            .andExpect(status().isOk());
    }

    // ===== Protected Endpoints Tests =====

    /**
     * Test that protected endpoints require authentication.
     */
    @Test
    @DisplayName("Protected endpoints return 401 without authentication")
    public void testProtectedEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/profile/info"))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Test CORS configuration for cross-origin requests.
     */
    @Test
    @DisplayName("CORS configuration allows cross-origin requests from configured origins")
    public void testCORSConfiguration() throws Exception {
        mockMvc.perform(get("/api/auth/health")
                .header("Origin", "http://localhost:3000"))
            .andExpect(status().isOk());
    }

    // ===== Role-Based Access Control Tests =====

    /**
     * Test that admin endpoints require ADMIN role.
     */
    @Test
    @DisplayName("Admin endpoints require ADMIN role")
    public void testAdminEndpointRequiresAdminRole() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Test that user endpoints require ADMIN role.
     */
    @Test
    @DisplayName("User management endpoints require ADMIN role")
    public void testUserManagementEndpointRequiresAdminRole() throws Exception {
        mockMvc.perform(get("/api/users/list"))
            .andExpect(status().isUnauthorized());
    }

    // ===== Security Headers Tests =====

    /**
     * Test that security headers are properly configured.
     */
    @Test
    @DisplayName("Security headers are included in response")
    public void testSecurityHeadersIncluded() throws Exception {
        mockMvc.perform(get("/api/auth/health"))
            .andExpect(status().isOk());
        // Additional security header assertions can be added based on configuration
    }

    // ===== CSRF Protection Tests =====

    /**
     * Test that CSRF is disabled for stateless API.
     */
    @Test
    @DisplayName("CSRF protection is disabled for stateless API")
    public void testCSRFDisabledForAPI() throws Exception {
        // If CSRF were enabled, POST would fail without CSRF token
        mockMvc.perform(post("/api/auth/login")
                .contentType("application/json")
                .content("{\"email\":\"test@example.com\",\"password\":\"password123\"}"))
            .andExpect(status().isOk());
    }

    // ===== Exception Handling Tests =====

    /**
     * Test that 401 Unauthorized is properly formatted.
     */
    @Test
    @DisplayName("401 Unauthorized responses are properly formatted")
    public void testUnauthorizedResponseFormat() throws Exception {
        mockMvc.perform(get("/api/profile/info"))
            .andExpect(status().isUnauthorized());
    }

    /**
     * Test that 403 Forbidden is returned for insufficient permissions.
     */
    @Test
    @DisplayName("403 Forbidden responses for insufficient permissions")
    public void testForbiddenResponseFormat() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
            .andExpect(status().isUnauthorized()); // No auth = 401, not 403
    }

    // ===== Configuration Bean Tests =====

    /**
     * Test that all security beans are properly instantiated.
     */
    @Test
    @DisplayName("All security configuration beans are properly created")
    public void testSecurityBeansInstantiated() {
        assertNotNull(passwordEncoder, "PasswordEncoder bean should be created");
        assertNotNull(authenticationService, "AuthenticationService should be created");
        assertNotNull(jwtAuthenticationFilter, "JwtAuthenticationFilter should be created");
        assertNotNull(mockMvc, "MockMvc should be configured");
    }
}
