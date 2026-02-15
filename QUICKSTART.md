# Quick Start Guide - Ocean View Reservation System

## Prerequisites

1. **Java 17+** - Download from [adoptium.net](https://adoptium.net)
2. **MySQL 8.0+** - Download from [mysql.com](https://www.mysql.com/downloads/)
3. **Maven 3.6+** - Download from [maven.apache.org](https://maven.apache.org/download.cgi)

## Step 1: Set Up MySQL Database

### Windows (PowerShell)

```powershell
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE ocean_view_db;
```

### macOS/Linux (Terminal)

```bash
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE ocean_view_db;
```

## Step 2: Configure Database Connection

1. Open `src/main/resources/application.yml`
2. Update the database credentials if different from default:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ocean_view_db?useSSL=false&serverTimezone=UTC
    username: root
    password: root  # Change to your MySQL password
```

## Step 3: Build the Project

### Windows (PowerShell)

```powershell
mvn clean install
```

### macOS/Linux (Terminal)

```bash
mvn clean install
```

## Step 4: Run the Application

### Windows (PowerShell)

```powershell
mvn spring-boot:run
```

### macOS/Linux (Terminal)

```bash
mvn spring-boot:run
```

## Step 5: Access the Application

Open your web browser and navigate to:

```
http://localhost:8080
```

## What You Can Do

### Rooms Tab
- View all available rooms
- Create new rooms with details
- Edit room information
- Delete rooms
- Filter rooms by type and capacity

### Reservations Tab
- View all reservations
- Filter by status (Pending, Confirmed, Checked-in)
- View reservation details
- Update reservation status
- Cancel reservations

### Booking Tab
- Create new reservations
- Select dates and room
- Enter guest information
- System automatically calculates total price

## Test Data

The system comes with an empty database. You can:

1. **Add Sample Rooms** through the UI:
   - Room 101: Deluxe Suite - $150/night - 4 guests
   - Room 102: Standard Room - $100/night - 2 guests
   - Room 103: Ocean View - $200/night - 3 guests

2. **Create Bookings** through the Booking tab

## Troubleshooting

### Application won't start
- Ensure MySQL is running: `mysql --version`
- Check database is created: `SHOW DATABASES;`
- Verify port 8080 is not in use

### Database connection error
- Verify MySQL credentials in `application.yml`
- Ensure database `ocean_view_db` exists
- Check MySQL is running on port 3306

### Port 8080 already in use
Edit `src/main/resources/application.yml`:
```yaml
server:
  port: 8081  # Change to different port
```

## Project Structure Overview

```
ocean-view-reservation-system/
├── Controller Layer → Handles HTTP requests
├── Service Layer → Contains business logic
├── Repository Layer → Handles database operations
├── Models → Entity classes
├── DTOs → Data transfer objects
└── Frontend → HTML, CSS, JavaScript
```

## API Base URL

All API requests should be prefixed with:
```
http://localhost:8080/api
```

Example:
```
GET http://localhost:8080/api/rooms
```

## Next Steps

1. Explore the UI by adding some test data
2. Review the code structure in `src/main/java`
3. Check API endpoints in `README.md`
4. Consider implementing additional features

## Support

For detailed API documentation, see `README.md` in the project root.
