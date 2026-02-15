# STEP 7 - Design Patterns Implementation Guide 🎯

**Project**: Ocean View Reservation System  
**Initiative**: Design Patterns Application  
**Status**: 🔄 IN PROGRESS  
**Date**: February 15, 2026  

---

## Overview

This document specifies the design patterns to be applied throughout the Ocean View Reservation System and maps where each pattern is used in the codebase.

### Patterns to Implement (7)

1. ✅ **MVC Pattern** - Model-View-Controller architecture
2. ✅ **DAO Pattern** - Data Access Object pattern (via Spring Data JPA)
3. ✅ **Singleton Pattern** - Configuration and service instances
4. ✅ **Factory Pattern** - Room type creation and object instantiation
5. ✅ **DTO Pattern** - Data Transfer Objects for API boundaries
6. ✅ **Builder Pattern** - Complex object construction (Reservations)
7. ✅ **Strategy Pattern** - Flexible behavior implementation

---

## 1. MVC Pattern (Model-View-Controller)

### Purpose
Separates concerns into three distinct layers:
- **Model**: Data representation (Entity classes)
- **View**: Presentation layer (REST API responses)
- **Controller**: Request handling and routing

### Architecture
```
┌─────────────────────────────────────────────────────┐
│  View Layer (REST API / JSON Responses)            │
│  ↓ Returns DTO objects                             │
│  ↑ Receives HTTP requests                          │
└─────────────────────────────────────────────────────┘
                        ↓↑
┌─────────────────────────────────────────────────────┐
│  Controller Layer (@RestController)                 │
│  - Handles HTTP requests                            │
│  - Validates input                                  │
│  - Calls services                                   │
│  - Maps entities to DTOs                            │
│  - Returns HTTP responses                           │
└─────────────────────────────────────────────────────┘
                        ↓↑
┌─────────────────────────────────────────────────────┐
│  Model Layer (Entity Classes + Services)            │
│  - Business logic                                   │
│  - Data persistence                                 │
│  - Business rules enforcement                       │
└─────────────────────────────────────────────────────┘
                        ↓↑
┌─────────────────────────────────────────────────────┐
│  Data Layer (Repositories)                          │
│  - Database access                                  │
│  - Query execution                                  │
│  - Data mapping                                     │
└─────────────────────────────────────────────────────┘
```

### Implementation Locations

**Model Layer**:
```
src/main/java/com/oceanview/reservation/model/
├── Role.java
├── User.java
├── Room.java
├── Reservation.java
└── RoomRating.java
```

**Controller Layer** (Framework ready):
```
src/main/java/com/oceanview/reservation/controller/
├── AuthenticationController.java
├── UserController.java
├── RoomController.java
├── ReservationController.java
└── RatingController.java
```

**View Layer** (DTOs):
```
src/main/java/com/oceanview/reservation/dto/
├── AuthRequestDTO.java
├── AuthResponseDTO.java
├── UserDTO.java
├── RoomDTO.java
├── ReservationDTO.java
└── RatingDTO.java
```

**Service Layer**:
```
src/main/java/com/oceanview/reservation/service/
├── AuthenticationService.java
├── UserService.java
├── RoomService.java
├── ReservationService.java
└── RatingService.java
```

### MVC Flow Example

```java
// 1. CLIENT sends HTTP request
POST /api/reservations
{
  "roomId": 1,
  "checkInDate": "2026-02-20",
  "checkOutDate": "2026-02-22"
}

// 2. CONTROLLER receives request (View → Controller)
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    @PostMapping
    public ResponseEntity<ReservationDTO> createReservation(
        @RequestBody ReservationRequestDTO request) {
        // Validation & mapping
        Reservation entity = mapper.toEntity(request);
        
        // Call service (Controller → Model)
        Reservation saved = reservationService.create(entity);
        
        // Map to DTO (Model → View)
        ReservationDTO response = mapper.toDTO(saved);
        
        // Return response (Controller → View)
        return ResponseEntity.created(...).body(response);
    }
}

// 3. SERVICE handles business logic (Model)
@Service
public class ReservationService {
    public Reservation create(Reservation reservation) {
        // Business logic
        validateReservation(reservation);
        checkRoomAvailability(reservation);
        calculateTotalPrice(reservation);
        
        // Persist (Model → Data)
        return reservationRepository.save(reservation);
    }
}

// 4. REPOSITORY accesses data (Data layer)
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findConflictingReservations(Long roomId, LocalDate checkIn, LocalDate checkOut);
}

// 5. RESPONSE returned to client (Data → Model → View → Client)
{
  "id": 1,
  "roomId": 1,
  "status": "CONFIRMED",
  "totalPrice": 400.00
}
```

