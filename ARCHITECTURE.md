# Ocean View Reservation System - Package Documentation

## Package Structure

```
com.oceanview.reservation
├── OceanViewReservationApplication.java
│
├── controller/
│   ├── RoomController.java
│   └── ReservationController.java
│
├── service/
│   ├── RoomService.java
│   └── ReservationService.java
│
├── repository/
│   ├── RoomRepository.java
│   └── ReservationRepository.java
│
├── model/
│   ├── Room.java
│   └── Reservation.java
│
├── dto/
│   ├── RoomDTO.java
│   └── ReservationDTO.java
│
└── exception/
    ├── GlobalExceptionHandler.java
    ├── ResourceNotFoundException.java
    └── InvalidReservationException.java
```

## Class Descriptions

### Controller Layer (com.oceanview.reservation.controller)

#### RoomController
- **Endpoints**: `/api/rooms`
- **Methods**:
  - `createRoom(RoomDTO)` - POST create new room
  - `getRoomById(Long)` - GET room by ID
  - `getRoomByNumber(String)` - GET room by room number
  - `getAllRooms()` - GET all rooms
  - `getAvailableRooms()` - GET available rooms
  - `getRoomsByType(String)` - GET rooms by type
  - `getAvailableRoomsByCapacity(Integer)` - GET available rooms with capacity
  - `updateRoom(Long, RoomDTO)` - PUT update room
  - `deleteRoom(Long)` - DELETE room

#### ReservationController
- **Endpoints**: `/api/reservations`
- **Methods**:
  - `createReservation(ReservationDTO)` - POST create reservation
  - `getReservationById(Long)` - GET reservation by ID
  - `getAllReservations()` - GET all reservations
  - `getReservationsByGuestEmail(String)` - GET reservations by guest
  - `getReservationsByStatus(String)` - GET reservations by status
  - `updateReservation(Long, ReservationDTO)` - PUT update reservation
  - `updateReservationStatus(Long, Map)` - PUT update status
  - `cancelReservation(Long)` - DELETE cancel reservation

### Service Layer (com.oceanview.reservation.service)

#### RoomService
- **Responsibilities**:
  - Room CRUD operations
  - Business logic for room management
  - Data validation and transformation
  - DTO conversion
- **Key Methods**:
  - `createRoom(RoomDTO)` - Create and save room
  - `getRoomById(Long)` - Retrieve room
  - `getRoomByNumber(String)` - Find by room number
  - `getAvailableRooms()` - List available rooms
  - `getRoomsByType(String)` - Filter by type
  - `updateRoom(Long, RoomDTO)` - Update room details
  - `deleteRoom(Long)` - Remove room

#### ReservationService
- **Responsibilities**:
  - Reservation CRUD operations
  - Business logic and validation
  - Conflict detection
  - Price calculation
  - Status management
- **Key Methods**:
  - `createReservation(ReservationDTO)` - Create with validation
  - `getReservationById(Long)` - Retrieve reservation
  - `getAllReservations()` - List all
  - `getReservationsByGuestEmail(String)` - Guest lookup
  - `getReservationsByStatus(String)` - Status filtering
  - `updateReservationStatus(Long, String)` - Status update
  - `cancelReservation(Long)` - Cancel with validation

### Repository Layer (com.oceanview.reservation.repository)

#### RoomRepository (extends JpaRepository<Room, Long>)
- **Custom Queries**:
  - `findByRoomNumber(String)` - Find by unique room number
  - `findByAvailableTrue()` - Get available rooms
  - `findByRoomType(String)` - Filter by type
  - `findAvailableRoomsByCapacity(Integer)` - Custom JPQL query
- **Inherited CRUD Methods**:
  - `save(Room)`
  - `findById(Long)`
  - `findAll()`
  - `delete(Room)`

#### ReservationRepository (extends JpaRepository<Reservation, Long>)
- **Custom Queries**:
  - `findByGuestEmail(String)` - Find by guest email
  - `findByStatus(String)` - Filter by status
  - `findConflictingReservations(...)` - Complex JPQL for date conflicts
  - `findConfirmedReservationsByRoom(Long)` - Custom filter
- **Inherited CRUD Methods**:
  - `save(Reservation)`
  - `findById(Long)`
  - `findAll()`
  - `delete(Reservation)`

### Model Layer (com.oceanview.reservation.model)

#### Room
- **Fields**:
  - `id` (Primary Key)
  - `roomNumber` (Unique constraint)
  - `roomType` (String)
  - `pricePerNight` (Double)
  - `description` (Optional text)
  - `capacity` (Integer)
  - `available` (Boolean, default true)
  - `createdAt` (Auto-generated timestamp)
  - `updatedAt` (Auto-updated timestamp)
