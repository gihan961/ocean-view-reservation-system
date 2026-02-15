# STEP 7 - Design Patterns Implementation Checklist ✅

**Project**: Ocean View Reservation System  
**Purpose**: Developer checklist for applying design patterns  
**Date**: February 15, 2026  

---

## Quick Reference Checklist

### Before Each Implementation Phase

- [ ] Read STEP_7_DESIGN_PATTERNS_GUIDE.md
- [ ] Review STEP_7_DESIGN_PATTERNS_MAP.md
- [ ] Understand patterns for current phase
- [ ] Check code examples provided
- [ ] Plan pattern application strategy

---

## Phase 2: Repository Layer (Feb 16-17)

### DAO Pattern Implementation

**RoleRepository**:
- [ ] Extend JpaRepository<Role, Long>
- [ ] Implement findByName(String name)
- [ ] Add @Query method for findByNameIgnoreCase(String name)
- [ ] Add Javadoc comments explaining DAO pattern use
- [ ] Write unit tests for repository methods
- [ ] Verify Spring Data JPA auto-configuration

**UserRepository**:
- [ ] Extend JpaRepository<User, Long>
- [ ] Implement findByEmail(String email)
- [ ] Add @Query for findActiveUsers()
- [ ] Add @Query for findByRoleId(Long roleId)
- [ ] Document DAO pattern application
- [ ] Test complex queries
- [ ] Verify pagination support

**RoomRepository**:
- [ ] Extend JpaRepository<Room, Long>
- [ ] Implement findAvailableRooms(@Param...) with @Query
- [ ] Implement findByStatus(String status)
- [ ] Add Pageable parameter support
- [ ] Document all custom queries
- [ ] Test availability filtering
- [ ] Test pagination/sorting

**ReservationRepository**:
- [ ] Extend JpaRepository<Reservation, Long>
- [ ] Implement findConflictingReservations(...) with @Query
- [ ] Implement findByUserId(Long userId, Pageable)
- [ ] Implement findByStatus(String status)
- [ ] Add date range filtering
- [ ] Document conflict detection query
- [ ] Test date overlap scenarios

**RoomRatingRepository**:
- [ ] Extend JpaRepository<RoomRating, Long>
- [ ] Implement findByReservationId(Long reservationId)
- [ ] Implement findAverageRatingByRoomId(Long roomId)
- [ ] Add aggregation functions
- [ ] Document rating calculations
- [ ] Test average rating computation

### MVC Pattern (Repository Layer)
- [ ] Model layer ready (✅ Phase 1)
- [ ] Repositories implement DAO pattern (current)
- [ ] Service layer framework ready (next phase)
- [ ] Document MVC flow for data access

---

## Phase 3: Service Layer (Feb 17-19)

### Singleton Pattern Implementation

**Configuration Classes**:

SecurityConfig:
- [ ] Create @Configuration class
- [ ] Mark as @EnableWebSecurity
- [ ] Create passwordEncoder() @Bean (Singleton)
- [ ] Create authenticationManager() @Bean (Singleton)
- [ ] Create securityFilterChain() @Bean (Singleton)
- [ ] Add Javadoc explaining Singleton usage
- [ ] Verify Spring instantiates once only

JpaConfig:
- [ ] Create @Configuration class
- [ ] Configure JPA properties
- [ ] Create transaction manager @Bean
- [ ] Create entity manager factory @Bean
- [ ] All beans marked as Singleton
- [ ] Document configuration singleton pattern

AppConfig:
- [ ] Create @Configuration class
- [ ] Define application-wide beans
- [ ] Create resource bundle beans
- [ ] Create converter beans
- [ ] All as Singleton scope
- [ ] Add bean lifecycle documentation

**Service Classes** (Singleton by default):

AuthenticationService:
- [ ] Mark as @Service (Singleton)
- [ ] Constructor-based dependency injection
- [ ] Verify single instance per application
- [ ] Add Javadoc: "Singleton service instance"
- [ ] Test Spring instantiation