---

## 2. DAO Pattern (Data Access Object)

### Purpose
Encapsulates database access logic, providing an abstraction layer between business logic and data persistence.

### Implementation
Spring Data JPA implements DAO pattern via Repository interfaces.

### Repository Interfaces

**Location**: `src/main/java/com/oceanview/reservation/repository/`

```
├── RoleRepository.java
├── UserRepository.java
├── RoomRepository.java
├── ReservationRepository.java
└── RoomRatingRepository.java
```

### DAO Pattern Structure

```java
// DAO Interface (Abstract contract)
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    // Basic CRUD (inherited from JpaRepository)
    // - save(), findById(), findAll(), delete()
    
    // Custom queries (DAO-specific)
    @Query("""
        SELECT r FROM Room r 
        WHERE r.status = 'AVAILABLE' 
        AND r.capacity >= :capacity
        AND r.pricePerNight <= :maxPrice
        ORDER BY r.pricePerNight ASC
    """)
    List<Room> findAvailableRooms(
        @Param("capacity") Integer capacity,
        @Param("maxPrice") BigDecimal maxPrice,
        Pageable pageable
    );
    
    // Conflict detection
    @Query("""
        SELECT r FROM Reservation r 
        WHERE r.room.id = :roomId 
        AND r.status IN ('CONFIRMED', 'CHECKED_IN')
        AND (r.checkInDate < :checkOut AND r.checkOutDate > :checkIn)
    """)
    List<Reservation> findConflictingReservations(
        @Param("roomId") Long roomId,
        @Param("checkIn") LocalDate checkIn,
        @Param("checkOut") LocalDate checkOut
    );
}

// DAO Usage in Service
@Service
public class RoomService {
    private final RoomRepository roomRepository;
    
    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }
    
    public List<Room> searchAvailableRooms(Integer capacity, BigDecimal maxPrice) {
        return roomRepository.findAvailableRooms(capacity, maxPrice, 
            PageRequest.of(0, 20, Sort.by("pricePerNight").ascending()));
    }
    
    public Room getRoomById(Long roomId) {
        return roomRepository.findById(roomId)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
    }
}
```

### DAO Pattern Benefits
✅ **Abstraction** - Database details hidden from service layer  
✅ **Reusability** - DAO can be used by multiple services  
✅ **Testability** - Easy to mock for unit tests  
✅ **Maintainability** - Changes to DB queries only in one place  
✅ **Flexibility** - Can switch implementations without changing services  

---

## 3. Singleton Pattern

### Purpose
Ensures a class has only one instance and provides a global point of access to it.

### Use Cases in Project
1. **Configuration Classes** - Single instance for app-wide settings
2. **Service Instances** - Spring manages singletons automatically
3. **Logger Instances** - Single logging configuration
4. **Connection Pools** - Single database connection pool

### Implementation Locations

#### 3.1 Configuration Classes (Singleton)

**Location**: `src/main/java/com/oceanview/reservation/config/`

```
├── SecurityConfig.java        (Spring Security singleton)
├── JpaConfig.java             (JPA/Hibernate singleton)
├── AppConfig.java             (Application configuration singleton)
└── CorsConfig.java            (CORS singleton)
```

**Example: SecurityConfig.java**

```java
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    // Singleton instance (Spring manages this)
    private static SecurityConfig instance;
    
    // Beans are singletons by default in Spring
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);  // Singleton
    }
    
    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();  // Singleton
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            // Configuration
            .build();  // Single instance
    }
}
```

#### 3.2 Service Singletons

**Example: AuthenticationService.java**

```java
@Service  // Singleton by default in Spring
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    // Spring instantiates this ONCE per application
    public AuthenticationService(UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    public AuthResponse authenticate(String email, String password) {
        // Shared instance serves all requests
        return new AuthResponse(/* ... */);
    }
}
```

#### 3.3 Logger Singleton

```java
public class UserService {
    // Singleton logger instance
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    public void createUser(User user) {
        logger.info("Creating user: {}", user.getEmail());  // Shared instance
    }
}
```

