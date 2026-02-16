package com.oceanview.reservation.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT utility class for token generation, validation, and claims extraction.
 * 
 * Features:
 * - JWT token generation with user claims (email, userId, role)
 * - Token validation and signature verification
 * - Claims extraction (email, userId, role, expiration)
 * - Configurable token expiration (via application.yml)
 * - HS512 (HMAC with SHA-512) signature algorithm
 * 
 * Configuration (application.yml):
 * jwt:
 *   secret: ${JWT_SECRET:your-secret-key-min-256-bits-long}
 *   expiration: 86400000 (24 hours in milliseconds)
 * 
 * Usage:
 * - Token generation: jwtUtil.generateToken(email, userId, role)
 * - Token validation: jwtUtil.validateToken(token)
 * - Claims extraction: jwtUtil.getEmailFromToken(token)
 * 
 * Security:
 * - Secret key should be at least 256 bits (32 characters) for HS512
 * - Store secret in environment variable, never in code
 * - Use HTTPS for all token transmission
 * - Tokens expire after configured period (default: 24 hours)
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Component
public class JwtUtil {

    /**
     * JWT secret key for signing tokens.
     * Must be at least 256 bits (32 characters) for HS512.
     * Retrieved from application.yml or environment variable.
     */
    @Value("${jwt.secret:your-secret-key-min-256-bits-long-change-in-production}")
    private String jwtSecret;

    /**
     * JWT token expiration time in milliseconds.
     * Default: 86400000 (24 hours).
     * Retrieved from application.yml.
     */
    @Value("${jwt.expiration:86400000}")
    private long jwtExpirationInMs;

    /**
     * Generate a JWT token for a user.
     * 
     * Token claims include:
     * - email: User's email address (used as subject)
     * - userId: User's database ID
     * - role: User's role (ADMIN, STAFF, GUEST)
     * - iat: Issued at time
     * - exp: Expiration time (current time + jwtExpirationInMs)
     * 
     * Signature: HMAC with SHA-512 (HS512)
     * 
     * @param email User's email address
     * @param userId User's database ID
     * @param role User's role
     * @return JWT token string
     * @throws JwtException if token generation fails
     */
    public String generateToken(String email, Long userId, String role) {
        try {
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", userId);
            claims.put("role", role);

            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());

            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(email)
                    .setIssuedAt(now)
                    .setExpiration(expiryDate)
                    .signWith(key, SignatureAlgorithm.HS512)
                    .compact();
        } catch (Exception e) {
            throw new JwtException("Failed to generate JWT token", e);
        }
    }

    /**
     * Validate JWT token signature and expiration.
     * 
     * Validation checks:
     * - Signature is valid (using secret key)
     * - Token is not expired
     * - Required claims are present
     * 
     * @param token JWT token to validate
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Extract email (subject) from JWT token.
     * 
     * @param token JWT token
     * @return Email address (token subject)
     * @throws JwtException if token is invalid or expired
     */
    public String getEmailFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (JwtException e) {
            throw new JwtException("Failed to extract email from token", e);
        }
    }

    /**
     * Extract user ID from JWT token claims.
     * 
     * @param token JWT token
     * @return User ID from claims
     * @throws JwtException if token is invalid or expired
     */
    public Long getUserIdFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.get("userId", Long.class);
        } catch (JwtException e) {
            throw new JwtException("Failed to extract userId from token", e);
        }
    }

    /**
     * Extract role from JWT token claims.
     * 
     * @param token JWT token
     * @return User role from claims
     * @throws JwtException if token is invalid or expired
     */
    public String getRoleFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.get("role", String.class);
        } catch (JwtException e) {
            throw new JwtException("Failed to extract role from token", e);
        }
    }

    /**
     * Extract all claims from JWT token.
     * 
     * @param token JWT token
     * @return Claims object containing all token claims
     * @throws JwtException if token is invalid or expired
     */
    public Claims getAllClaimsFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            throw new JwtException("Failed to extract claims from token", e);
        }
    }

    /**
     * Check if JWT token is expired.
     * 
     * @param token JWT token
     * @return true if token is expired, false otherwise
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            return claims.getExpiration().before(new Date());
        } catch (JwtException e) {
            return true;
        }
    }

    /**
     * Get token expiration time.
     * 
     * @param token JWT token
     * @return Expiration date of the token
     * @throws JwtException if token is invalid
     */
    public Date getExpirationDateFromToken(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            return claims.getExpiration();
        } catch (JwtException e) {
            throw new JwtException("Failed to extract expiration from token", e);
        }
    }
}
