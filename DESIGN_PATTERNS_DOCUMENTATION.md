# 🎨 DESIGN PATTERNS DOCUMENTATION — Ocean View Reservation System

## Overview

This document explains all architectural and design patterns used in the Ocean View Reservation System.

---

## 1. MVC (Model-View-Controller) Pattern

### Definition
Separates application into three interconnected components:
- **Model**: Data and business logic
- **View**: User interface
- **Controller**: Orchestration and routing

### Implementation in Ocean View

**Model** (Entity Classes):
```java
@Entity
@Table(name = "users")
public class User {
  @Id
  private Long id;
  private String email;
  private String username;
  private String password;
  private UserRole role;
}

@Entity
@Table(name = "rooms")
public class Room {
  @Id
  private Long id;
  private String roomNumber;
  private Integer capacity;
  private BigDecimal pricePerNight;
  private RoomStatus status;
}

@Entity
@Table(name = "reservations")
public class Reservation {
  @Id
  private Long id;
  @ManyToOne
  private User user;
  @ManyToOne
  private Room room;
  private LocalDate checkInDate;
  private LocalDate checkOutDate;
}
```

**View** (Frontend):
```html
<!-- dashboard.html -->
<div class="rooms-container">
  <div class="room-card" id="roomTemplate">
    <h3 id="roomNumber"></h3>
    <p id="roomPrice"></p>
    <button onclick="bookRoom()">Book Now</button>
  </div>
</div>
```

**Controller** (REST Endpoints):
```java
@RestController
@RequestMapping("/api/rooms")
public class RoomController {
  @Autowired
  private RoomService roomService;
  
  @GetMapping("/{id}")
  public ResponseEntity<RoomDTO> getRoom(@PathVariable Long id) {
    RoomDTO room = roomService.findById(id);
    return ResponseEntity.ok(room);
  }
}
```

### Benefits
- Separation of concerns
- Easier testing and maintenance
- Reusable components
- Clear code organization

---

## 2. Repository Pattern

### Definition
Provides an abstraction for data access, mediating between domain and mapping layers.

### Implementation

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String email);
  Optional<User> findByUsername(String username);
  List<User> findByRole(UserRole role);
}

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
  List<Reservation> findConflictingReservations(
    Long roomId,
    LocalDate checkIn,
    LocalDate checkOut
  );
  
  List<Reservation> findByUserIdOrderByCheckInDateDesc(Long userId);
}
```

### Usage Pattern
```java
@Service
public class RoomService {
  @Autowired
  private RoomRepository roomRepository;
  
  public RoomDTO findById(Long id) {
    return roomRepository.findById(id)
      .map(this::convertToDTO)
      .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
  }
}
```

### Benefits
- Abstracts database implementation
- Easier to test (can mock repositories)
- Reduces boilerplate SQL code
- Easy to switch between databases

---

## 3. Service Layer Pattern

### Definition
Encapsulates business logic separate from controller and data access layers.

### Implementation

```java
@Service
@Transactional
public class ReservationService {
  
  @Autowired
  private ReservationRepository reservationRepository;
  
  @Autowired
  private RoomRepository roomRepository;
  
  @Autowired
  private UserRepository userRepository;
  
  public ReservationDTO createReservation(
    Long userId,
    ReservationDTO reservationDTO
  ) {
    // 1. Validation
    User user = userRepository.findById(userId)
      .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    
    Room room = roomRepository.findById(reservationDTO.getRoomId())
      .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
    
    // 2. Business logic: Check for conflicts
    List<Reservation> conflicts = reservationRepository.findConflictingReservations(
      room.getId(),
      reservationDTO.getCheckInDate(),
      reservationDTO.getCheckOutDate()
    );
    
    if (!conflicts.isEmpty()) {
      throw new InvalidReservationException("Room not available for selected dates");
    }
    
    // 3. Calculate price
    BigDecimal totalPrice = calculateTotalPrice(
      room.getPricePerNight(),
      reservationDTO.getCheckInDate(),
      reservationDTO.getCheckOutDate()
    );
    
    // 4. Create and persist
    Reservation reservation = new Reservation();
    reservation.setUser(user);
    reservation.setRoom(room);
    reservation.setCheckInDate(reservationDTO.getCheckInDate());
    reservation.setCheckOutDate(reservationDTO.getCheckOutDate());
    reservation.setTotalPrice(totalPrice);
    reservation.setStatus(ReservationStatus.CONFIRMED);
    
    Reservation saved = reservationRepository.save(reservation);
    return convertToDTO(saved);
  }
  