### Spring Manages Singletons
```
By default, Spring beans are singletons:

@Component   // Singleton
@Service     // Singleton
@Repository  // Singleton
@Configuration  // Singleton

Scope.SINGLETON is default for all beans
```

---

## 4. Factory Pattern

### Purpose
Creates objects without specifying exact classes, providing flexibility in object instantiation.

### Implementation Locations

#### 4.1 Room Type Factory

**Location**: `src/main/java/com/oceanview/reservation/factory/`

```java
// Factory Interface
public interface RoomTypeFactory {
    Room createRoom(String roomType, Integer capacity, BigDecimal price);
}

// Concrete Factory Implementation
@Component
public class RoomTypeFactoryImpl implements RoomTypeFactory {
    
    @Override
    public Room createRoom(String roomType, Integer capacity, BigDecimal price) {
        Room room;
        
        switch (roomType.toUpperCase()) {
            case "STANDARD":
                room = new Room();
                room.setRoomType("STANDARD");
                room.setCapacity(capacity);
                room.setPricePerNight(price);
                room.setAmenities("Basic bed, TV, WiFi");
                room.setDescription("Standard room for budget travelers");
                break;
                
            case "DELUXE":
                room = new Room();
                room.setRoomType("DELUXE");
                room.setCapacity(capacity);
                room.setPricePerNight(price.multiply(BigDecimal.valueOf(1.5)));
                room.setAmenities("King bed, TV, WiFi, Mini bar, Balcony");
                room.setDescription("Deluxe room with premium amenities");
                break;
                
            case "SUITE":
                room = new Room();
                room.setRoomType("SUITE");
                room.setCapacity(capacity + 2);
                room.setPricePerNight(price.multiply(BigDecimal.valueOf(2.5)));
                room.setAmenities("Multiple rooms, Jacuzzi, Kitchen, WiFi, Premium service");
                room.setDescription("Luxury suite with complete amenities");
                break;
                
            default:
                throw new IllegalArgumentException("Unknown room type: " + roomType);
        }
        
        room.setStatus("AVAILABLE");
        room.setCreatedAt(LocalDateTime.now());
        room.setUpdatedAt(LocalDateTime.now());
        
        return room;
    }
}

// Factory Usage in Service
@Service
public class RoomService {
    private final RoomTypeFactory roomFactory;
    private final RoomRepository roomRepository;
    
    public RoomService(RoomTypeFactory roomFactory, RoomRepository roomRepository) {
        this.roomFactory = roomFactory;
        this.roomRepository = roomRepository;
    }
    
    public Room createRoomByType(String roomType, Integer capacity, BigDecimal price) {
        // Factory creates appropriate room type
        Room room = roomFactory.createRoom(roomType, capacity, price);
        
        // Persist
        return roomRepository.save(room);
    }
}
```

#### 4.2 Reservation Factory

**Location**: `src/main/java/com/oceanview/reservation/factory/`

```java
@Component
public class ReservationFactory {
    
    public Reservation createReservation(User user, Room room, 
                                        LocalDate checkIn, LocalDate checkOut) {
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setRoom(room);
        reservation.setCheckInDate(checkIn);
        reservation.setCheckOutDate(checkOut);
        reservation.setStatus("PENDING");
        reservation.setCreatedAt(LocalDateTime.now());
        reservation.setUpdatedAt(LocalDateTime.now());
        
        // Calculate total price
        long days = ChronoUnit.DAYS.between(checkIn, checkOut);
        BigDecimal totalPrice = room.getPricePerNight()
            .multiply(BigDecimal.valueOf(days));
        reservation.setTotalPrice(totalPrice);
        
        return reservation;
    }
}
```

### Factory Pattern Benefits
✅ **Flexibility** - Easy to add new room types  
✅ **Encapsulation** - Object creation logic centralized  
✅ **Loose Coupling** - Services don't know about room type specifics  
✅ **Testability** - Easy to mock factory in tests  

---

## 5. DTO Pattern (Data Transfer Object)

### Purpose
Transfers data between layers without exposing internal entities, provides API contracts.

### Implementation Locations

**Location**: `src/main/java/com/oceanview/reservation/dto/`

