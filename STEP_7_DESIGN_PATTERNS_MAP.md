# STEP 7 - Design Patterns Location Map 🗺️

**Project**: Ocean View Reservation System  
**Purpose**: Map design patterns to specific locations in codebase  
**Date**: February 15, 2026  

---

## Pattern Location Reference

### 1. MVC Pattern Locations

#### Model Layer (Entity Classes)
**Location**: `src/main/java/com/oceanview/reservation/model/`

```
model/
├── Role.java                  (✅ PHASE 1 - Entity model)
├── User.java                  (✅ PHASE 1 - Entity model)
├── Room.java                  (✅ PHASE 1 - Entity model)
├── Reservation.java           (✅ PHASE 1 - Entity model)
└── RoomRating.java            (✅ PHASE 1 - Entity model)
```

**Pattern Application**:
```
M - Model (Entities)
V - View (DTOs)
C - Controller (REST endpoints)
```

#### View Layer (DTOs - Data Transfer Objects)
**Location**: `src/main/java/com/oceanview/reservation/dto/`

```
dto/
├── AuthRequestDTO.java         (Input: Login credentials)
├── AuthResponseDTO.java        (Output: Token + user info)
├── UserDTO.java                (Transfer: User data)
├── RoomDTO.java                (Transfer: Room data)
├── ReservationDTO.java         (Transfer: Reservation data)
├── ReservationRequestDTO.java  (Input: Create reservation)
├── ReservationResponseDTO.java (Output: Reservation response)
├── RatingDTO.java              (Transfer: Rating data)
├── PriceCalculationDTO.java    (Output: Price calculation)
├── BillingDTO.java             (Output: Billing info)
└── ReservationMapper.java      (Entity ↔ DTO mapping)
```

#### Controller Layer (Request Handlers)
**Location**: `src/main/java/com/oceanview/reservation/controller/`

```
controller/
├── AuthenticationController.java   (PHASE 4 - POST /api/auth/login)
├── UserController.java            (PHASE 4 - User management)
├── RoomController.java            (PHASE 4 - Room operations)
├── ReservationController.java      (PHASE 4 - Reservation CRUD)
├── RatingController.java          (PHASE 4 - Rating operations)
└── GlobalExceptionHandler.java    (PHASE 5 - Error handling)
```

**MVC Flow Examples**:

```
Example 1: User Login
┌─────────────────────────────────────────────┐
│ View: POST /api/auth/login (HTTP request)  │
│ Body: {"email": "user@example.com", ...}   │
└─────────────────────────────────────────────┘
              ↓ (JSON parsed)
┌─────────────────────────────────────────────┐
│ Controller: AuthenticationController        │
│ - Validates AuthRequestDTO                  │
│ - Calls AuthenticationService               │
│ - Maps response to AuthResponseDTO          │
└─────────────────────────────────────────────┘
              ↓
┌─────────────────────────────────────────────┐
│ Model: AuthenticationService (Service)      │
│ - Finds user in database                    │
│ - Verifies password (BCrypt)                │
│ - Generates JWT token                       │
│ - Returns authentication result             │
└─────────────────────────────────────────────┘
              ↓
┌─────────────────────────────────────────────┐
│ View: HTTP Response (JSON)                  │
│ Body: {"token": "jwt...", "user": {...}}   │
└─────────────────────────────────────────────┘
```

---

### 2. DAO Pattern Locations

#### Repository Layer (Data Access Objects)
**Location**: `src/main/java/com/oceanview/reservation/repository/`

```
repository/
├── RoleRepository.java
│   Methods:
│   ├── findByName(String name)
│   └── findById(Long id)
│
├── UserRepository.java
│   Methods:
│   ├── findByEmail(String email)
│   ├── findById(Long id)
│   ├── findByRoleId(Long roleId)
│   └── findByIsActiveTrue()
│
├── RoomRepository.java
│   Methods:
│   ├── findAvailableRooms(Integer capacity, BigDecimal maxPrice, Pageable)
│   ├── findByRoomNumber(String roomNumber)
│   ├── findByStatus(String status)
│   └── findById(Long id)
│
├── ReservationRepository.java
│   Methods:
│   ├── findConflictingReservations(Long roomId, LocalDate checkIn, LocalDate checkOut)
│   ├── findByUserId(Long userId, Pageable)
│   ├── findByRoomId(Long roomId)
│   ├── findByStatus(String status)
│   └── findById(Long id)
│
└── RoomRatingRepository.java
    Methods:
    ├── findByReservationId(Long reservationId)
    ├── findAverageRatingByRoomId(Long roomId)
    └── findById(Long id)
```

