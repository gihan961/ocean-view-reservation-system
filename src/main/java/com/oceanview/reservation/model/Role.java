package com.oceanview.reservation.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Role entity representing user roles in the system.
 * 
 * Supports three roles:
 * - ADMIN: Full system access, can manage users and settings
 * - STAFF: Staff member access, can manage reservations and check-ins
 * - GUEST: Guest access, can view and book reservations
 * 
 * This entity is used for Role-Based Access Control (RBAC).
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Entity
@Table(name = "roles", indexes = {
    @Index(name = "idx_role_name", columnList = "role_name", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    /**
     * Primary key - auto-generated role ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long id;

    /**
     * Unique role name (ADMIN, STAFF, GUEST).
     */
    @Column(name = "role_name", nullable = false, unique = true, length = 50)
    private String name;

    /**
     * Description of the role.
     */
    @Column(name = "description", length = 255)
    private String description;

    /**
     * Constructor for creating a role with name only.
     * 
     * @param name the role name
     */
    public Role(String name) {
        this.name = name;
    }

    /**
     * Constructor for creating a role with name and description.
     * 
     * @param name the role name
     * @param description the role description
     */
    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Check if this role is ADMIN.
     * 
     * @return true if role is ADMIN
     */
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.name);
    }

    /**
     * Check if this role is STAFF.
     * 
     * @return true if role is STAFF
     */
    public boolean isStaff() {
        return "STAFF".equalsIgnoreCase(this.name);
    }

    /**
     * Check if this role is GUEST.
     * 
     * @return true if role is GUEST
     */
    public boolean isGuest() {
        return "GUEST".equalsIgnoreCase(this.name);
    }

    /**
     * String representation of the role.
     * 
     * @return formatted string with role name
     */
    @Override
    public String toString() {
        return "Role{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
