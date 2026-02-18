package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.User;
import com.oceanview.reservation.util.TestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * User Repository Tests
 * Tests all database persistence operations for User entity
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("User Repository Tests")
class UserRepositoryTests {

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = TestDataBuilder.aUser()
            .withUsername("testuser")
            .withEmail("test@example.com")
            .build();
    }

    // ==================== CREATE TESTS ====================

    @Test
    @DisplayName("Should save new user successfully")
    void testSaveNewUser() {
        // Act
        User savedUser = userRepository.save(testUser);

        // Assert
        assertNotNull(savedUser.getId());
        assertEquals("testuser", savedUser.getUsername());
        assertEquals("test@example.com", savedUser.getEmail());
    }

    @Test
    @DisplayName("Should save multiple users")
    void testSaveMultipleUsers() {
        // Arrange
        User user1 = TestDataBuilder.aUser().withUsername("user1").withEmail("user1@test.com").build();
        User user2 = TestDataBuilder.aUser().withUsername("user2").withEmail("user2@test.com").build();

        // Act
        userRepository.save(user1);
        userRepository.save(user2);

        // Assert
        assertEquals(2, userRepository.count());
    }

    // ==================== READ TESTS ====================

    @Test
    @DisplayName("Should find user by username")
    void testFindByUsername() {
        // Arrange
        userRepository.save(testUser);

        // Act
        Optional<User> foundUser = userRepository.findByUsername("testuser");

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals("testuser", foundUser.get().getUsername());
    }

    @Test
    @DisplayName("Should return empty when username not found")
    void testFindByUsername_NotFound() {
        // Act
        Optional<User> foundUser = userRepository.findByUsername("nonexistent");

        // Assert
        assertFalse(foundUser.isPresent());
    }

    @Test
    @DisplayName("Should find user by email")
    void testFindByEmail() {
        // Arrange
        userRepository.save(testUser);

        // Act
        Optional<User> foundUser = userRepository.findByEmail("test@example.com");

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals("test@example.com", foundUser.get().getEmail());
    }

    @Test
    @DisplayName("Should return empty when email not found")
    void testFindByEmail_NotFound() {
        // Act
        Optional<User> foundUser = userRepository.findByEmail("notfound@example.com");

        // Assert
        assertFalse(foundUser.isPresent());
    }

    @Test
    @DisplayName("Should find user by id")
    void testFindById() {
        // Arrange
        User savedUser = userRepository.save(testUser);

        // Act
        Optional<User> foundUser = userRepository.findById(savedUser.getId());

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());
    }

    // ==================== UPDATE TESTS ====================

    @Test
    @DisplayName("Should update user successfully")
    void testUpdateUser() {
        // Arrange
        User savedUser = userRepository.save(testUser);
        savedUser.setEmail("newemail@example.com");
        savedUser.setPhone("9876543210");

        // Act
        User updatedUser = userRepository.save(savedUser);

        // Assert
        assertEquals("newemail@example.com", updatedUser.getEmail());
        assertEquals("9876543210", updatedUser.getPhone());
    }

    @Test
    @DisplayName("Should persist updates to database")
    void testUpdatePersisted() {
        // Arrange
        User savedUser = userRepository.save(testUser);
        Long userId = savedUser.getId();

        // Act
        savedUser.setUsername("updateduser");
        userRepository.save(savedUser);
        Optional<User> retrievedUser = userRepository.findById(userId);

        // Assert
        assertTrue(retrievedUser.isPresent());
        assertEquals("updateduser", retrievedUser.get().getUsername());
    }

    // ==================== DELETE TESTS ====================

    @Test
    @DisplayName("Should delete user successfully")
    void testDeleteUser() {
        // Arrange
        User savedUser = userRepository.save(testUser);
        Long userId = savedUser.getId();

        // Act
        userRepository.deleteById(userId);

        // Assert
        assertFalse(userRepository.findById(userId).isPresent());
    }

    @Test
    @DisplayName("Should decrease count after delete")
    void testDeleteDecreaseCount() {
        // Arrange
        userRepository.save(testUser);
        long initialCount = userRepository.count();

        // Act
        userRepository.deleteAll();

        // Assert
        assertEquals(0, userRepository.count());
        assertTrue(initialCount > 0);
    }

    // ==================== QUERY TESTS ====================

    @Test
    @DisplayName("Should find all users")
    void testFindAll() {
        // Arrange
        User user1 = TestDataBuilder.aUser().withUsername("user1").build();
        User user2 = TestDataBuilder.aUser().withUsername("user2").build();
        userRepository.save(user1);
        userRepository.save(user2);

        // Act
        long count = userRepository.count();

        // Assert
        assertEquals(2, count);
    }

    @Test
    @DisplayName("Should return true for existing username")
    void testExistsByUsername() {
        // Arrange
        userRepository.save(testUser);

        // Act
        boolean exists = userRepository.existsByUsername("testuser");

        // Assert
        assertTrue(exists);
    }

    @Test
    @DisplayName("Should return false for non-existing username")
    void testExistsByUsername_NotExists() {
        // Act
        boolean exists = userRepository.existsByUsername("nonexistent");

        // Assert
        assertFalse(exists);
    }

    @Test
    @DisplayName("Should return true for existing email")
    void testExistsByEmail() {
        // Arrange
        userRepository.save(testUser);

        // Act
        boolean exists = userRepository.existsByEmail("test@example.com");

        // Assert
        assertTrue(exists);
    }

    @Test
    @DisplayName("Should find user with specific role")
    void testFindUserByRole() {
        // Arrange
        User adminUser = TestDataBuilder.aUser()
            .withUsername("admin")
            .withRole("ADMIN")
            .build();
        userRepository.save(adminUser);

        // Act
        Optional<User> foundUser = userRepository.findByUsername("admin");

        // Assert
        assertTrue(foundUser.isPresent());
        assertEquals("ADMIN", foundUser.get().getRole().getName());
    }

    @Test
    @DisplayName("Should find enabled users")
    void testFindEnabledUsers() {
        // Arrange
        User enabledUser = TestDataBuilder.aUser()
            .withUsername("enabled")
            .build();
        User disabledUser = TestDataBuilder.aUser()
            .withUsername("disabled")
            .disabled()
            .build();
        userRepository.save(enabledUser);
        userRepository.save(disabledUser);

        // Act
        Optional<User> found = userRepository.findByUsername("enabled");

        // Assert
        assertTrue(found.isPresent());
        assertTrue(found.get().getEnabled());
    }
}
