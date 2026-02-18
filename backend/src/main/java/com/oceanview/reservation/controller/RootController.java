package com.oceanview.reservation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * RootController handles the root API endpoint.
 * Provides welcome message and available endpoints information.
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-18
 */
@RestController
public class RootController {

    /**
     * Root endpoint that returns welcome message and available endpoints.
     * 
     * @return Welcome message with available API endpoints
     */
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to Ocean View Reservation System");
        response.put("version", "1.0.0");
        response.put("status", "Running");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("login", "/api/auth/login (POST) - Login with email and password");
        endpoints.put("register", "/api/auth/register (POST) - Register new user account");
        endpoints.put("health", "/api/auth/health (GET) - Health check");
        endpoints.put("rooms", "/api/rooms (GET) - Get all rooms");
        endpoints.put("reservations", "/api/reservations (GET) - Get all reservations");
        endpoints.put("profile", "/api/profile (GET) - Get current user profile (requires authentication)");
        endpoints.put("h2_console", "/api/h2-console - H2 database console (Development only)");
        
        response.put("available_endpoints", endpoints);
        response.put("note", "API context path is /api. Use /api/auth/login to get started.");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint.
     * 
     * @return Health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Ocean View Reservation System");
        return ResponseEntity.ok(response);
    }
}
