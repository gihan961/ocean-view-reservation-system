# Ocean View Reservation System - Multi-Module Project Structure

## 📋 Overview

This is a reorganized version of the Ocean View Reservation System, now structured as a **multi-module Maven project** with clear separation of concerns:
- **Backend**: Spring Boot REST API for business logic
- **Frontend**: Static assets (HTML, CSS, JavaScript)
- **Database**: Database schema and migration scripts

## 🏗️ Project Structure

```
ocean-view-reservation-system/
│
├── backend/                                    # Spring Boot Backend Module
│   ├── pom.xml                                 # Backend module dependencies
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/oceanview/reservation/
│   │   │   │   ├── OceanViewReservationApplication.java
│   │   │   │   ├── controller/                 # REST Controllers
│   │   │   │   │   ├── ReservationController.java
│   │   │   │   │   └── RoomController.java
│   │   │   │   ├── service/                    # Business Logic
│   │   │   │   │   ├── ReservationService.java
│   │   │   │   │   ├── RoomService.java
│   │   │   │   │   └── impl/
│   │   │   │   ├── repository/                 # Data Access Layer
│   │   │   │   │   ├── ReservationRepository.java
│   │   │   │   │   └── RoomRepository.java
│   │   │   │   ├── model/                      # JPA Entities
│   │   │   │   │   ├── Reservation.java
│   │   │   │   │   └── Room.java
│   │   │   │   ├── dto/                        # Data Transfer Objects
│   │   │   │   │   ├── ReservationDTO.java
│   │   │   │   │   └── RoomDTO.java
│   │   │   │   ├── config/                     # Spring Configuration
│   │   │   │   ├── exception/                  # Custom Exceptions
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   ├── InvalidReservationException.java
│   │   │   │   │   └── ResourceNotFoundException.java
│   │   │   │   └── util/                       # Utility Classes
│   │   │   └── resources/
│   │   │       ├── application.yml             # Application configuration
│   │   │       ├── static/                     # Static web resources
│   │   │       │   ├── css/
│   │   │       │   └── js/
│   │   │       └── templates/                  # HTML templates
│   │   └── test/
│   │       ├── java/com/oceanview/reservation/ # Test classes
│   │       └── resources/                      # Test configuration
│   │           └── application.yml             # Test database config (H2)
│   └── target/                                 # Build output
│
├── frontend/                                   # Frontend Module
│   ├── pom.xml                                 # Frontend module POM
│   ├── pages/                                  # HTML pages
│   │   └── index.html
│   ├── css/                                    # Stylesheets
│   │   └── styles.css
│   └── assets/                                 # Images, fonts, etc.
│
├── database/                                   # Database Module
│   ├── pom.xml                                 # Database module POM
│   └── schema.sql                              # Database schema
│
├── pom.xml                                     # Parent POM (multi-module)
├── .gitignore
├── README.md
└── ARCHITECTURE.md
```

## 🚀 Building the Project

### Build All Modules
```bash
cd ocean-view-reservation-system
mvn clean install
```

### Build Specific Module
```bash
# Build only the backend
mvn clean install -pl backend

# Build only the frontend
mvn clean install -pl frontend

# Build only the database
mvn clean install -pl database
```

### Run the Backend Application
```bash
cd backend
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080/api`

## 🔍 Module Details

### Backend Module
- **Technology**: Spring Boot 3.2.0, Spring Data JPA, Hibernate
- **Java Version**: 21 LTS
- **Database**: MySQL 8.x
- **Key Endpoints**:
  - `GET/POST /api/reservations` - Reservation management
  - `GET/POST /api/rooms` - Room management

### Frontend Module
- Static HTML, CSS, and JavaScript files
- Can be served separately from the backend
- Currently contains the basic reservation system UI

### Database Module
- Contains the database schema
- Provides a centralized location for database migrations
- Compatible with MySQL 8.x

## 📦 Dependencies

### Backend Dependencies
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- MySQL Connector/J (8.2.0)
- Lombok
- Spring Boot Starter Validation
- H2 Database (for testing)

### Parent Dependencies
- Spring Boot Parent 3.2.0

## 🔧 Configuration

### Application Configuration
Configuration files are located in `backend/src/main/resources/`:
- `application.yml` - Main application configuration
- Database connection details
- Server port: 8080
- Context path: /api

### Test Configuration
Test configuration is in `backend/src/test/resources/`:
- Uses H2 in-memory database for unit tests
- Isolated from production database

## 🏗️ Java 21 LTS Upgrade

The project has been upgraded to **Java 21 LTS**:
- Maven compiler source: 21
- Maven compiler target: 21
- Maven version: 3.9.12
- Spring Boot version: 3.2.0 (compatible with Java 21)

## ✅ Testing

### Run All Tests
```bash
mvn test
```

### Run Backend Tests Only
```bash
cd backend
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=OceanViewReservationApplicationTests
```

## 📝 Available Endpoints

### Reservation Endpoints
- `POST /api/reservations` - Create a new reservation
- `GET /api/reservations/{id}` - Get reservation by ID
- `GET /api/reservations` - Get all reservations
- `GET /api/reservations/guest/{email}` - Get reservations by guest email
- `GET /api/reservations/status/{status}` - Get reservations by status

### Room Endpoints
- `POST /api/rooms` - Create a new room
- `GET /api/rooms/{id}` - Get room by ID
- `GET /api/rooms/number/{roomNumber}` - Get room by room number
- `GET /api/rooms` - Get all rooms
- `GET /api/rooms/available` - Get available rooms
- `GET /api/rooms/type/{roomType}` - Get rooms by type

## 🔐 Security

CORS is enabled for development:
- All origins accepted
- Max age: 3600 seconds

For production, update CORS configuration in controllers.

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [Maven Documentation](https://maven.apache.org/)

## 🤝 Contributing

When adding new features:
1. Add backend services in the `backend/src/main/java` directory
2. Add frontend assets in the `frontend/` directory
3. Update database schema if needed in `database/schema.sql`
4. Run tests: `mvn test`
5. Commit changes

## 📄 License

This project is part of the Ocean View Hotel System.
