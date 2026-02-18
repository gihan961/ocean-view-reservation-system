# 📚 API DOCUMENTATION — Ocean View Reservation System

## Base URL
```
http://localhost:8080/api
https://your-domain.com/api  (Production)
```

---

## 🔐 Authentication

### JWT Token Format
```
Header: Authorization: Bearer <JWT_TOKEN>
Token Expiry: 24 hours
Token Type: Bearer
```

### Getting a Token
```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGc...",
  "expiresIn": 86400,
  "refreshToken": "refresh..."
}
```

---

## 👤 Authentication Endpoints

### 1. Register User
```http
POST /auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe"
}

Response: 201 Created
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}

Errors:
- 400: Invalid email format
- 409: Email already exists
- 422: Password doesn't meet requirements
```

### 2. Login User
```http
POST /auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "SecurePass123!"
}

Response: 200 OK
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresIn": 86400,
  "type": "Bearer"
}

Errors:
- 401: Invalid credentials
- 404: User not found
```

### 3. Refresh Token
```http
POST /auth/refresh
Header: Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "token": "eyJhbGc...",
  "expiresIn": 86400
}
```

### 4. Logout User
```http
POST /auth/logout
Header: Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "message": "Logged out successfully"
}
```

---

## 👨‍💼 User Management Endpoints

### 1. Get User Profile
```http
GET /users/{userId}
Header: Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "address": "123 Main St",
  "role": "USER",
  "createdAt": "2024-01-15T10:30:00Z",
  "updatedAt": "2024-01-15T10:30:00Z"
}

Errors:
- 401: Unauthorized
- 404: User not found
```

### 2. Update User Profile
```http
PUT /users/{userId}
Header: Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "firstName": "Jonathan",
  "lastName": "Doe",
  "phone": "+1987654321",
  "address": "456 Oak Ave"
}

Response: 200 OK
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "Jonathan",
  "lastName": "Doe",
  "phone": "+1987654321",
  "address": "456 Oak Ave",
  "role": "USER"
}

Errors:
- 401: Unauthorized
- 404: User not found
- 422: Invalid input
```

### 3. Delete User Account
```http
DELETE /users/{userId}
Header: Authorization: Bearer <JWT_TOKEN>

Response: 204 No Content

Errors:
- 401: Unauthorized
- 404: User not found
```

---

## 🏨 Room Management Endpoints

### 1. Get All Rooms
```http
GET /rooms
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - page=0 (optional, default 0)
  - size=10 (optional, default 10)
  - status=AVAILABLE (optional)

Response: 200 OK
{
  "content": [
    {
      "id": 1,
      "roomNumber": "101",
      "capacity": 2,
      "pricePerNight": 150.00,
      "status": "AVAILABLE",
      "amenities": ["WiFi", "AC", "TV"],
      "floor": 1,
      "description": "Cozy double room with ocean view"
    },
    {
      "id": 2,
      "roomNumber": "102",
      "capacity": 4,
      "pricePerNight": 250.00,
      "status": "OCCUPIED",
      "amenities": ["WiFi", "AC", "TV", "Balcony"],
      "floor": 1,
      "description": "Family suite"
    }
  ],
  "totalPages": 5,
  "totalElements": 48,
  "number": 0,
  "size": 10
}

Errors:
- 401: Unauthorized
```

### 2. Get Room by ID
```http
GET /rooms/{roomId}
Header: Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "id": 1,
  "roomNumber": "101",
  "capacity": 2,
  "pricePerNight": 150.00,
  "status": "AVAILABLE",
  "amenities": ["WiFi", "AC", "TV"],
  "floor": 1,
  "description": "Cozy double room with ocean view"
}

Errors:
- 401: Unauthorized
- 404: Room not found
```

