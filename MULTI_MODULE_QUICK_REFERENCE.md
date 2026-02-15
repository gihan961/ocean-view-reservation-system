# Quick Reference - Multi-Module Project

## Project Overview
Ocean View Reservation System is now a **3-module Maven project**:
- **backend**: Spring Boot REST API (Java 21, MySQL)
- **frontend**: Static web assets (HTML, CSS, JS)
- **database**: Database schema and scripts

## Directory Structure

```
ocean-view-reservation-system/
├── backend/                        # Spring Boot Application
│   ├── pom.xml
│   └── src/main/java/com/oceanview/reservation/
│       ├── OceanViewReservationApplication.java (Entry point)
│       ├── controller/             # REST APIs
│       ├── service/                # Business Logic
│       ├── repository/             # Database Access
│       ├── model/                  # JPA Entities
│       ├── dto/                    # Data Transfer Objects
│       ├── exception/              # Error Handling
│       ├── config/                 # Spring Configurations
│       └── util/                   # Utilities
│
├── frontend/                       # Web Frontend
│   ├── pom.xml
│   ├── pages/                      # HTML files
│   ├── css/                        # Stylesheets
│   └── assets/                     # Images, fonts
│
├── database/                       # Database Module
│   ├── pom.xml
│   └── schema.sql                  # DB Schema
│
└── pom.xml                         # Parent POM
```

## Common Commands

### Build Entire Project
```bash
mvn clean install
```

### Build Single Module
```bash
mvn clean install -pl backend
```

### Run Backend API
```bash
cd backend
mvn spring-boot:run
```
API: `http://localhost:8080/api`

### Run Tests
```bash
mvn test                    # All tests
mvn test -pl backend        # Backend tests only
```

### Build Without Tests
```bash
mvn clean install -DskipTests
```

## Java Version
- **Current**: Java 21 LTS
- **Previous**: Java 17
- **Spring Boot**: 3.2.0 (supports Java 21)
- **Maven**: 3.9.12

## Module Locations

| Module | Location | Purpose |
|--------|----------|---------|
| Backend | `./backend` | REST API, Business Logic |
| Frontend | `./frontend` | HTML/CSS/JS Assets |
| Database | `./database` | Schema & Migrations |
| Parent | `./pom.xml` | Multi-module Management |

## Key Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM (modules definition) |
| `backend/pom.xml` | Backend dependencies & build config |
| `backend/src/main/java/...` | Java source code |
| `backend/src/main/resources/application.yml` | API configuration |
| `frontend/pages/index.html` | Main UI page |
| `database/schema.sql` | Database tables & schema |

## API Base URL
```
http://localhost:8080/api
```

## Database
- **Type**: MySQL 8.x
- **Default Port**: 3306
- **Connection**: Configured in `backend/src/main/resources/application.yml`
- **Test DB**: H2 in-memory (for unit tests)

## Next Steps
1. Build: `mvn clean install`
2. Run: `cd backend && mvn spring-boot:run`
3. Test: Navigate to `http://localhost:8080/api/rooms`
4. Develop: Add features to appropriate modules

## Troubleshooting

### Build fails
```bash
mvn clean install -U      # Update dependencies
```

### Connection to database fails
- Check MySQL is running
- Verify credentials in `backend/src/main/resources/application.yml`
- Use H2 for testing: tests run fine without MySQL

### Port already in use
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

## Documentation
- Full structure: See `MULTI_MODULE_STRUCTURE.md`
- Architecture: See `ARCHITECTURE.md`
