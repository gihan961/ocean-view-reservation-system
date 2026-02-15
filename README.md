# Ocean View Reservation System

A comprehensive hotel reservation management system built with Spring Boot, MySQL, and a modern web frontend.

## Project Overview

The Ocean View Reservation System is a web application designed to manage hotel room reservations efficiently. It follows a strict 3-tier architecture with Controller, Service, and Repository layers, implementing the MVC design pattern.

## Technology Stack

- **Backend**: Spring Boot 3.2.0
- **Language**: Java 17
- **Database**: MySQL 8.0+
- **Build Tool**: Maven
- **Frontend**: Plain HTML5, CSS3, Vanilla JavaScript
- **ORM**: Hibernate JPA
- **Additional Libraries**: Lombok, Spring Data JPA, Spring Validation

## Project Structure

```
ocean-view-reservation-system/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/oceanview/reservation/
│   │   │   ├── OceanViewReservationApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── RoomController.java
│   │   │   │   └── ReservationController.java
│   │   │   ├── service/
│   │   │   │   ├── RoomService.java
│   │   │   │   └── ReservationService.java
│   │   │   ├── repository/
│   │   │   │   ├── RoomRepository.java
│   │   │   │   └── ReservationRepository.java
│   │   │   ├── model/
│   │   │   │   ├── Room.java
│   │   │   │   └── Reservation.java
│   │   │   ├── dto/
│   │   │   │   ├── RoomDTO.java
│   │   │   │   └── ReservationDTO.java
│   │   │   └── exception/
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       ├── InvalidReservationException.java
│   │   │       └── ResourceNotFoundException.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── styles.css
│   │       │   └── js/
│   │       │       └── app.js
│   │       └── templates/
│   │           └── index.html
│   └── test/
│       └── java/com/oceanview/reservation/
└── README.md
```

## Architecture

### 3-Tier Architecture

1. **Controller Layer** (`controller/`)
   - `RoomController.java`: Handles HTTP requests for room management
   - `ReservationController.java`: Handles HTTP requests for reservations
   - Manages routing, request validation, and response formatting

2. **Service Layer** (`service/`)
   - `RoomService.java`: Business logic for room operations
   - `ReservationService.java`: Business logic for reservations, including conflict detection and price calculation
   - Implements core business rules and validations

3. **Repository Layer** (`repository/`)
   - `RoomRepository.java`: Data access for rooms with custom queries
   - `ReservationRepository.java`: Data access for reservations with conflict detection queries
   - Extends JpaRepository for CRUD operations

### Design Patterns

- **MVC Pattern**: Separation of concerns with Controllers, Services, and Views
- **DTO Pattern**: Data Transfer Objects for API communication
- **Exception Handling**: Global exception handler for consistent error responses
- **REST API**: RESTful endpoints for all operations

## Database Setup

### Prerequisites

- MySQL Server 8.0+
- Create database before running:

```sql
CREATE DATABASE ocean_view_db;
```

### Configuration

Update `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ocean_view_db?useSSL=false&serverTimezone=UTC
    username: root
    password: root
```

## Building & Running

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Build

```bash
mvn clean install
```

### Run

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api`

### Access the Frontend

Open your browser and navigate to:
```
http://localhost:8080
```

## API Endpoints

### Room Management

- `GET /api/rooms` - Get all rooms
- `GET /api/rooms/{id}` - Get room by ID
- `GET /api/rooms/number/{roomNumber}` - Get room by room number
- `GET /api/rooms/available` - Get all available rooms
- `GET /api/rooms/type/{roomType}` - Get rooms by type
- `GET /api/rooms/available/capacity/{capacity}` - Get available rooms by capacity
- `POST /api/rooms` - Create new room
- `PUT /api/rooms/{id}` - Update room
- `DELETE /api/rooms/{id}` - Delete room

### Reservation Management

- `GET /api/reservations` - Get all reservations
- `GET /api/reservations/{id}` - Get reservation by ID
- `GET /api/reservations/guest/{email}` - Get reservations by guest email
- `GET /api/reservations/status/{status}` - Get reservations by status
- `POST /api/reservations` - Create new reservation
- `PUT /api/reservations/{id}` - Update reservation details
- `PUT /api/reservations/{id}/status` - Update reservation status
- `DELETE /api/reservations/{id}` - Cancel reservation

## Features

### Room Management
- Add, view, edit, and delete rooms
- Track room availability
- Set room types and pricing
- Filter rooms by type, capacity, and availability

### Reservation Management
- Create reservations with automatic conflict detection
- Track reservation status (PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED)
- Automatic price calculation based on duration
- Guest information management
- Update reservation status and details
- Cancel reservations

### Frontend Features
- Responsive design for desktop and mobile
- Tab-based navigation (Rooms, Reservations, Booking)
- Real-time room availability updates
- Intuitive reservation booking form
- Color-coded status indicators
- Modal dialogs for details
- Alert notifications

## Reservation Status Flow

```
PENDING → CONFIRMED → CHECKED_IN → CHECKED_OUT
         ↓
      CANCELLED
```

## Business Rules

1. Check-in date must be before check-out date
2. Check-in date cannot be in the past
3. Cannot create overlapping reservations for the same room
4. Room prices are calculated per night (days between check-out and check-in)
5. Only PENDING and CONFIRMED reservations can be cancelled
6. Each room must have a unique room number

## Error Handling

The system includes comprehensive error handling with meaningful error messages:

- `ResourceNotFoundException`: Thrown when a resource is not found (404)
- `InvalidReservationException`: Thrown for reservation validation errors (400)
- `GlobalExceptionHandler`: Catches all exceptions and returns consistent error responses

## Frontend Technologies

- **HTML5**: Semantic markup for better accessibility
- **CSS3**: Modern styling with flexbox and CSS Grid
- **Vanilla JavaScript**: No external libraries, pure JavaScript for frontend logic

## Data Models

### Room Entity

```java
- id: Long (Primary Key)
- roomNumber: String (Unique)
- roomType: String
- pricePerNight: Double
- description: String
- capacity: Integer
- available: Boolean
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
```

### Reservation Entity

```java
- id: Long (Primary Key)
- room: Room (Foreign Key)
- guestName: String
- guestEmail: String
- guestPhone: String
- checkInDate: LocalDate
- checkOutDate: LocalDate
- numberOfGuests: Integer
- status: ReservationStatus Enum
- totalPrice: Double
- notes: String
- createdAt: LocalDateTime
- updatedAt: LocalDateTime
```

## Future Enhancements

- User authentication and authorization
- Payment processing integration
- Email notifications
- Advanced search and filtering
- Booking confirmation emails
- Admin dashboard
- Analytics and reporting
- Room ratings and reviews

## License

This project is licensed under the MIT License.

## Support

For issues or questions, please contact the development team.