  private BigDecimal calculateTotalPrice(
    BigDecimal pricePerNight,
    LocalDate checkIn,
    LocalDate checkOut
  ) {
    long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
    return pricePerNight.multiply(new BigDecimal(nights));
  }
}
```

### Benefits
- Clear separation of concerns
- Reusable business logic
- Transaction management
- Easier to test

---

## 4. DTO (Data Transfer Object) Pattern

### Definition
Transfers data between layers while hiding internal structure.

### Implementation

```java
// Entity (internal representation)
@Entity
public class User {
  @Id
  private Long id;
  private String username;
  private String email;
  private String password;  // Sensitive - hidden from DTOs
  private String phone;
  private UserRole role;
  private LocalDateTime createdAt;
}

// DTO (API representation)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
  private Long id;
  private String username;
  private String email;
  // Password NOT included - security
  private String phone;
  private String role;
  
  // Timestamp NOT included in response - keeps API simple
}

// Mapper
@Component
public class UserMapper {
  public UserDTO toDTO(User entity) {
    return new UserDTO(
      entity.getId(),
      entity.getUsername(),
      entity.getEmail(),
      entity.getPhone(),
      entity.getRole().toString()
    );
  }
  
  public User toEntity(UserDTO dto) {
    User user = new User();
    user.setUsername(dto.getUsername());
    user.setEmail(dto.getEmail());
    user.setPhone(dto.getPhone());
    return user;
  }
}

// Usage in controller
@RestController
@RequestMapping("/api/users")
public class UserController {
  @GetMapping("/{id}")
  public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
    User entity = userService.findById(id);
    UserDTO dto = userMapper.toDTO(entity);
    return ResponseEntity.ok(dto);
  }
}
```

### Benefits
- Hides sensitive data
- Simplifies API responses
- Decouples API from database schema
- Versioning flexibility

---

## 5. Global Exception Handler Pattern

### Definition
Centralized error handling across all controllers.

### Implementation

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
  
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleResourceNotFound(
    ResourceNotFoundException ex,
    WebRequest request
  ) {
    ErrorResponse error = new ErrorResponse(
      HttpStatus.NOT_FOUND.value(),
      ex.getMessage(),
      request.getDescription(false)
    );
    return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
  }
  
  @ExceptionHandler(InvalidReservationException.class)
  public ResponseEntity<ErrorResponse> handleInvalidReservation(
    InvalidReservationException ex,
    WebRequest request
  ) {
    ErrorResponse error = new ErrorResponse(
      HttpStatus.CONFLICT.value(),
      ex.getMessage(),
      request.getDescription(false)
    );
    return new ResponseEntity<>(error, HttpStatus.CONFLICT);
  }
  
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(
    MethodArgumentNotValidException ex,
    WebRequest request
  ) {
    Map<String, String> errors = new HashMap<>();
    ex.getBindingResult().getFieldErrors().forEach(error ->
      errors.put(error.getField(), error.getDefaultMessage())
    );
    
    ErrorResponse error = new ErrorResponse(
      HttpStatus.BAD_REQUEST.value(),
      "Validation failed",
      errors
    );
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }
}

// Exception classes
public class ResourceNotFoundException extends RuntimeException {
  public ResourceNotFoundException(String message) {
    super(message);
  }
}

public class InvalidReservationException extends RuntimeException {
  public InvalidReservationException(String message) {
    super(message);
  }
}
```

### Benefits
- Consistent error responses
- Centralized error handling
- Reduced code duplication
- Better error tracking

