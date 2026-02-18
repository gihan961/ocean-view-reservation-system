package com.oceanview.reservation.util;

import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.Role;
import com.oceanview.reservation.model.Room;
import com.oceanview.reservation.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Test Data Builder - Fluent interface for creating test entities
 * Matches actual entity structures used in the application
 */
public class TestDataBuilder {

    // ==================== FACTORY METHODS ====================
    
    public static UserBuilder aUser() {
        return new UserBuilder();
    }

    public static RoomBuilder aRoom() {
        return new RoomBuilder();
    }

    public static ReservationBuilder aReservation() {
        return new ReservationBuilder();
    }

    /**
     * Builder for User entity
     */
    public static class UserBuilder {
        private Long id = 1L;
        private String firstName = "John";
        private String lastName = "Doe";
        private String email = "john.doe@oceanview.com";
        private String password = "Test@1234";
        private String phoneNumber = "1234567890";
        private Role role;
        private Boolean isActive = true;

        public UserBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public UserBuilder withFirstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public UserBuilder withLastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public UserBuilder withEmail(String email) {
            this.email = email;
            return this;
        }

        public UserBuilder withUsername(String username) {
            this.email = username;
            return this;
        }

        public UserBuilder withPassword(String password) {
            this.password = password;
            return this;
        }

        public UserBuilder withPhoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public UserBuilder withRole(Role role) {
            this.role = role;
            return this;
        }

        public UserBuilder withRole(String roleName) {
            this.role = new Role();
            this.role.setName(roleName);
            this.role.setDescription(roleName + " Role");
            return this;
        }

        public UserBuilder inactive() {
            this.isActive = false;
            return this;
        }

        public UserBuilder disabled() {
            this.isActive = false;
            return this;
        }

        public User build() {
            User user = new User();
            user.setId(id);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            user.setPassword(new BCryptPasswordEncoder().encode(password));
            user.setPhoneNumber(phoneNumber);
            user.setRole(role != null ? role : createDefaultRole());
            user.setIsActive(isActive);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            return user;
        }
    }

    /**
     * Builder for Room entity
     */
    public static class RoomBuilder {
        private Long id = 1L;
        private String roomNumber = "101";
        private String roomType = "STANDARD";
        private BigDecimal pricePerNight = new BigDecimal("100.00");
        private String description = "Standard room with sea view";
        private Integer capacity = 2;
        private String status = "AVAILABLE";

        public RoomBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public RoomBuilder withRoomNumber(String roomNumber) {
            this.roomNumber = roomNumber;
            return this;
        }

        public RoomBuilder withRoomType(String roomType) {
            this.roomType = roomType;
            return this;
        }

        public RoomBuilder withPricePerNight(BigDecimal price) {
            this.pricePerNight = price;
            return this;
        }

        public RoomBuilder withPricePerNight(double price) {
            this.pricePerNight = new BigDecimal(price);
            return this;
        }

        public RoomBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        public RoomBuilder withCapacity(Integer capacity) {
            this.capacity = capacity;
            return this;
        }

        public RoomBuilder withStatus(String status) {
            this.status = status;
            return this;
        }

        public Room build() {
            Room room = new Room();
            room.setId(id);
            room.setRoomNumber(roomNumber);
            room.setRoomType(roomType);
            room.setPricePerNight(pricePerNight);
            room.setDescription(description);
            room.setCapacity(capacity);
            room.setStatus(status);
            room.setCreatedAt(LocalDateTime.now());
            room.setUpdatedAt(LocalDateTime.now());
            return room;
        }
    }

    /**
     * Builder for Reservation entity
     */
    public static class ReservationBuilder {
        private Long id = 1L;
        private Room room;
        private String guestName = "John Doe";
        private String guestEmail = "john@example.com";
        private String guestPhone = "1234567890";
        private LocalDate checkInDate = LocalDate.now().plusDays(1);
        private LocalDate checkOutDate = LocalDate.now().plusDays(3);
        private Integer numberOfGuests = 2;
        private Reservation.ReservationStatus status = Reservation.ReservationStatus.PENDING;
        private Double totalPrice = 200.0;
        private String notes = "";

        public ReservationBuilder() {
            this.room = TestDataBuilder.aRoom().build();
        }

        public ReservationBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public ReservationBuilder withRoom(Room room) {
            this.room = room;
            return this;
        }

        public ReservationBuilder withGuestName(String guestName) {
            this.guestName = guestName;
            return this;
        }