```
├── AuthRequestDTO.java        (Request: Login credentials)
├── AuthResponseDTO.java       (Response: Token + user info)
├── UserDTO.java               (User transfer object)
├── RoomDTO.java               (Room transfer object)
├── ReservationDTO.java        (Reservation transfer object)
├── ReservationRequestDTO.java (Request: Create reservation)
├── ReservationResponseDTO.java (Response: Reservation details)
├── RatingDTO.java             (Rating transfer object)
└── ErrorDTO.java              (Error response object)
```

### DTO Examples

```java
// 1. Request DTO (Input validation)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequestDTO {
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    @NotNull(message = "Check-in date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkInDate;
    
    @NotNull(message = "Check-out date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkOutDate;
    
    @NotNull(message = "Number of guests is required")
    @Positive
    private Integer numberOfGuests;
    
    @Size(max = 500, message = "Notes must be 500 characters or less")
    private String specialRequests;
    
    // Validation: checkOutDate > checkInDate
    @AssertTrue(message = "Check-out date must be after check-in date")
    private boolean isValidDateRange() {
        return checkOutDate.isAfter(checkInDate);
    }
}

// 2. Response DTO (Output formatting)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDTO {
    private Long id;
    private Long roomId;
    private String roomNumber;
    private Long userId;
    private String userName;
    private String status;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkInDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate checkOutDate;
    
    private Integer numberOfGuests;
    private BigDecimal totalPrice;
    private String specialRequests;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;
}

// 3. DTO Mapper (Entity ↔ DTO conversion)
@Component
public class ReservationMapper {
    
    public ReservationResponseDTO toResponseDTO(Reservation entity) {
        return new ReservationResponseDTO(
            entity.getId(),
            entity.getRoom().getId(),
            entity.getRoom().getRoomNumber(),
            entity.getUser().getId(),
            entity.getUser().getEmail(),
            entity.getStatus(),
            entity.getCheckInDate(),
            entity.getCheckOutDate(),
            entity.getNumberOfGuests(),
            entity.getTotalPrice(),
            entity.getNotes(),
            entity.getCreatedAt()
        );
    }
    
    public Reservation toEntity(ReservationRequestDTO dto) {
        Reservation reservation = new Reservation();
        reservation.setCheckInDate(dto.getCheckInDate());
        reservation.setCheckOutDate(dto.getCheckOutDate());
        reservation.setNumberOfGuests(dto.getNumberOfGuests());
        reservation.setNotes(dto.getSpecialRequests());
        return reservation;
    }
}

// 4. Controller usage
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService service;
    private final ReservationMapper mapper;
    
    @PostMapping
    public ResponseEntity<ReservationResponseDTO> create(
        @Valid @RequestBody ReservationRequestDTO request) {
        
        // DTO → Entity
        Reservation reservation = mapper.toEntity(request);
        
        // Business logic
        Reservation saved = service.create(reservation);
        
        // Entity → DTO
        ReservationResponseDTO response = mapper.toResponseDTO(saved);
        
        return ResponseEntity.created(...).body(response);
    }
}
```

### DTO Pattern Benefits
✅ **Security** - Don't expose internal entities  
✅ **Flexibility** - API contract independent of entity structure  
✅ **Validation** - Request validation at API boundary  
✅ **Performance** - Only send necessary fields  
✅ **Versioning** - Easy to version API responses  

---

## 6. Builder Pattern

### Purpose
Constructs complex objects step-by-step, making code more readable and flexible.

### Implementation Location

**Location**: `src/main/java/com/oceanview/reservation/builder/`

```
├── ReservationBuilder.java
├── RoomBuilder.java
└── UserBuilder.java
```

### Builder Examples