### 3. Create Room (Admin Only)
```http
POST /rooms
Header: Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
Role: ADMIN

{
  "roomNumber": "105",
  "capacity": 3,
  "pricePerNight": 200.00,
  "status": "AVAILABLE",
  "amenities": ["WiFi", "AC", "TV", "Kitchenette"],
  "floor": 1,
  "description": "Triple room with kitchenette"
}

Response: 201 Created
{
  "id": 5,
  "roomNumber": "105",
  "capacity": 3,
  "pricePerNight": 200.00,
  "status": "AVAILABLE",
  "amenities": ["WiFi", "AC", "TV", "Kitchenette"],
  "floor": 1,
  "description": "Triple room with kitchenette"
}

Errors:
- 401: Unauthorized
- 403: Forbidden (not admin)
- 409: Room number already exists
- 422: Invalid input
```

### 4. Update Room (Admin Only)
```http
PUT /rooms/{roomId}
Header: Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
Role: ADMIN

{
  "pricePerNight": 220.00,
  "status": "MAINTENANCE",
  "amenities": ["WiFi", "AC", "TV", "Kitchenette", "Washer"]
}

Response: 200 OK
{
  "id": 5,
  "roomNumber": "105",
  "capacity": 3,
  "pricePerNight": 220.00,
  "status": "MAINTENANCE",
  "amenities": ["WiFi", "AC", "TV", "Kitchenette", "Washer"],
  "floor": 1
}

Errors:
- 401: Unauthorized
- 403: Forbidden
- 404: Room not found
- 422: Invalid input
```

### 5. Delete Room (Admin Only)
```http
DELETE /rooms/{roomId}
Header: Authorization: Bearer <JWT_TOKEN>
Role: ADMIN

Response: 204 No Content

Errors:
- 401: Unauthorized
- 403: Forbidden
- 404: Room not found
```

---

## 📅 Reservation Endpoints

### 1. Get All Reservations
```http
GET /reservations
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - page=0 (optional)
  - size=10 (optional)
  - status=CONFIRMED (optional)

Response: 200 OK
{
  "content": [
    {
      "id": 1,
      "roomId": 1,
      "userId": 1,
      "roomNumber": "101",
      "checkInDate": "2024-02-20",
      "checkOutDate": "2024-02-22",
      "totalPrice": 300.00,
      "status": "CONFIRMED",
      "specialRequests": "High floor preferred",
      "createdAt": "2024-02-15T10:00:00Z"
    }
  ],
  "totalPages": 3,
  "totalElements": 28
}

Errors:
- 401: Unauthorized
```

### 2. Get Reservation by ID
```http
GET /reservations/{reservationId}
Header: Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "id": 1,
  "roomId": 1,
  "userId": 1,
  "roomNumber": "101",
  "checkInDate": "2024-02-20",
  "checkOutDate": "2024-02-22",
  "totalPrice": 300.00,
  "status": "CONFIRMED",
  "specialRequests": "High floor preferred"
}

Errors:
- 401: Unauthorized
- 404: Reservation not found
```

### 3. Create Reservation
```http
POST /reservations
Header: Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "roomId": 2,
  "checkInDate": "2024-03-01",
  "checkOutDate": "2024-03-05",
  "specialRequests": "Quiet room, city view"
}

Response: 201 Created
{
  "id": 15,
  "roomId": 2,
  "userId": 1,
  "roomNumber": "102",
  "checkInDate": "2024-03-01",
  "checkOutDate": "2024-03-05",
  "totalPrice": 1000.00,
  "status": "CONFIRMED",
  "specialRequests": "Quiet room, city view"
}

Errors:
- 401: Unauthorized
- 404: Room not found
- 409: Room not available for selected dates
- 422: Invalid date range (checkout before checkin)
```

