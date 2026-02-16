package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * RoleRepository provides Data Access Object (DAO) pattern for Role entities.
 * 
 * Features:
 * - CRUD operations via JpaRepository
 * - Custom query method to find role by name
 * 
 * Roles in System:
 * - ADMIN: Full system access, user management
 * - STAFF: Staff operations, reservation management
 * - GUEST: Basic guest operations, own reservation viewing
 * 
 * DAO Pattern:
 * - Encapsulates all database access logic for Role entity
 * - Spring Data JPA provides implementation automatically
 * - Used by AuthenticationService during user registration
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-15
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Find a role by its name.
     * 
     * @param name Role name (e.g., "ADMIN", "STAFF", "GUEST")
     * @return Optional containing role if found, empty otherwise
     */
    Optional<Role> findByName(@Param("name") String name);
}