```java
// 1. Reservation Builder (for complex object creation)
public class ReservationBuilder {
    private Long userId;
    private Long roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfGuests;
    private String status = "PENDING";
    private String notes;
    private BigDecimal totalPrice;
    
    public ReservationBuilder(Long userId, Long roomId) {
        this.userId = userId;
        this.roomId = roomId;
    }
    
    public ReservationBuilder checkIn(LocalDate date) {
        this.checkInDate = date;
        return this;
    }
    
    public ReservationBuilder checkOut(LocalDate date) {
        this.checkOutDate = date;
        return this;
    }
    
    public ReservationBuilder guests(Integer count) {
        this.numberOfGuests = count;
        return this;
    }
    
    public ReservationBuilder notes(String notes) {
        this.notes = notes;
        return this;
    }
    
    public ReservationBuilder status(String status) {
        this.status = status;
        return this;
    }
    
    public ReservationBuilder totalPrice(BigDecimal price) {
        this.totalPrice = price;
        return this;
    }
    
    public Reservation build() {
        // Validation
        if (checkOutDate.isBefore(checkInDate)) {
            throw new IllegalArgumentException("Check-out must be after check-in");
        }
        if (numberOfGuests <= 0) {
            throw new IllegalArgumentException("Guest count must be positive");
        }
        if (totalPrice == null) {
            calculateTotalPrice();
        }
        
        // Build entity
        Reservation reservation = new Reservation();
        reservation.setUser(new User());
        reservation.getUser().setId(userId);
        reservation.setRoom(new Room());
        reservation.getRoom().setId(roomId);
        reservation.setCheckInDate(checkInDate);
        reservation.setCheckOutDate(checkOutDate);
        reservation.setNumberOfGuests(numberOfGuests);
        reservation.setStatus(status);
        reservation.setNotes(notes);
        reservation.setTotalPrice(totalPrice);
        reservation.setCreatedAt(LocalDateTime.now());
        reservation.setUpdatedAt(LocalDateTime.now());
        
        return reservation;
    }
    
    private void calculateTotalPrice() {
        // Calculate based on room price and nights
        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        // totalPrice = room.pricePerNight * nights
    }
}

// 2. Builder Usage in Service
@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    
    public Reservation createReservation(Long userId, Long roomId, 
                                        LocalDate checkIn, LocalDate checkOut,
                                        Integer guests, String notes) {
        // Use builder for complex object creation
        Reservation reservation = new ReservationBuilder(userId, roomId)
            .checkIn(checkIn)
            .checkOut(checkOut)
            .guests(guests)
            .notes(notes)
            .totalPrice(calculatePrice(roomId, checkIn, checkOut))
            .build();
        
        return reservationRepository.save(reservation);
    }
    
    private BigDecimal calculatePrice(Long roomId, LocalDate checkIn, LocalDate checkOut) {
        Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
    }
}

// 3. Alternative: Using Lombok @Builder
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBuilder {
    private String email;
    private String password;
    private Long roleId;
    private Boolean isActive = true;
}

// Usage:
User user = User.builder()
    .email("user@example.com")
    .password(User.hashPassword("password123"))
    .roleId(1L)
    .isActive(true)
    .build();
```

### Builder Pattern Benefits
✅ **Readability** - Clear, fluent API  
✅ **Flexibility** - Optional parameters easy to handle  
✅ **Immutability** - Can enforce immutable objects  
✅ **Validation** - Centralized validation in build()  
✅ **Maintainability** - Easy to add new parameters  

---

## 7. Strategy Pattern

### Purpose
Defines a family of algorithms, encapsulates each one, and makes them interchangeable.

### Implementation Location

**Location**: `src/main/java/com/oceanview/reservation/strategy/`

```
├── PricingStrategy.java         (Interface)
├── StandardPricingStrategy.java  (Basic pricing)
├── LoyaltyPricingStrategy.java   (Discount for loyal guests)
└── SeasonalPricingStrategy.java  (Seasonal adjustments)
```

### Strategy Examples