### 4. Update Reservation
```http
PUT /reservations/{reservationId}
Header: Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "checkOutDate": "2024-03-06",
  "specialRequests": "Late checkout requested"
}

Response: 200 OK
{
  "id": 15,
  "roomId": 2,
  "userId": 1,
  "roomNumber": "102",
  "checkInDate": "2024-03-01",
  "checkOutDate": "2024-03-06",
  "totalPrice": 1250.00,
  "status": "CONFIRMED",
  "specialRequests": "Late checkout requested"
}

Errors:
- 401: Unauthorized
- 404: Reservation not found
- 409: New dates conflict with existing reservation
```

### 5. Cancel Reservation
```http
DELETE /reservations/{reservationId}
Header: Authorization: Bearer <JWT_TOKEN>

Response: 200 OK
{
  "id": 15,
  "status": "CANCELLED",
  "cancelledAt": "2024-02-18T15:30:00Z"
}

Errors:
- 401: Unauthorized
- 404: Reservation not found
- 409: Cannot cancel completed reservation
```

### 6. Check Available Rooms
```http
GET /reservations/available
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - checkInDate=2024-03-01 (required)
  - checkOutDate=2024-03-05 (required)
  - capacity=2 (optional)

Response: 200 OK
{
  "availableRooms": [
    {
      "id": 1,
      "roomNumber": "101",
      "capacity": 2,
      "pricePerNight": 150.00,
      "amenities": ["WiFi", "AC", "TV"]
    },
    {
      "id": 3,
      "roomNumber": "103",
      "capacity": 2,
      "pricePerNight": 175.00,
      "amenities": ["WiFi", "AC", "TV", "Balcony"]
    }
  ],
  "count": 2
}

Errors:
- 400: Invalid date format
- 422: Checkout before checkin
```

---

## 📊 Reports Endpoints (Analytics)

### 1. Monthly Reservations Report
```http
GET /reports/monthly-reservations
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - month=2024-02 (optional, default current month)

Response: 200 OK
{
  "month": "2024-02",
  "totalReservations": 45,
  "confirmedReservations": 40,
  "cancelledReservations": 5,
  "averageOccupancy": 78.5,
  "reservationsByDay": {
    "2024-02-01": 2,
    "2024-02-02": 3,
    ...
  },
  "topRooms": [
    {
      "roomNumber": "102",
      "reservations": 12
    }
  ]
}

Errors:
- 401: Unauthorized
- 400: Invalid month format
```

### 2. Revenue Analysis Report
```http
GET /reports/revenue-analysis
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - startDate=2024-01-01 (optional)
  - endDate=2024-02-28 (optional)

Response: 200 OK
{
  "periodStart": "2024-01-01",
  "periodEnd": "2024-02-28",
  "totalRevenue": 45000.00,
  "averageDailyRevenue": 750.00,
  "highestRevenueDay": "2024-02-14",
  "highestRevenueAmount": 2500.00,
  "revenueByRoom": {
    "102": 12000.00,
    "105": 10500.00
  },
  "revenueGrowthPercentage": 12.5
}

Errors:
- 401: Unauthorized
- 400: Invalid date format
```

### 3. Occupancy Rates Report
```http
GET /reports/occupancy-rates
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - month=2024-02 (optional)

Response: 200 OK
{
  "month": "2024-02",
  "totalCapacity": 2880,
  "occupiedNights": 2268,
  "occupancyRate": 78.75,
  "averageOccupancyByFloor": {
    "floor1": 82.0,
    "floor2": 75.0,
    "floor3": 78.0
  },
  "occupancyTrend": [
    {"day": "2024-02-01", "rate": 72.0},
    {"day": "2024-02-02", "rate": 74.5}
  ]
}

Errors:
- 401: Unauthorized
- 400: Invalid month format
```

### 4. Customer Statistics Report
```http
GET /reports/customer-statistics
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - month=2024-02 (optional)

Response: 200 OK
{
  "month": "2024-02",
  "totalCustomers": 285,
  "newCustomers": 42,
  "returningCustomers": 243,
  "customerRetentionRate": 85.3,
  "averageCustomerSpend": 157.89,
  "mostActiveCustomer": {
    "id": 5,
    "name": "Jane Smith",
    "reservations": 8
  },
  "customersBySegment": {
    "business": 120,
    "leisure": 165
  }
}

Errors:
- 401: Unauthorized
- 400: Invalid month format
```