**DAO Usage Pattern**:

```java
// Service layer uses DAO (Repository)
@Service
public class RoomService {
    private final RoomRepository roomRepository;  // DAO
    
    public List<Room> searchRooms(Integer capacity, BigDecimal maxPrice) {
        // DAO encapsulates database access
        return roomRepository.findAvailableRooms(
            capacity, maxPrice, PageRequest.of(0, 20)
        );
    }
}
```

**Benefits of DAO Pattern**:
- ✅ Database queries centralized
- ✅ Easy to change queries without affecting services
- ✅ Simple to mock for testing
- ✅ Consistent data access interface

---

### 3. Singleton Pattern Locations

#### Configuration Classes (Spring Manages Singletons)
**Location**: `src/main/java/com/oceanview/reservation/config/`

```
config/
│
├── SecurityConfig.java
│   ├── @Configuration (Singleton)
│   ├── passwordEncoder() @Bean (Singleton)
│   ├── authenticationManager() @Bean (Singleton)
│   ├── securityFilterChain() @Bean (Singleton)
│   └── corsConfigurationSource() @Bean (Singleton)
│
├── JpaConfig.java
│   ├── @Configuration (Singleton)
│   └── Various JPA beans (Singleton)
│
├── AppConfig.java
│   ├── @Configuration (Singleton)
│   └── Application-wide beans (Singleton)
│
└── CorsConfig.java
    ├── @Configuration (Singleton)
    └── CORS beans (Singleton)
```

#### Service Singletons
**Location**: `src/main/java/com/oceanview/reservation/service/`

```
service/
├── AuthenticationService.java
│   └── @Service (Singleton by default)
│       - Instantiated once per application
│       - Shared across all requests
│       - Dependencies injected once
│
├── UserService.java
│   └── @Service (Singleton by default)
│
├── RoomService.java
│   └── @Service (Singleton by default)
│
├── ReservationService.java
│   └── @Service (Singleton by default)
│
├── RatingService.java
│   └── @Service (Singleton by default)
│
└── PricingService.java
    └── @Service (Singleton by default)
```

**Spring Singleton Management**:

```java
// Spring creates these as singletons by default:
@Component      // Singleton
@Service        // Singleton
@Repository     // Singleton
@Configuration  // Singleton

// Singleton scope can be explicitly set:
@Bean
@Scope(BeanDefinition.SCOPE_SINGLETON)  // Default
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(10);
}
```

**Singleton Instance Lifecycle**:

```
Application Start
    ↓
Spring instantiates singleton beans
    ↓
Spring maintains single instance in singleton scope
    ↓
All requests use same instance
    ↓
Application Shutdown
    ↓
Spring destroys singleton instances
```

---

### 4. Factory Pattern Locations

#### Factory Classes
**Location**: `src/main/java/com/oceanview/reservation/factory/`

```
factory/
│
├── RoomTypeFactory.java
│   Interface defining room creation contract
│   Method: createRoom(String roomType, Integer capacity, BigDecimal price)
│
├── RoomTypeFactoryImpl.java
│   ├── Creates STANDARD rooms
│   ├── Creates DELUXE rooms
│   ├── Creates SUITE rooms
│   └── Returns fully configured Room objects
│
├── ReservationFactory.java
│   ├── Creates Reservation objects
│   ├── Handles complex initialization
│   ├── Calculates total price
│   └── Sets default values
│
└── UserFactory.java
    ├── Creates User objects
    ├── Hashes passwords
    ├── Assigns default roles
    └── Sets audit timestamps
```

**Factory Usage Locations**:

```
Factory ← Service Layer
    ├── RoomService.createRoomByType()
    │   └── Uses RoomTypeFactory.createRoom()
    │
    └── ReservationService.createReservation()
        └── Uses ReservationFactory.createReservation()
```

**Factory Pattern Example Flow**:

```java
// Service receives request
@PostMapping("/rooms")
public ResponseEntity<RoomDTO> createRoom(
    @RequestBody RoomCreationRequest request) {
    
    // Service delegates to factory
    Room room = roomFactory.createRoom(
        request.getType(),      // "STANDARD", "DELUXE", "SUITE"
        request.getCapacity(),  // 2, 4, 6
        request.getPrice()      // BigDecimal
    );
    // Factory handles all type-specific logic
    
    // Service persists
    return roomRepository.save(room);
}
```

**Room Type Factory Logic**:

