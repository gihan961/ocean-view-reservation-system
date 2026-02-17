package com.oceanview.reservation.security;

import com.oceanview.reservation.service.AuthenticationService;
import com.oceanview.reservation.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter for Spring Security.
 * 
 * Purpose:
 * - Intercepts HTTP requests to validate JWT tokens
 * - Sets authenticated user context if token is valid
 * - Allows stateless JWT-based authentication
 * 
 * Flow:
 * 1. Extract Bearer token from Authorization header
 * 2. Validate token using JwtUtil
 * 3. Load user details using AuthenticationService
 * 4. Create UsernamePasswordAuthenticationToken
 * 5. Set authentication in SecurityContext
 * 6. Continue filter chain
 * 
 * Features:
 * - OncePerRequestFilter ensures filter runs once per request
 * - Handles missing or invalid tokens gracefully
 * - Sets up WebAuthenticationDetails from request context
 * - Supports Bearer token format: "Bearer <jwt-token>"
 * 
 * Security Considerations:
 * - Validates token signature and expiration
 * - Loads user details from database for each request
 * - Sets authentication only if user is active
 * - Implements fail-safe approach (continues if token invalid)
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * JWT utility for token validation and claim extraction.
     * Injected via constructor by Spring.
     */
    private final JwtUtil jwtUtil;

    /**
     * Authentication service for loading user details.
     * Implements UserDetailsService for authentication.
     * Injected via constructor by Spring.
     */
    private final AuthenticationService authenticationService;

    /**
     * Constant for Authorization header name.
     * Standard HTTP header used for token transmission.
     */
    private static final String AUTHORIZATION_HEADER = "Authorization";

    /**
     * Constant for Bearer token prefix.
     * Standard prefix for JWT tokens in Authorization header.
     */
    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * Filter request and validate JWT token.
     * 
     * Execution Steps:
     * 1. Extract token from Authorization header
     * 2. Check if token exists and is valid format
     * 3. Validate token signature and expiration
     * 4. Load user details from database
     * 5. Create and set authentication in SecurityContext
     * 6. Pass request to next filter in chain
     * 
     * @param request HTTP servlet request
     * @param response HTTP servlet response
     * @param filterChain Filter chain for continuing request
     * @throws ServletException if servlet error occurs
     * @throws IOException if IO error occurs
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        try {
            // Extract JWT token from Authorization header
            String token = extractToken(request);

            // Validate and process token if present
            if (token != null && jwtUtil.validateToken(token)) {
                // Get username (email) from token
                String username = jwtUtil.getEmailFromToken(token);

                // Load user details if username is available
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // Load user details from database using AuthenticationService
                    UserDetails userDetails = authenticationService.loadUserByUsername(username);

                    // Create authentication token
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    // Set authentication details from request context
                    authenticationToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // Set authentication in SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
        } catch (Exception exception) {
            // Log exception but continue filter chain
            // This allows request to proceed even if JWT processing fails
            logger.error("JWT Authentication filter failed: ", exception);
        }

        // Continue to next filter in chain
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from Authorization header.
     * 
     * Expected Format: "Authorization: Bearer <jwt-token>"
     * 
     * @param request HTTP servlet request
     * @return JWT token if present and valid format, null otherwise
     */
    private String extractToken(HttpServletRequest request) {
        // Get Authorization header value
        String authorizationHeader = request.getHeader(AUTHORIZATION_HEADER);

        // Check if header exists and starts with Bearer prefix
        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            // Extract token by removing Bearer prefix
            return authorizationHeader.substring(BEARER_PREFIX.length());
        }

        // Return null if token not found or invalid format
        return null;
    }
}