### 5. Income Forecast Report
```http
GET /reports/income-forecast
Header: Authorization: Bearer <JWT_TOKEN>
Query Parameters:
  - forecastMonths=3 (optional, default 3)

Response: 200 OK
{
  "currentMonth": "2024-02",
  "forecast": [
    {
      "month": "2024-03",
      "projectedRevenue": 48000.00,
      "confidence": 0.92
    },
    {
      "month": "2024-04",
      "projectedRevenue": 52000.00,
      "confidence": 0.85
    },
    {
      "month": "2024-05",
      "projectedRevenue": 55000.00,
      "confidence": 0.78
    }
  ],
  "growthTrend": "Upward",
  "seasonalFactors": "Spring peak season approaching"
}

Errors:
- 401: Unauthorized
```

---

## ❌ Error Responses

### 400 Bad Request
```json
{
  "status": 400,
  "message": "Invalid input provided",
  "errors": {
    "email": "Invalid email format",
    "password": "Password must be at least 8 characters"
  },
  "timestamp": "2024-02-18T15:30:00Z"
}
```

### 401 Unauthorized
```json
{
  "status": 401,
  "message": "Unauthorized - JWT token is missing or invalid",
  "timestamp": "2024-02-18T15:30:00Z"
}
```

### 403 Forbidden
```json
{
  "status": 403,
  "message": "Access denied - Insufficient permissions",
  "requiredRole": "ADMIN",
  "timestamp": "2024-02-18T15:30:00Z"
}
```

### 404 Not Found
```json
{
  "status": 404,
  "message": "Resource not found",
  "resourceType": "Room",
  "resourceId": 999,
  "timestamp": "2024-02-18T15:30:00Z"
}
```

### 409 Conflict
```json
{
  "status": 409,
  "message": "Resource conflict",
  "detail": "Room not available for selected dates (2024-03-01 to 2024-03-05)",
  "conflictingReservations": [
    {
      "id": 12,
      "checkInDate": "2024-03-02",
      "checkOutDate": "2024-03-04"
    }
  ],
  "timestamp": "2024-02-18T15:30:00Z"
}
```

### 422 Unprocessable Entity
```json
{
  "status": 422,
  "message": "Validation failed",
  "validationErrors": {
    "checkOutDate": "Check-out date must be after check-in date"
  },
  "timestamp": "2024-02-18T15:30:00Z"
}
```

### 500 Internal Server Error
```json
{
  "status": 500,
  "message": "Internal server error",
  "errorId": "ERR-2024-02-18-001",
  "timestamp": "2024-02-18T15:30:00Z"
}
```

---

## 🔄 Common Request/Response Patterns

### Pagination
```http
GET /rooms?page=0&size=10

Response includes:
- content: Array of items
- totalPages: Total number of pages
- totalElements: Total count of items
- number: Current page number
- size: Items per page
```

### Date Format
All dates should be in ISO 8601 format: `YYYY-MM-DD`
```
Example: 2024-02-18
```

### Timestamps
All timestamps are in ISO 8601 format with timezone: `YYYY-MM-DDTHH:mm:ssZ`
```
Example: 2024-02-18T15:30:00Z
```

---

## 🔑 Rate Limiting
- **Limit**: 1000 requests per hour per user
- **Header**: `X-RateLimit-Remaining`
- **Status**: 429 Too Many Requests when exceeded

---

## 📝 CORS Headers
```
Access-Control-Allow-Origin: *
Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
Access-Control-Allow-Headers: Content-Type, Authorization
Access-Control-Max-Age: 3600
```

---

**API Version**: 1.0
**Last Updated**: February 18, 2026
**Status**: Production ✅
