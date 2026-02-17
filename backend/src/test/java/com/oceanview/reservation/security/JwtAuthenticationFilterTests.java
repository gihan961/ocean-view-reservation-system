package com.oceanview.reservation.security;

import com.oceanview.reservation.service.AuthenticationService;
import com.oceanview.reservation.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.IOException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * JWT Authentication Filter Test Suite - Comprehensive testing for JWT token validation.
 * 
 * Test Coverage:
 * 1. Token extraction from Authorization header
 * 2. Bearer token format validation
 * 3. Token validation using JwtUtil
 * 4. User details loading from AuthenticationService
 * 5. SecurityContext authentication setup
 * 6. Error handling for invalid/missing tokens
 * 7. Request continuation on token processing failure
 * 8. Filter chain execution
 * 
 * Test Patterns:
 * - Mock JwtUtil for token validation
 * - Mock AuthenticationService for user loading
 * - Mock servlet request/response objects
 * - Verify SecurityContext authentication is set correctly
 * - Test both success and failure paths
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@DisplayName("JWT Authentication Filter Tests")
@SuppressWarnings("null")
public class JwtAuthenticationFilterTests {

    /**
     * JWT authentication filter being tested.
     * Uses @InjectMocks annotation for automatic dependency injection.
     */
    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * JWT utility for token validation and claim extraction.
     * Mocked to control token processing behavior.
     */
    @Mock
    private JwtUtil jwtUtil;

    /**
     * Authentication service for loading user details.
     * Mocked to provide test user data.
     */
    @Mock
    private AuthenticationService authenticationService;

    /**
     * Mock HTTP servlet request for testing filter.
     * Simulates incoming HTTP request with headers.
     */
    @Mock
    private HttpServletRequest request;

    /**
     * Mock HTTP servlet response for testing filter.
     * Captures response data for verification.
     */
    @Mock
    private HttpServletResponse response;

    /**
     * Mock filter chain for continuing request processing.
     * Verifies filter chain is called after filter processing.
     */
    @Mock
    private FilterChain filterChain;

    /**
     * Setup test fixtures before each test method.
     * Initializes mocks and clears SecurityContext.
     */
    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.clearContext();
    }

    // ===== Token Extraction Tests =====

    /**
     * Test successful token extraction from Authorization header.
     */
    @Test
    @DisplayName("Extract valid Bearer token from Authorization header")
    public void testExtractValidBearerToken() throws ServletException, IOException {
        String token = "valid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.getEmailFromToken(token)).thenReturn("test@example.com");
        
        UserDetails userDetails = new User("test@example.com", "password", Collections.emptyList());
        when(authenticationService.loadUserByUsername("test@example.com")).thenReturn(userDetails);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    /**
     * Test handling of missing Authorization header.
     */
    @Test
    @DisplayName("Handle missing Authorization header gracefully")
    public void testMissingAuthorizationHeader() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication(),
            "Authentication should not be set when Authorization header is missing");
    }

    /**
     * Test handling of Authorization header without Bearer prefix.
     */
    @Test
    @DisplayName("Handle Authorization header without Bearer prefix")
    public void testAuthorizationHeaderWithoutBearerPrefix() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("BasicAuth credentials");

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication(),
            "Authentication should not be set for non-Bearer token");
    }

    /**
     * Test handling of empty Bearer token.
     */
    @Test
    @DisplayName("Handle empty Bearer token")
    public void testEmptyBearerToken() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn("Bearer ");

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    // ===== Token Validation Tests =====

    /**
     * Test handling of invalid JWT token.
     */
    @Test
    @DisplayName("Handle invalid JWT token gracefully")
    public void testInvalidJwtToken() throws ServletException, IOException {
        String token = "invalid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication(),
            "Authentication should not be set for invalid token");
    }

    /**
     * Test handling of expired JWT token.
     */
    @Test
    @DisplayName("Handle expired JWT token gracefully")
    public void testExpiredJwtToken() throws ServletException, IOException {
        String token = "expired.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenThrow(new RuntimeException("Token expired"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    // ===== User Loading Tests =====

    /**
     * Test successful user loading from token.
     */
    @Test
    @DisplayName("Successfully load user from valid token")
    public void testSuccessfulUserLoading() throws ServletException, IOException {
        String token = "valid.jwt.token";
        String email = "test@example.com";
        
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.getEmailFromToken(token)).thenReturn(email);
        
        UserDetails userDetails = new User(email, "password", Collections.emptyList());
        when(authenticationService.loadUserByUsername(email)).thenReturn(userDetails);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(authenticationService).loadUserByUsername(email);
        verify(filterChain).doFilter(request, response);
    }

    /**
     * Test handling of user not found from token.
     */
    @Test
    @DisplayName("Handle user not found from token")
    public void testUserNotFoundFromToken() throws ServletException, IOException {
        String token = "valid.jwt.token";
        String email = "nonexistent@example.com";
        
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.getEmailFromToken(token)).thenReturn(email);
        when(authenticationService.loadUserByUsername(email))
            .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    // ===== SecurityContext Tests =====

    /**
     * Test that SecurityContext is populated with valid token.
     */
    @Test
    @DisplayName("SecurityContext is populated with valid token")
    public void testSecurityContextPopulated() throws ServletException, IOException {
        String token = "valid.jwt.token";
        String email = "test@example.com";
        
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.getEmailFromToken(token)).thenReturn(email);
        
        UserDetails userDetails = new User(email, "password", Collections.emptyList());
        when(authenticationService.loadUserByUsername(email)).thenReturn(userDetails);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication, "Authentication should be set in SecurityContext");
        assertEquals(email, authentication.getName(), "Authentication principal should be email");
    }

    /**
     * Test that SecurityContext is not modified for invalid token.
     */
    @Test
    @DisplayName("SecurityContext is not modified for invalid token")
    public void testSecurityContextNotModifiedForInvalidToken() throws ServletException, IOException {
        String token = "invalid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNull(authentication, "Authentication should not be set for invalid token");
    }

    // ===== Filter Chain Tests =====

    /**
     * Test that filter chain continues after token processing.
     */
    @Test
    @DisplayName("Filter chain continues after token processing")
    public void testFilterChainContinues() throws ServletException, IOException {
        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    /**
     * Test that filter chain continues even on exception.
     */
    @Test
    @DisplayName("Filter chain continues even on exception")
    public void testFilterChainContinuesOnException() throws ServletException, IOException {
        String token = "error.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenThrow(new RuntimeException("Processing error"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    // ===== Multiple Authentication Attempts Tests =====

    /**
     * Test that existing authentication is not overwritten.
     */
    @Test
    @DisplayName("Existing authentication is not overwritten")
    public void testExistingAuthenticationNotOverwritten() throws ServletException, IOException {
        String token = "valid.jwt.token";
        String email = "test@example.com";
        
        // Set existing authentication
        Authentication existingAuth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
            "existing@example.com", null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(existingAuth);

        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.getEmailFromToken(token)).thenReturn(email);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertEquals("existing@example.com", authentication.getName(),
            "Existing authentication should not be overwritten");
    }

    // ===== Token Claims Tests =====

    /**
     * Test extraction of null email from token.
     */
    @Test
    @DisplayName("Handle null email from token gracefully")
    public void testNullEmailFromToken() throws ServletException, IOException {
        String token = "valid.jwt.token";
        
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.getEmailFromToken(token)).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication(),
            "Authentication should not be set when email is null");
    }
}