        public ReservationBuilder withGuestEmail(String guestEmail) {
            this.guestEmail = guestEmail;
            return this;
        }

        public ReservationBuilder withGuestPhone(String guestPhone) {
            this.guestPhone = guestPhone;
            return this;
        }

        public ReservationBuilder withCheckInDate(LocalDate date) {
            this.checkInDate = date;
            return this;
        }

        public ReservationBuilder withCheckOutDate(LocalDate date) {
            this.checkOutDate = date;
            return this;
        }

        public ReservationBuilder withNumberOfGuests(Integer numberOfGuests) {
            this.numberOfGuests = numberOfGuests;
            return this;
        }

        public ReservationBuilder withStatus(Reservation.ReservationStatus status) {
            this.status = status;
            return this;
        }

        public ReservationBuilder withTotalPrice(Double price) {
            this.totalPrice = price;
            return this;
        }

        public ReservationBuilder withNotes(String notes) {
            this.notes = notes;
            return this;
        }

        public Reservation build() {
            Reservation reservation = new Reservation();
            reservation.setId(id);
            reservation.setRoom(room);
            reservation.setGuestName(guestName);
            reservation.setGuestEmail(guestEmail);
            reservation.setGuestPhone(guestPhone);
            reservation.setCheckInDate(checkInDate);
            reservation.setCheckOutDate(checkOutDate);
            reservation.setNumberOfGuests(numberOfGuests);
            reservation.setStatus(status);
            reservation.setTotalPrice(totalPrice);
            reservation.setNotes(notes);
            reservation.setCreatedAt(LocalDateTime.now());
            reservation.setUpdatedAt(LocalDateTime.now());
            return reservation;
        }
    }

    // ==================== CONVENIENCE METHODS ====================

    public static User createAdminUser() {
        Role adminRole = new Role();
        adminRole.setId(1L);
        adminRole.setName("ADMIN");
        
        return TestDataBuilder.aUser()
            .withFirstName("Admin")
            .withLastName("User")
            .withEmail("admin@oceanview.com")
            .withRole(adminRole)
            .build();
    }

    public static User createStaffUser() {
        Role staffRole = new Role();
        staffRole.setId(2L);
        staffRole.setName("STAFF");
        
        return TestDataBuilder.aUser()
            .withFirstName("Staff")
            .withLastName("Member")
            .withEmail("staff@oceanview.com")
            .withRole(staffRole)
            .build();
    }

    public static User createGuestUser() {
        Role guestRole = new Role();
        guestRole.setId(3L);
        guestRole.setName("USER");
        
        return TestDataBuilder.aUser()
            .withFirstName("Guest")
            .withLastName("User")
            .withEmail("guest@oceanview.com")
            .withRole(guestRole)
            .build();
    }

    public static Room createStandardRoom() {
        return TestDataBuilder.aRoom()
            .withRoomNumber("101")
            .withRoomType("STANDARD")
            .withPricePerNight(100.00)
            .withCapacity(2)
            .build();
    }

    public static Room createDeluxeRoom() {
        return TestDataBuilder.aRoom()
            .withRoomNumber("201")
            .withRoomType("DELUXE")
            .withPricePerNight(150.00)
            .withCapacity(2)
            .build();
    }

    public static Room createSuiteRoom() {
        return TestDataBuilder.aRoom()
            .withRoomNumber("301")
            .withRoomType("SUITE")
            .withPricePerNight(250.00)
            .withCapacity(4)
            .build();
    }

    public static Reservation createPendingReservation() {
        return TestDataBuilder.aReservation()
            .withStatus(Reservation.ReservationStatus.PENDING)
            .build();
    }

    public static Reservation createConfirmedReservation() {
        return TestDataBuilder.aReservation()
            .withStatus(Reservation.ReservationStatus.CONFIRMED)
            .build();
    }

    public static Reservation createCheckedInReservation() {
        return TestDataBuilder.aReservation()
            .withStatus(Reservation.ReservationStatus.CHECKED_IN)
            .build();
    }

    public static Reservation createCompletedReservation() {
        return TestDataBuilder.aReservation()
            .withStatus(Reservation.ReservationStatus.CHECKED_OUT)
            .build();
    }

    public static Reservation createCancelledReservation() {
        return TestDataBuilder.aReservation()
            .withStatus(Reservation.ReservationStatus.CANCELLED)
            .build();
    }

    // ==================== HELPER METHODS ====================

    private static Role createDefaultRole() {
        Role role = new Role();
        role.setId(3L);
        role.setName("USER");
        return role;
    }
}