---

## 6. Security Pattern (JWT)

### Definition
Token-based stateless authentication.

### Implementation

```java
@Component
public class JwtTokenProvider {
  
  @Value("${app.jwt.secret}")
  private String JWT_SECRET;
  
  @Value("${app.jwt.expiration}")
  private int JWT_EXPIRATION_MS;
  
  // Generate token
  public String generateToken(UserDetails userDetails) {
    return Jwts.builder()
      .setSubject(userDetails.getUsername())
      .claim("role", userDetails.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .collect(Collectors.toList()))
      .setIssuedAt(new Date())
      .setExpiration(new Date(System.currentTimeMillis() + JWT_EXPIRATION_MS))
      .signWith(SignatureAlgorithm.HS512, JWT_SECRET)
      .compact();
  }
  
  // Validate token
  public boolean validateToken(String token) {
    try {
      Jwts.parser().setSigningKey(JWT_SECRET).parseClaimsJws(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }
  
  // Extract claims
  public String getUsernameFromToken(String token) {
    return Jwts.parser()
      .setSigningKey(JWT_SECRET)
      .parseClaimsJws(token)
      .getBody()
      .getSubject();
  }
}

// Filter
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
  
  @Autowired
  private JwtTokenProvider tokenProvider;
  
  @Override
  protected void doFilterInternal(
    HttpServletRequest request,
    HttpServletResponse response,
    FilterChain filterChain
  ) throws ServletException, IOException {
    String jwt = extractTokenFromRequest(request);
    
    if (jwt != null && tokenProvider.validateToken(jwt)) {
      String username = tokenProvider.getUsernameFromToken(jwt);
      UserDetails userDetails = loadUserDetails(username);
      Authentication authentication = new UsernamePasswordAuthenticationToken(
        userDetails, null, userDetails.getAuthorities()
      );
      SecurityContextHolder.getContext().setAuthentication(authentication);
    }
    
    filterChain.doFilter(request, response);
  }
}
```

### Benefits
- Stateless authentication (scales horizontally)
- Better for microservices
- Mobile-friendly
- CORS-compatible

---

## 7. Dependency Injection Pattern

### Definition
Dependencies are injected rather than created internally.

### Implementation

```java
// Without DI (bad)
@Service
public class ReservationService {
  private ReservationRepository repo = new ReservationRepositoryImpl();
  
  public Reservation findById(Long id) {
    return repo.findById(id);
  }
}

// With DI (good)
@Service
public class ReservationService {
  private final ReservationRepository repo;
  
  @Autowired
  public ReservationService(ReservationRepository repo) {
    this.repo = repo;  // Injected by Spring
  }
  
  public Reservation findById(Long id) {
    return repo.findById(id);
  }
}
```

### Benefits
- Loose coupling
- Easier testing (can inject mocks)
- Better code reusability
- Centralized configuration

---

## 8. Transaction Management Pattern

### Definition
Ensures data consistency with ACID properties.

### Implementation

```java
@Service
public class ReservationService {
  
  // Transactional method - all or nothing
  @Transactional
  public Reservation createReservation(ReservationDTO dto) {
    // Step 1
    User user = userRepository.findById(dto.getUserId());
    
    // Step 2
    Room room = roomRepository.findById(dto.getRoomId());
    
    // Step 3
    List<Reservation> conflicts = reservationRepository.findConflicts(...);
    if (!conflicts.isEmpty()) {
      throw new InvalidReservationException();
      // All changes rolled back here
    }
    
    // Step 4
    Reservation reservation = new Reservation();
    reservation.setUser(user);
    reservation.setRoom(room);
    // ... set other fields
    
    // All changes committed together
    return reservationRepository.save(reservation);
  }
  
  // Read-only transaction (optimized)
  @Transactional(readOnly = true)
  public ReservationDTO findById(Long id) {
    Reservation reservation = reservationRepository.findById(id);
    return convertToDTO(reservation);
  }
}
```

### Benefits
- Data consistency guaranteed
- Automatic rollback on exceptions
- Automatic commit on success
- Performance optimization with readOnly=true

