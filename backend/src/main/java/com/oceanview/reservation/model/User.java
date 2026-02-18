package com.oceanview.reservation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;

/**
 * User entity representing a system user (guest, staff, or admin).
 * 
 * Features:
 * - Email-based authentication with BCrypt password hashing
 * - Role-Based Access Control (RBAC) via foreign key to Role
 * - Account status tracking (active/inactive)
 * - Audit timestamps (createdAt, updatedAt)
 * - Soft delete support via isActive flag
 * 
 * Password Security:
 * - Passwords are hashed using BCrypt (salt rounds >= 10)
 * - Never stored or returned in plaintext
 * - Only compared using BCrypt.matches()
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_email", columnList = "email", unique = true),
    @Index(name = "idx_user_role_id", columnList = "role_id"),
    @Index(name = "idx_user_is_active", columnList = "is_active")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * Primary key - auto-generated user ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    /**
     * User's first name.
     */
    @NotBlank(message = "First name is required")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    /**
     * User's last name.
     */
    @NotBlank(message = "Last name is required")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /**
     * User's email address (unique).
     * Used as username for authentication.
     */
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    /**
     * BCrypt hashed password.
     * Never stored or returned in plaintext.
     */
    @NotBlank(message = "Password is required")
    @Column(name = "password", nullable = false, length = 255)
    private String password;

    /**
     * User's phone number.
     */
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    /**
     * Foreign key to Role table.
     * Establishes user's role for RBAC.
     * Fetch type: EAGER to load role immediately
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /**
     * Account active status.
     * - true: Account is active and can log in
     * - false: Account is soft-deleted or deactivated
     */
    @Column(name = "is_active", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 1")
    private Boolean isActive = true;

    /**
     * Timestamp when user was created.
     * Set automatically by @PrePersist.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when user was last updated.
     * Set automatically by @PreUpdate.
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Constructor for creating a user with essential fields.
     * 
     * @param firstName user's first name
     * @param lastName user's last name
     * @param email user's email (unique)
     * @param password plaintext password (will be hashed before save)
     * @param role user's role
     */
    public User(String firstName, String lastName, String email, String password, Role role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.isActive = true;
    }

    /**
     * Lifecycle method called before persisting (insert).
     * Sets creation and update timestamps.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isActive == null) {
            this.isActive = true;
        }
    }

    /**
     * Lifecycle method called before updating (update).
     * Updates the modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Get username (alias for email).
     * Used for authentication and testing compatibility.
     */
    public String getUsername() {
        return this.email;
    }

    /**
     * Set username (alias for email).
     * Used for authentication and testing compatibility.
     */
    public void setUsername(String username) {
        this.email = username;
    }

    /**
     * Get phone number (alias for phoneNumber).
     * Provides compatibility with different naming conventions.
     */
    public String getPhone() {
        return this.phoneNumber;
    }

    /**
     * Set phone number (alias for phoneNumber).
     * Provides compatibility with different naming conventions.
     */
    public void setPhone(String phone) {
        this.phoneNumber = phone;
    }

    /**
     * Get enabled status (alias for isActive).
     * Used for Spring Security UserDetails interface compatibility.
     */
    public Boolean getEnabled() {
        return this.isActive;
    }

    /**
     * Set enabled status (alias for isActive).
     * Used for Spring Security UserDetails interface compatibility.
     */
    public void setEnabled(Boolean enabled) {
        this.isActive = enabled;
    }

    /**
     * Get user's full name.
     * 
     * @return concatenated first and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Verify password against BCrypt hashed password.
     * 
     * @param plainPassword plaintext password to verify
     * @return true if password matches
     */
    public boolean verifyPassword(String plainPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        return encoder.matches(plainPassword, this.password);
    }

    /**
     * Hash a plaintext password using BCrypt.
     * Use this before saving user to database.
     * 
     * @param plainPassword plaintext password to hash
     * @return BCrypt hashed password
     */
    public static String hashPassword(String plainPassword) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        return encoder.encode(plainPassword);
    }

    /**
     * Check if user has a specific role.
     * 
     * @param roleName role name to check (e.g., "ADMIN")
     * @return true if user has the role
     */
    public boolean hasRole(String roleName) {
        return role != null && role.getName().equalsIgnoreCase(roleName);
    }

    /**
     * Check if user is an admin.
     * 
     * @return true if user has ADMIN role
     */
    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    /**
     * Check if user is staff.
     * 
     * @return true if user has STAFF role
     */
    public boolean isStaff() {
        return hasRole("STAFF");
    }

    /**
     * Check if user is a guest.
     * 
     * @return true if user has GUEST role
     */
    public boolean isGuest() {
        return hasRole("GUEST");
    }

    /**
     * Deactivate user (soft delete).
     * Does not remove from database, only marks as inactive.
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * Reactivate user.
     */
    public void activate() {
        this.isActive = true;
    }

    /**
     * String representation of the user.
     * Note: Does not include password for security.
     * 
     * @return formatted string with user information
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", role=" + (role != null ? role.getName() : "null") +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}