```
Input: type = "DELUXE", capacity = 2, price = $150
    ↓
Factory.createRoom()
    ├── Check type
    ├── Apply type-specific configuration
    │   ├── Amenities: "King bed, TV, WiFi, Mini bar, Balcony"
    │   ├── Price multiplier: 1.5x = $225
    │   └── Description: "Deluxe room with premium amenities"
    ├── Set common properties
    │   ├── Status: "AVAILABLE"
    │   ├── Timestamps: Now
    │   └── Validation: OK
    └── Return configured Room object
    ↓
Output: Room object ready for persistence
```

---

### 5. DTO Pattern Locations

#### DTO Classes and Mappers
**Location**: `src/main/java/com/oceanview/reservation/dto/`

```
dto/
│
├─── REQUEST DTOs (Input validation)
│    ├── AuthRequestDTO.java
│    ├── ReservationRequestDTO.java
│    ├── RoomCreationRequest.java
│    └── UserRegistrationRequest.java
│
├─── RESPONSE DTOs (Output formatting)
│    ├── AuthResponseDTO.java
│    ├── ReservationResponseDTO.java
│    ├── RoomDTO.java
│    ├── UserDTO.java
│    ├── RatingDTO.java
│    ├── PriceCalculationDTO.java
│    └── BillingDTO.java
│
└─── MAPPERS (Entity ↔ DTO conversion)
     ├── ReservationMapper.java
     ├── RoomMapper.java
     ├── UserMapper.java
     └── RatingMapper.java
```

**DTO Usage Flow**:

```
Client HTTP Request (JSON)
    ↓
    └─→ Spring deserializes to RequestDTO
    
    Request DTO validation (@Valid annotations)
    
    Mapper converts RequestDTO → Entity
    
    Service handles business logic with Entity
    
    Service result (Entity) → Mapper converts → ResponseDTO
    
    ResponseDTO serialized → JSON
    
    Client HTTP Response (JSON)
```

**DTO Protection Example**:

```java
// Entity exposes internal details
@Entity
public class User {
    private String password;              // DON'T expose
    private Boolean isActive;             // DON'T expose
    private LocalDateTime createdAt;      // DON'T expose
    private LocalDateTime updatedAt;      // DON'T expose
    private String role;                  // Expose as role name
}

// DTO hides sensitive fields
@Data
public class UserDTO {
    private Long id;
    private String email;
    private String name;
    private String role;                  // Safe to expose
    // Password NOT included
    // isActive NOT included
    // timestamps NOT included
}
```

---

### 6. Builder Pattern Locations

#### Builder Classes
**Location**: `src/main/java/com/oceanview/reservation/builder/`

```
builder/
│
├── ReservationBuilder.java
│   ├── Constructor(userId, roomId)
│   ├── checkIn(LocalDate) → ReservationBuilder
│   ├── checkOut(LocalDate) → ReservationBuilder
│   ├── guests(Integer) → ReservationBuilder
│   ├── notes(String) → ReservationBuilder
│   ├── status(String) → ReservationBuilder
│   ├── totalPrice(BigDecimal) → ReservationBuilder
│   └── build() → Reservation (with validation)
│
├── RoomBuilder.java
│   ├── roomNumber(String) → RoomBuilder
│   ├── roomType(String) → RoomBuilder
│   ├── capacity(Integer) → RoomBuilder
│   ├── price(BigDecimal) → RoomBuilder
│   ├── amenities(String) → RoomBuilder
│   └── build() → Room
│
└── UserBuilder.java
    ├── email(String) → UserBuilder
    ├── password(String) → UserBuilder
    ├── role(Role) → UserBuilder
    ├── isActive(Boolean) → UserBuilder
    └── build() → User
```

**Builder Usage in Service**:

```
Service method receives request
    ↓
Create Builder instance
    ↓
Chain builder methods (fluent API)
    ├── .checkIn(date)
    ├── .checkOut(date)
    ├── .guests(count)
    └── .notes(text)
    ↓
Call build()
    ├── Validates object
    ├── Throws exception if invalid
    └── Returns constructed object
    ↓
Service uses constructed object
```

**Builder Example Flow**:

```java
// Instead of:
Reservation reservation = new Reservation();
reservation.setUserId(1L);
reservation.setRoomId(5L);
reservation.setCheckInDate(LocalDate.of(2026, 2, 20));
reservation.setCheckOutDate(LocalDate.of(2026, 2, 22));
reservation.setNumberOfGuests(2);
reservation.setTotalPrice(new BigDecimal("400.00"));
// ... many more setter calls

// Use Builder:
Reservation reservation = new ReservationBuilder(1L, 5L)
    .checkIn(LocalDate.of(2026, 2, 20))
    .checkOut(LocalDate.of(2026, 2, 22))
    .guests(2)
    .totalPrice(new BigDecimal("400.00"))
    .build();
```