---

## 9. Validation Pattern

### Definition
Input validation at multiple layers.

### Implementation

```java
// Layer 1: DTO validation
@Data
public class ReservationDTO {
  @NotNull(message = "Room ID is required")
  private Long roomId;
  
  @NotNull(message = "Check-in date is required")
  @FutureOrPresent(message = "Check-in date must be today or in future")
  private LocalDate checkInDate;
  
  @NotNull(message = "Check-out date is required")
  private LocalDate checkOutDate;
}

// Layer 2: Custom validator
@Component
public class ReservationValidator {
  public void validate(ReservationDTO dto) {
    if (dto.getCheckOutDate().isBefore(dto.getCheckInDate())) {
      throw new InvalidReservationException(
        "Check-out date must be after check-in date"
      );
    }
    
    long nights = ChronoUnit.DAYS.between(
      dto.getCheckInDate(),
      dto.getCheckOutDate()
    );
    if (nights > 30) {
      throw new InvalidReservationException(
        "Maximum stay is 30 nights"
      );
    }
  }
}

// Layer 3: Service-level validation
@Service
public class ReservationService {
  
  public Reservation createReservation(ReservationDTO dto) {
    // Validate input
    reservationValidator.validate(dto);
    
    // Validate business rules
    Room room = roomRepository.findById(dto.getRoomId());
    if (room == null) {
      throw new ResourceNotFoundException("Room not found");
    }
    
    // Check availability
    List<Reservation> conflicts = reservationRepository.findConflicts(...);
    if (!conflicts.isEmpty()) {
      throw new InvalidReservationException("Room not available");
    }
    
    // ... proceed with creation
  }
}

// Usage in controller
@PostMapping("/reservations")
public ResponseEntity<ReservationDTO> createReservation(
  @Valid @RequestBody ReservationDTO dto
) {
  ReservationDTO created = reservationService.createReservation(dto);
  return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

### Benefits
- Multiple validation layers
- Early error detection
- Clear error messages
- Data integrity

---

## 10. Pagination Pattern

### Definition
Limits large datasets for performance.

### Implementation

```java
// Repository
@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
  Page<Reservation> findByUserId(Long userId, Pageable pageable);
}

// Service
@Service
public class ReservationService {
  public Page<ReservationDTO> getUserReservations(Long userId, int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("checkInDate").descending());
    
    Page<Reservation> reservations = reservationRepository.findByUserId(userId, pageable);
    
    return reservations.map(this::convertToDTO);
  }
}

// Controller
@GetMapping("/reservations")
public ResponseEntity<Page<ReservationDTO>> getReservations(
  @RequestParam(defaultValue = "0") int page,
  @RequestParam(defaultValue = "10") int size
) {
  Page<ReservationDTO> reservations = reservationService.getUserReservations(
    getCurrentUserId(),
    page,
    size
  );
  return ResponseEntity.ok(reservations);
}

// Response includes:
{
  "content": [...],           // Current page items
  "totalPages": 5,            // Total pages available
  "totalElements": 48,        // Total items
  "number": 0,                // Current page number
  "size": 10                  // Items per page
}
```

### Benefits
- Better performance (smaller datasets)
- Reduced memory usage
- Better user experience
- API scalability

---

## Summary: Design Pattern Usage

| Pattern | Purpose | Used For |
|---------|---------|----------|
| MVC | Separation of concerns | Organizing code layers |
| Repository | Data abstraction | Database access |
| Service | Business logic | Encapsulating logic |
| DTO | Data transfer | API responses |
| Global Exception Handler | Error handling | Consistent errors |
| JWT Security | Authentication | Stateless auth |
| Dependency Injection | Loose coupling | Component wiring |
| Transactions | Data consistency | ACID operations |
| Validation | Input checking | Data quality |
| Pagination | Performance | Large datasets |

---

**Pattern Framework**: Spring Boot 3.2.0
**Architectural Style**: REST/HTTP
**Implementation Status**: Production ✅