- **Annotations**: @Entity, @Table, @Id, @Column, @GeneratedValue
- **JPA Mapping**: One-to-Many with Reservation

#### Reservation
- **Fields**:
  - `id` (Primary Key)
  - `room` (Foreign Key to Room)
  - `guestName` (String)
  - `guestEmail` (String)
  - `guestPhone` (String)
  - `checkInDate` (LocalDate)
  - `checkOutDate` (LocalDate)
  - `numberOfGuests` (Integer)
  - `status` (Enum: PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED)
  - `totalPrice` (Double, calculated)
  - `notes` (Optional text)
  - `createdAt` (Auto-generated timestamp)
  - `updatedAt` (Auto-updated timestamp)
- **Annotations**: @Entity, @Table, @ManyToOne, @Enumerated
- **JPA Mapping**: Many-to-One with Room

### DTO Layer (com.oceanview.reservation.dto)

#### RoomDTO
- **Purpose**: API communication for rooms
- **Fields**: All public room information without internal metadata
- **Use**: REST request/response bodies
- **Conversions**: Mapped from/to Room entity in service layer

#### ReservationDTO
- **Purpose**: API communication for reservations
- **Fields**: All public reservation information, roomId instead of room object
- **Use**: REST request/response bodies
- **Conversions**: Mapped from/to Reservation entity in service layer

### Exception Layer (com.oceanview.reservation.exception)

#### ResourceNotFoundException
- **Extends**: RuntimeException
- **Usage**: Thrown when requested resource doesn't exist
- **HTTP Status**: 404 Not Found
- **Example**: Room or Reservation not found by ID

#### InvalidReservationException
- **Extends**: RuntimeException
- **Usage**: Thrown for business logic validation failures
- **HTTP Status**: 400 Bad Request
- **Examples**: Date conflicts, invalid dates, capacity issues

#### GlobalExceptionHandler
- **Annotation**: @RestControllerAdvice
- **Responsibility**: Centralized exception handling
- **Methods**:
  - `handleResourceNotFoundException()` - 404 errors
  - `handleInvalidReservationException()` - 400 errors
  - `handleGlobalException()` - 500 errors
- **Response Format**: Consistent JSON with timestamp, status, error, message

## Data Flow Examples

### Creating a Room
```
HTML Form
    ↓
JavaScript (app.js) - POST /api/rooms
    ↓
RoomController.createRoom(RoomDTO)
    ↓
RoomService.createRoom(RoomDTO)
    ↓
RoomRepository.save(Room)
    ↓
MySQL Database
    ↓
JSON Response → Frontend
```

### Creating a Reservation
```
Booking Form
    ↓
JavaScript - POST /api/reservations
    ↓
ReservationController.createReservation(ReservationDTO)
    ↓
ReservationService.createReservation(ReservationDTO)
    ├─ Validate dates
    ├─ Check room exists
    ├─ Detect conflicts (findConflictingReservations)
    ├─ Calculate total price
    ↓
ReservationRepository.save(Reservation)
    ↓
MySQL Database
    ↓
JSON Response → Frontend
```

### Error Handling Flow
```
Any Exception (e.g., ResourceNotFoundException)
    ↓
GlobalExceptionHandler
    ↓
FormatErrorResponse()
    ↓
JSON Error Response
    ↓
HTTP Status Code (404/400/500)
```

## Key Design Decisions

1. **DTO Pattern**: Services work with entities, APIs use DTOs
2. **Repository Custom Queries**: JPQL for complex business logic
3. **Service Validation**: All business rules enforced in service layer
4. **Exception Handling**: Centralized for consistent error responses
5. **Timestamps**: Automatic tracking of creation and updates
6. **Enum Status**: Type-safe reservation status management
7. **Lazy Loading**: Room-to-Reservation relationships optimized
8. **Lombok**: Reduces boilerplate code for getters/setters
9. **REST Convention**: Standard HTTP methods and status codes
10. **Responsive Frontend**: Pure HTML/CSS/JavaScript without frameworks

## Testing the Application

### Sample Room Creation
```json
POST /api/rooms
{
  "roomNumber": "101",
  "roomType": "Deluxe",
  "pricePerNight": 150.00,
  "capacity": 4,
  "description": "Ocean view suite"
}
```

### Sample Reservation Creation
```json
POST /api/reservations
{
  "roomId": 1,
  "guestName": "John Doe",
  "guestEmail": "john@example.com",
  "guestPhone": "555-0123",
  "checkInDate": "2026-03-01",
  "checkOutDate": "2026-03-05",
  "numberOfGuests": 2,
  "notes": "Late checkout requested"
}
```

---

**Total Classes**: 17
**Total Packages**: 7
**Lines of Code**: ~2000+
**Architecture Pattern**: 3-Tier MVC with DTOs