---

### 7. Strategy Pattern Locations

#### Strategy Interfaces and Implementations
**Location**: `src/main/java/com/oceanview/reservation/strategy/`

```
strategy/
│
├── PricingStrategy.java (Interface)
│   └── calculatePrice(Reservation, Room) → BigDecimal
│
├── StandardPricingStrategy.java
│   ├── @Component (Singleton)
│   └── basePrice * nights
│
├── LoyaltyPricingStrategy.java
│   ├── @Component (Singleton)
│   └── basePrice * nights * 0.90 (10% discount)
│
└── SeasonalPricingStrategy.java
    ├── @Component (Singleton)
    └── adjustedPrice * nights (seasonal multiplier)
```

**Strategy Usage in PricingService**:

```java
@Service
public class PricingService {
    private final Map<String, PricingStrategy> strategies;
    
    public BigDecimal calculatePrice(
        String strategyType,
        Reservation reservation,
        Room room) {
        
        // Select strategy at runtime
        PricingStrategy strategy = strategies.get(strategyType);
        if (strategy == null) {
            strategy = strategies.get("STANDARD");  // Default
        }
        
        // Execute strategy
        return strategy.calculatePrice(reservation, room);
    }
}
```

**Strategy Selection Logic**:

```
User requests pricing
    ↓
Determine user type
    ├── New user → StandardPricingStrategy
    ├── Loyal user (10+ stays) → LoyaltyPricingStrategy
    └── Booking during peak season → SeasonalPricingStrategy
    ↓
Retrieve selected strategy from map
    ↓
Execute strategy.calculatePrice()
    ↓
Return calculated price
```

---

## Complete Pattern Reference Table

| Pattern | Purpose | Location | Files | Scope |
|---------|---------|----------|-------|-------|
| MVC | Layer separation | model/, controller/, dto/, service/ | 5+ | Application-wide |
| DAO | Data access | repository/ | 5 interfaces | Database operations |
| Singleton | Single instance | config/, @Service | 10+ | Spring beans |
| Factory | Object creation | factory/ | 3 | Room/Reservation creation |
| DTO | API boundary | dto/ | 12+ | HTTP requests/responses |
| Builder | Complex objects | builder/ | 3 | Reservation/Room creation |
| Strategy | Algorithm selection | strategy/ | 4 | Pricing calculations |

---

## Implementation Order

### Phase 2 (Feb 16-17)
- [ ] DAO Pattern (Repository interfaces)
- [ ] MVC Pattern (Repository layer)

### Phase 3 (Feb 17-19)
- [ ] Singleton Pattern (Config classes)
- [ ] Strategy Pattern (Pricing strategies)
- [ ] MVC Pattern (Service layer)
- [ ] DAO Pattern (Repository usage)

### Phase 4 (Feb 19-21)
- [ ] MVC Pattern (Controller layer)
- [ ] DTO Pattern (Request/Response DTOs)
- [ ] Factory Pattern (Room/Reservation creation)
- [ ] MVC Pattern (View layer / DTOs)

### Phase 5 (Feb 21-22)
- [ ] Builder Pattern (Object construction)
- [ ] Complete pattern documentation
- [ ] Pattern testing

---

## Pattern Cross-References

```
When implementing ReservationService (Phase 3):
├── Uses DAO Pattern (ReservationRepository)
├── Uses Singleton Pattern (@Service)
├── Uses Strategy Pattern (PricingService)
└── Creates via Builder Pattern (ReservationBuilder)

When implementing ReservationController (Phase 4):
├── Uses MVC Pattern (@RestController)
├── Calls Service (Singleton)
├── Maps Entity to DTO (DTO Pattern)
└── Returns ResponseEntity

When searching available rooms:
├── Controller receives request (MVC)
├── Calls RoomService (Singleton)
├── Service uses RoomRepository (DAO)
├── Repository uses @Query (DAO)
├── Results mapped to RoomDTO (DTO Pattern)
└── Returns to client (MVC)
```

---

## Next Steps

1. **Review** this pattern map thoroughly
2. **Reference** while implementing Phases 2-5
3. **Maintain** consistency across all implementations
4. **Document** each pattern location in code comments
5. **Test** pattern implementations thoroughly

**STEP 7 Documentation Status**: 🟢 **COMPLETE**  
**Implementation Status**: 🔄 **IN PROGRESS (Phases 2-5)**  