UserService:
- [ ] Mark as @Service (Singleton)
- [ ] Inject UserRepository via constructor
- [ ] Inject PasswordEncoder (Singleton) via constructor
- [ ] Document Singleton pattern
- [ ] Verify dependency injection

RoomService:
- [ ] Mark as @Service (Singleton)
- [ ] Inject RoomRepository via constructor
- [ ] Use Factory Pattern for room creation
- [ ] Document Singleton & Factory patterns
- [ ] Test room type creation via factory

ReservationService:
- [ ] Mark as @Service (Singleton)
- [ ] Inject ReservationRepository via constructor
- [ ] Use Builder Pattern for complex reservations
- [ ] Use PricingService (Strategy pattern)
- [ ] Document all patterns used
- [ ] Test reservation creation flow

RatingService:
- [ ] Mark as @Service (Singleton)
- [ ] Inject RoomRatingRepository via constructor
- [ ] Document Singleton usage
- [ ] Test rating operations

### Strategy Pattern Implementation

PricingStrategy Interface:
- [ ] Create interface: calculatePrice(Reservation, Room) → BigDecimal
- [ ] Add Javadoc explaining Strategy pattern
- [ ] Define contract for implementations
- [ ] Document when strategies are used

StandardPricingStrategy:
- [ ] Implement PricingStrategy
- [ ] Mark as @Component (Singleton)
- [ ] Calculate: basePrice * nights
- [ ] Document formula
- [ ] Test calculation accuracy

LoyaltyPricingStrategy:
- [ ] Implement PricingStrategy
- [ ] Mark as @Component (Singleton)
- [ ] Calculate: basePrice * nights * 0.90 (10% discount)
- [ ] Apply only for loyal guests (10+ stays)
- [ ] Document discount rules
- [ ] Test loyalty discount

SeasonalPricingStrategy:
- [ ] Implement PricingStrategy
- [ ] Mark as @Component (Singleton)
- [ ] High season (Jun-Aug, Dec): +50%
- [ ] Low season (Jan-Mar): -20%
- [ ] Normal season: base price
- [ ] Document seasonal rules
- [ ] Test seasonal multipliers

PricingService:
- [ ] Create service using Strategy pattern
- [ ] Maintain Map<String, PricingStrategy>
- [ ] Inject all strategy implementations
- [ ] Implement strategy selection logic
- [ ] Document strategy selection
- [ ] Test strategy switching

### DAO Pattern Usage

- [ ] All services inject repositories
- [ ] Use repository methods in services
- [ ] Document repository usage patterns
- [ ] Test repository integration

### MVC Pattern (Service Layer)
- [ ] Service layer implements business logic
- [ ] Services use DAO (repositories)
- [ ] Services will be called by controllers
- [ ] Document MVC flow in services

---

## Phase 4: Controller Layer (Feb 19-21)

### MVC Pattern (Controller & View Layer)

**AuthenticationController**:
- [ ] Create @RestController class
- [ ] Map @PostMapping("/api/auth/login")
- [ ] Accept AuthRequestDTO
- [ ] Return AuthResponseDTO
- [ ] Validate input (@Valid annotation)
- [ ] Handle exceptions
- [ ] Add Javadoc explaining MVC role
- [ ] Test endpoint with HTTP requests

**UserController**:
- [ ] Create @RestController class
- [ ] Implement GET /api/users/{id}
- [ ] Implement POST /api/users (registration)
- [ ] Use DTO for requests/responses
- [ ] Add @PreAuthorize for RBAC
- [ ] Document MVC controller role
- [ ] Test all endpoints

**RoomController**:
- [ ] Create @RestController class
- [ ] Implement GET /api/rooms/available
- [ ] Implement GET /api/rooms/{id}
- [ ] Implement POST /api/rooms (admin)
- [ ] Use DTO for responses
- [ ] Add pagination support
- [ ] Document MVC pattern
- [ ] Test room operations