```java
// 1. Strategy Interface
public interface PricingStrategy {
    BigDecimal calculatePrice(Reservation reservation, Room room);
}

// 2. Concrete Strategies
@Component
public class StandardPricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(Reservation reservation, Room room) {
        long nights = ChronoUnit.DAYS.between(
            reservation.getCheckInDate(),
            reservation.getCheckOutDate()
        );
        return room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
    }
}

@Component
public class LoyaltyPricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(Reservation reservation, Room room) {
        // Get base price
        StandardPricingStrategy baseStrategy = new StandardPricingStrategy();
        BigDecimal basePrice = baseStrategy.calculatePrice(reservation, room);
        
        // Apply 10% loyalty discount
        BigDecimal discount = basePrice.multiply(BigDecimal.valueOf(0.10));
        return basePrice.subtract(discount);
    }
}

@Component
public class SeasonalPricingStrategy implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(Reservation reservation, Room room) {
        long nights = ChronoUnit.DAYS.between(
            reservation.getCheckInDate(),
            reservation.getCheckOutDate()
        );
        
        BigDecimal basePrice = room.getPricePerNight();
        
        // Apply seasonal multiplier
        LocalDate date = reservation.getCheckInDate();
        if (isHighSeason(date)) {
            basePrice = basePrice.multiply(BigDecimal.valueOf(1.5));  // 50% increase
        } else if (isLowSeason(date)) {
            basePrice = basePrice.multiply(BigDecimal.valueOf(0.8));  // 20% decrease
        }
        
        return basePrice.multiply(BigDecimal.valueOf(nights));
    }
    
    private boolean isHighSeason(LocalDate date) {
        // Summer and holidays
        return (date.getMonthValue() >= 6 && date.getMonthValue() <= 8) ||
               date.getMonthValue() == 12;
    }
    
    private boolean isLowSeason(LocalDate date) {
        // Winter off-season
        return (date.getMonthValue() >= 1 && date.getMonthValue() <= 3);
    }
}

// 3. Service using strategies
@Service
public class PricingService {
    private final Map<String, PricingStrategy> strategies;
    
    public PricingService(StandardPricingStrategy standardStrategy,
                         LoyaltyPricingStrategy loyaltyStrategy,
                         SeasonalPricingStrategy seasonalStrategy) {
        this.strategies = new HashMap<>();
        strategies.put("STANDARD", standardStrategy);
        strategies.put("LOYALTY", loyaltyStrategy);
        strategies.put("SEASONAL", seasonalStrategy);
    }
    
    public BigDecimal calculatePrice(String strategyType, 
                                    Reservation reservation, 
                                    Room room) {
        PricingStrategy strategy = strategies.get(strategyType);
        if (strategy == null) {
            strategy = strategies.get("STANDARD");
        }
        return strategy.calculatePrice(reservation, room);
    }
}

// 4. Controller usage
@RestController
@RequestMapping("/api/pricing")
public class PricingController {
    private final PricingService pricingService;
    
    @PostMapping("/calculate")
    public ResponseEntity<PriceCalculationDTO> calculatePrice(
        @RequestParam String strategyType,
        @RequestBody ReservationRequestDTO request) {
        
        // Build reservation
        Reservation reservation = /* ... */;
        Room room = /* ... */;
        
        // Apply strategy
        BigDecimal price = pricingService.calculatePrice(
            strategyType, reservation, room);
        
        return ResponseEntity.ok(new PriceCalculationDTO(price));
    }
}
```

### Strategy Pattern Benefits
✅ **Flexibility** - Easy to switch pricing strategies  
✅ **Extensibility** - Add new strategies without changing existing code  
✅ **Testability** - Each strategy can be tested independently  
✅ **Runtime Selection** - Choose strategy at runtime  

---

## Design Patterns Summary Table

| Pattern | Purpose | Location | Usage |
|---------|---------|----------|-------|
| **MVC** | Separation of concerns | Controller → Service → Repository | All layers |
| **DAO** | Data access abstraction | `repository/` | Database operations |
| **Singleton** | Single instance | `config/`, `@Service` | Config, services |
| **Factory** | Object creation | `factory/` | Room/Reservation creation |
| **DTO** | Layer boundary transfer | `dto/` | API requests/responses |
| **Builder** | Complex object construction | `builder/` | Reservation creation |
| **Strategy** | Algorithm encapsulation | `strategy/` | Pricing calculations |

---

## Implementation Checklist

### Phase 2-4 (Repository, Service, Controller Layers)

- [ ] **MVC Pattern**
  - [ ] Entity classes defined (✅ DONE - Phase 1)
  - [ ] Controller layer created
  - [ ] DTO classes created
  - [ ] Service layer created
  - [ ] View layer configured

- [ ] **DAO Pattern**
  - [ ] Repository interfaces created
  - [ ] Custom @Query methods implemented
  - [ ] CRUD operations verified
  - [ ] Complex queries tested

- [ ] **Singleton Pattern**
  - [ ] SecurityConfig created
  - [ ] JpaConfig created
  - [ ] AppConfig created
  - [ ] Service singletons verified

- [ ] **Factory Pattern**
  - [ ] RoomTypeFactory implemented
  - [ ] ReservationFactory implemented
  - [ ] Factory usage in services
  - [ ] Factory tests written

- [ ] **DTO Pattern**
  - [ ] Request DTOs created
  - [ ] Response DTOs created
  - [ ] Mapper classes implemented
  - [ ] DTO validation annotations added

