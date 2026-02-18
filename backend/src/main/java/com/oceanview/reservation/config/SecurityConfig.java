package com.oceanview.reservation.config;

import com.oceanview.reservation.security.JwtAuthenticationFilter;
import com.oceanview.reservation.service.AuthenticationService;
import com.oceanview.reservation.util.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * SecurityConfig provides comprehensive Spring Security configuration for the application.
 * 
 * Configuration Features:
 * - Username/password authentication with BCrypt hashing
 * - Role-based access control (ADMIN, STAFF, GUEST)
 * - Session-based authentication with optional JWT
 * - CORS configuration for cross-origin requests
 * - HTTP security rules (authorized endpoints, login/logout handling)
 * - Custom UserDetailsService integration
 * 
 * Security Layers:
 * 1. PasswordEncoder: BCrypt with 10 salt rounds
 * 2. AuthenticationProvider: DAO-based authentication
 * 3. AuthenticationManager: Central authentication point
 * 4. SecurityFilterChain: HTTP security rules
 * 5. Method-level security: @PreAuthorize, @PostAuthorize
 * 
 * Endpoints:
 * - Public: /api/auth/login, /api/auth/register, /api/auth/health
 * - Authenticated: All other endpoints
 * - Admin only: /api/users/*, /api/admin/*
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    /**
     * Password encoder bean using BCrypt algorithm.
     * BCrypt automatically handles salt generation and comparison.
     * 
     * Features:
     * - Strength: 10 (salt rounds, higher = more secure but slower)
     * - Never stores plaintext passwords
     * - Automatically verified using BCrypt.matches()
     *
     * @return BCryptPasswordEncoder with strength 10
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    /**
     * DAO authentication provider for username/password authentication.
     * Uses UserDetailsService to load users and PasswordEncoder for verification.
     *
     * @param authenticationService the authentication service implementation
     * @return DaoAuthenticationProvider configured with service and encoder
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(AuthenticationService authenticationService) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(authenticationService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    /**
     * UserDetailsService bean that loads user details for authentication.
     * Implemented by AuthenticationService which queries the database.
     *
     * @param authenticationService the authentication service implementation
     * @return AuthenticationService as UserDetailsService
     */
    @Bean
    public UserDetailsService userDetailsService(AuthenticationService authenticationService) {
        return authenticationService;
    }

    /**
     * Authentication manager bean for programmatic authentication.
     * Can be injected into controllers or services for manual authentication.
     *
     * @param config the AuthenticationConfiguration
     * @return AuthenticationManager from configuration
     * @throws Exception if authentication manager cannot be created
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * JWT Authentication Filter bean.
     * Validates JWT tokens from requests and sets SecurityContext.
     * 
     * @param jwtUtil JWT utility for token validation
     * @param authenticationService service for loading user details
     * @return configured JwtAuthenticationFilter
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil, AuthenticationService authenticationService) {
        return new JwtAuthenticationFilter(jwtUtil, authenticationService);
    }

    /**
     * Security filter chain configuration for HTTP security.
     * 
     * Security Rules:
     * 1. CORS enabled for frontend communication
     * 2. CSRF disabled (JWT/session handles this)
     * 3. Public endpoints: /api/auth/*, /health
     * 4. Authenticated endpoints: everything else requires authentication
     * 5. Admin endpoints: /api/admin/*, /api/users/* require ADMIN role
     * 6. Session management: stateless (JWT) or session-based (default)
     * 
     * @param http the HttpSecurity object to configure
     * @param jwtAuthenticationFilter the JWT filter (auto-wired)
     * @param authenticationService the authentication service for dependency injection
     * @return configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter, AuthenticationService authenticationService) throws Exception {
        http
                // CORS configuration
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // CSRF protection disabled for stateless API (JWT handles this)
                .csrf(csrf -> csrf.disable())

                // Define authorization rules
                .authorizeHttpRequests(authz -> authz
                        // Public endpoints - no authentication required
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/register").permitAll()
                        .requestMatchers("/api/auth/health").permitAll()
                        .requestMatchers("/health").permitAll()
                        .requestMatchers("/actuator/**").permitAll()

                        // Admin endpoints - requires ADMIN role
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/users/**").hasRole("ADMIN")

                        // User profile endpoint - accessible by authenticated users
                        .requestMatchers("/api/profile/**").authenticated()

                        // All other endpoints - require authentication
                        .anyRequest().authenticated()
                )

                // Session management configuration
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .sessionConcurrency(concurrency -> concurrency
                                .maximumSessions(1)
                                .expiredSessionStrategy(event -> {
                                    // Optional: Handle expired session
                                })
                        )
                )

                // Form login configuration
                .formLogin(form -> form
                        .loginPage("/api/auth/login")
                        .permitAll()
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                )

                // Logout configuration
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll()
                )

                // HTTP Basic authentication (for API clients)
                .httpBasic(basic -> basic
                        .realmName("Ocean View Reservation System")
                )

                // Exception handling
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .accessDeniedPage("/access-denied")
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"error\": \"Unauthorized\"}");
                        })
                )

                // Set authentication provider
                .authenticationProvider(authenticationProvider(authenticationService))

                // Add JWT filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS configuration for cross-origin requests.
     * Allows frontend to communicate with backend API.
     * 
     * Configuration:
     * - Allowed origins: http://localhost:8080, http://localhost:3000
     * - Allowed methods: GET, POST, PUT, DELETE, OPTIONS
     * - Allowed headers: all
     * - Allow credentials: true (for session-based auth)
     * - Max age: 1 hour
     *
     * @return CorsConfigurationSource with frontend allowed
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:8080",
                "http://localhost:3000",
                "http://localhost:4200"
        ));
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