**ReservationController**:
- [ ] Create @RestController class
- [ ] Implement POST /api/reservations (create)
- [ ] Implement GET /api/reservations/{id}
- [ ] Implement GET /api/reservations (user's)
- [ ] Implement DELETE /api/reservations/{id} (cancel)
- [ ] Implement PUT /api/reservations/{id} (modify)
- [ ] Use DTO for requests/responses
- [ ] Add @PreAuthorize for authorization
- [ ] Document MVC flow
- [ ] Test all operations

**RatingController**:
- [ ] Create @RestController class
- [ ] Implement POST /api/ratings (create)
- [ ] Implement GET /api/ratings/room/{id}
- [ ] Use DTO for requests/responses
- [ ] Document MVC pattern
- [ ] Test rating operations

**GlobalExceptionHandler**:
- [ ] Create @ControllerAdvice class
- [ ] Handle InvalidReservationException
- [ ] Handle ResourceNotFoundException
- [ ] Handle AuthenticationException
- [ ] Handle InvalidPaymentException
- [ ] Return ErrorDTO
- [ ] Add Javadoc explaining error handling
- [ ] Test exception handling

### DTO Pattern Implementation

**Request DTOs** (Input Validation):

AuthRequestDTO:
- [ ] Create @Data @NoArgsConstructor @AllArgsConstructor
- [ ] Add email field with @Email validation
- [ ] Add password field with @NotBlank
- [ ] Document request structure
- [ ] Test validation

ReservationRequestDTO:
- [ ] Create request DTO
- [ ] Add roomId @NotNull validation
- [ ] Add checkInDate @NotNull validation
- [ ] Add checkOutDate @NotNull validation
- [ ] Add @AssertTrue for date validation
- [ ] Add numberOfGuests @Positive validation
- [ ] Document field requirements
- [ ] Test validation rules

**Response DTOs** (Output Formatting):

AuthResponseDTO:
- [ ] Create @Data class
- [ ] Add token field (JWT)
- [ ] Add user info fields
- [ ] Add createdAt timestamp
- [ ] Document response structure
- [ ] Test serialization

ReservationResponseDTO:
- [ ] Create response DTO
- [ ] Add id, roomId, userId fields
- [ ] Add dates, status fields
- [ ] Add totalPrice field
- [ ] Add timestamp fields
- [ ] Document all fields
- [ ] Test serialization

**Mapper Classes** (Entity ↔ DTO Conversion):

ReservationMapper:
- [ ] Create @Component class
- [ ] Implement toResponseDTO(Reservation)
- [ ] Implement toEntity(ReservationRequestDTO)
- [ ] Handle null checks
- [ ] Document mapping logic
- [ ] Test mapping accuracy

- [ ] Create mappers for all major DTOs
- [ ] Implement bidirectional conversions
- [ ] Document mapping in Javadoc
- [ ] Test all transformations

### Factory Pattern Implementation

**RoomTypeFactory**:
- [ ] Create interface RoomTypeFactory
- [ ] Create RoomTypeFactoryImpl @Component
- [ ] Implement createRoom(type, capacity, price)
- [ ] Handle STANDARD, DELUXE, SUITE types
- [ ] Apply type-specific configurations
- [ ] Document factory logic
- [ ] Test room type creation

- [ ] Use factory in RoomService
- [ ] Document factory usage in service
- [ ] Test factory integration

**ReservationFactory**:
- [ ] Create ReservationFactory @Component
- [ ] Implement createReservation(user, room, dates)
- [ ] Calculate total price
- [ ] Set default values
- [ ] Set timestamps
- [ ] Document factory logic
- [ ] Test reservation creation

- [ ] Use factory in ReservationService
- [ ] Document factory integration
- [ ] Test factory with various inputs

---

## Phase 5: Testing & Documentation (Feb 21-22)

### Builder Pattern Implementation

**ReservationBuilder**:
- [ ] Create ReservationBuilder class
- [ ] Implement constructor(userId, roomId)
- [ ] Implement checkIn(LocalDate)
- [ ] Implement checkOut(LocalDate)
- [ ] Implement guests(Integer)
- [ ] Implement notes(String)
- [ ] Implement totalPrice(BigDecimal)
- [ ] Implement build() with validation
- [ ] Add Javadoc for each method
- [ ] Document fluent API
- [ ] Test builder with valid inputs
- [ ] Test builder validation

**RoomBuilder**:
- [ ] Create RoomBuilder class
- [ ] Implement fluent methods
- [ ] Implement build() with validation
- [ ] Add Javadoc
- [ ] Document builder usage
- [ ] Test room building

**UserBuilder** (Optional - can use Lombok @Builder):
- [ ] Consider @Builder from Lombok
- [ ] Or create custom UserBuilder
- [ ] Document choice in code
- [ ] Test builder

- [ ] Use builders in services
- [ ] Document builder integration
- [ ] Test builder pattern

### Complete Pattern Documentation

**In each implementation file**:
- [ ] Add class-level Javadoc
- [ ] Document pattern usage
- [ ] Add method-level Javadoc
- [ ] Include code examples in comments

**Example Javadoc Template**:
```java
/**
 * RoomTypeFactory creates Room objects with type-specific configurations.
 * 
 * Design Pattern: Factory Pattern
 * Purpose: Encapsulates room creation logic and handles different room types
 * 
 * Room Types:
 * - STANDARD: Basic amenities, capacity 2, base price
 * - DELUXE: Premium amenities, capacity 2, 1.5x price
 * - SUITE: Luxury amenities, capacity 4, 2.5x price
 * 
 * Usage:
 * Room room = roomFactory.createRoom("DELUXE", 2, new BigDecimal("150.00"));
 * 
 * @see Room
 * @see RoomTypeFactoryImpl
 */
```

### Pattern Testing

**Unit Tests**:
- [ ] Test Factory implementations
- [ ] Test Builder implementations
- [ ] Test Strategy pattern behavior
- [ ] Test Singleton scope (single instance)
- [ ] Test DAO repository methods
- [ ] Test DTO validation annotations

**Integration Tests**:
- [ ] Test MVC flow: Request → Controller → Service → DTO
- [ ] Test DAO pattern: Service → Repository → Entity
- [ ] Test Singleton beans created once
- [ ] Test Factory creates correct types
- [ ] Test Builder creates valid objects
- [ ] Test Strategy selection

**Pattern Documentation Tests**:
- [ ] Verify each pattern documented
- [ ] Verify code examples work
- [ ] Verify Javadoc present
- [ ] Verify design rationale explained

### Final Documentation

- [ ] Complete STEP_7_DESIGN_PATTERNS_GUIDE.md
- [ ] Update STEP_7_DESIGN_PATTERNS_MAP.md
- [ ] Create pattern usage statistics
- [ ] Document pattern integration
- [ ] Create pattern reference card
- [ ] Document lessons learned

---

## General Requirements (All Phases)

### Code Quality
- [ ] All pattern implementations follow Google Java Style Guide
- [ ] 100% Javadoc coverage for pattern classes
- [ ] No code duplication
- [ ] SOLID principles applied
- [ ] Constructor-based dependency injection used throughout

### Testing
- [ ] Unit tests for each pattern implementation
- [ ] Integration tests for pattern interactions
- [ ] Test coverage >= 85% for pattern code
- [ ] All tests passing

### Documentation
- [ ] Pattern purpose documented
- [ ] Code examples provided
- [ ] Design rationale explained
- [ ] Pattern location mapped
- [ ] Integration points documented

### Security
- [ ] No sensitive data in DTOs
- [ ] Password hashing in services (BCrypt)
- [ ] @PreAuthorize on controllers
- [ ] Input validation in DTOs
- [ ] SQL injection prevention (parameterized queries)

---

## Quick Implementation Guide

### When Creating Repository (Phase 2):
✅ Implement DAO Pattern  
→ Extend JpaRepository  
→ Add @Query methods  
→ Add Javadoc  
→ Test queries  

### When Creating Service (Phase 3):
✅ Use Singleton Pattern (@Service)  
✅ Use DAO Pattern (inject repository)  
✅ Use Strategy Pattern (if applicable)  
✅ Add business logic  
→ Constructor DI for all dependencies  
→ Add Javadoc  
→ Test all methods  

### When Creating Controller (Phase 4):
✅ Use MVC Pattern (@RestController)  
✅ Use DTO Pattern (RequestDTO, ResponseDTO)  
✅ Use Factory Pattern (if creating objects)  
→ Inject services (Singletons)  
→ Map HTTP endpoints  
→ Validate input  
→ Add Javadoc  
→ Add error handling  

### When Creating Complex Objects (Phase 5):
✅ Use Builder Pattern  
→ Fluent API  
→ Validation in build()  
→ Document usage  
→ Test thoroughly  

---

## Verification Checklist

Before submitting Phase:
- [ ] All patterns for phase implemented
- [ ] 100% Javadoc documentation
- [ ] All unit tests passing
- [ ] All integration tests passing
- [ ] Code style compliant (Google Style Guide)
- [ ] No code duplication
- [ ] SOLID principles followed
- [ ] Constructor DI used
- [ ] Security best practices followed
- [ ] Pattern documentation complete
- [ ] Code examples provided
- [ ] No TODO comments left
- [ ] Build successful (mvn clean compile)
- [ ] Zero compiler warnings
- [ ] Ready for code review

---

## Review Reminders

Before implementing each pattern:
1. **Read** the pattern description in STEP_7_DESIGN_PATTERNS_GUIDE.md
2. **Understand** the purpose and benefits
3. **Review** code examples
4. **Check** pattern location in STEP_7_DESIGN_PATTERNS_MAP.md
5. **Examine** this checklist for requirements
6. **Plan** implementation approach
7. **Code** with pattern in mind
8. **Test** thoroughly
9. **Document** in Javadoc
10. **Review** with team (code review)

---

## Helpful Tips

✅ **Bookmark** STEP_7_DESIGN_PATTERNS_GUIDE.md  
✅ **Reference** STEP_7_DESIGN_PATTERNS_MAP.md during coding  
✅ **Follow** this checklist for each phase  
✅ **Copy** Javadoc templates provided  
✅ **Use** code examples as starting point  
✅ **Test** patterns early and often  
✅ **Document** as you code  
✅ **Ask questions** when unclear  

---

## Success Criteria

**Phase 2 Complete**:
- [ ] 5 repositories implemented (DAO pattern)
- [ ] Custom queries working
- [ ] All tests passing
- [ ] 100% documentation

**Phase 3 Complete**:
- [ ] 6 services implemented (Singleton + Strategy)
- [ ] Business logic correct
- [ ] All tests passing
- [ ] Pattern documentation complete

**Phase 4 Complete**:
- [ ] 5 controllers implemented (MVC)
- [ ] 20+ endpoints working
- [ ] All DTOs created (DTO pattern)
- [ ] Factories working (Factory pattern)
- [ ] All tests passing

**Phase 5 Complete**:
- [ ] Builders implemented (Builder pattern)
- [ ] 30+ tests passing
- [ ] >= 85% coverage
- [ ] All documentation complete
- [ ] STEP 6 delivered

---

**STEP 7 Implementation Status**: 🔄 **CHECKLIST READY**  
**Usage**: Reference during Phase 2-5 implementation  
**Update**: Check off items as they are completed  