- [ ] **Builder Pattern**
  - [ ] ReservationBuilder implemented
  - [ ] RoomBuilder implemented
  - [ ] Builder usage in services
  - [ ] Builder tests written

- [ ] **Strategy Pattern**
  - [ ] PricingStrategy interface created
  - [ ] StandardPricingStrategy implemented
  - [ ] LoyaltyPricingStrategy implemented
  - [ ] SeasonalPricingStrategy implemented
  - [ ] Strategy usage in service

---

## Code Organization

### Final Project Structure with Patterns

```
src/main/java/com/oceanview/reservation/
│
├── model/                      (MVC - Model)
│   ├── Role.java
│   ├── User.java
│   ├── Room.java
│   ├── Reservation.java
│   └── RoomRating.java
│
├── repository/                 (DAO Pattern)
│   ├── RoleRepository.java
│   ├── UserRepository.java
│   ├── RoomRepository.java
│   ├── ReservationRepository.java
│   └── RoomRatingRepository.java
│
├── service/                    (MVC - Model & Singleton)
│   ├── AuthenticationService.java
│   ├── UserService.java
│   ├── RoomService.java
│   ├── ReservationService.java
│   ├── RatingService.java
│   └── PricingService.java     (Strategy Pattern)
│
├── controller/                 (MVC - Controller)
│   ├── AuthenticationController.java
│   ├── UserController.java
│   ├── RoomController.java
│   ├── ReservationController.java
│   └── RatingController.java
│
├── dto/                        (DTO Pattern & MVC - View)
│   ├── AuthRequestDTO.java
│   ├── AuthResponseDTO.java
│   ├── UserDTO.java
│   ├── RoomDTO.java
│   ├── ReservationDTO.java
│   ├── ReservationRequestDTO.java
│   ├── ReservationResponseDTO.java
│   ├── RatingDTO.java
│   ├── PriceCalculationDTO.java
│   └── ReservationMapper.java
│
├── factory/                    (Factory Pattern)
│   ├── RoomTypeFactory.java
│   ├── RoomTypeFactoryImpl.java
│   └── ReservationFactory.java
│
├── builder/                    (Builder Pattern)
│   ├── ReservationBuilder.java
│   ├── RoomBuilder.java
│   └── UserBuilder.java
│
├── strategy/                   (Strategy Pattern)
│   ├── PricingStrategy.java
│   ├── StandardPricingStrategy.java
│   ├── LoyaltyPricingStrategy.java
│   └── SeasonalPricingStrategy.java
│
├── config/                     (Singleton Pattern)
│   ├── SecurityConfig.java
│   ├── JpaConfig.java
│   ├── AppConfig.java
│   └── CorsConfig.java
│
├── exception/                  (Exception Handling)
│   ├── GlobalExceptionHandler.java
│   ├── InvalidReservationException.java
│   ├── ResourceNotFoundException.java
│   ├── AuthenticationException.java
│   ├── InvalidPaymentException.java
│   └── DataIntegrityException.java
│
├── util/                       (Utility Classes)
│   ├── DateValidator.java
│   ├── BillingCalculator.java
│   └── ReservationNumberGenerator.java
│
└── OceanViewReservationApplication.java
```

---

## Design Patterns Application Timeline

**Phase 2 (Feb 16-17)**: Repository layer (DAO Pattern)
**Phase 3 (Feb 17-19)**: Service layer (Singleton, Strategy patterns)
**Phase 4 (Feb 19-21)**: Controller layer (MVC, DTO patterns)
**Phase 5 (Feb 21-22)**: Complete Builder, Factory patterns

---

## Documentation Requirements

Each pattern implementation must include:

1. **Javadoc Comments**
   - Purpose of pattern
   - Design benefits
   - Usage instructions

2. **Code Examples**
   - Basic usage
   - Advanced usage
   - Testing examples

3. **Design Rationale**
   - Why this pattern
   - Alternatives considered
   - Trade-offs

---

## Next Steps

1. Review this guide in detail
2. Apply patterns during Phase 2-4 implementation
3. Maintain consistency across all layers
4. Document each pattern location
5. Create unit tests for pattern implementations

**STEP 7 Status**: 🔄 **IN PROGRESS**  
**Expected Completion**: When Phases 2-5 are complete  

