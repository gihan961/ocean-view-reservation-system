# 🔍 STEP 9 - INPUT VALIDATION GUIDE

## Overview

STEP 9 implements comprehensive input validation and error handling for the Ocean View Reservation System backend. This includes:

- ✅ Required field validation
- ✅ Email validation
- ✅ Phone number validation
- ✅ Date range validation (check-out must be after check-in)
- ✅ Prevent reservation date conflicts (room double booking)
- ✅ Prevent duplicate reservation numbers
- ✅ Global exception handler with standardized error responses

---

## 📦 New Components

### 1. **Exception Classes** (3 new)

#### `ValidationException.java`
- Thrown when input validation fails
- Returns **400 Bad Request**
- Centralized validation error handling

#### `DuplicateReservationException.java`
- Thrown when attempting to create duplicate reservation
- Returns **409 Conflict**
- Prevents room double booking

#### Updated `GlobalExceptionHandler.java`
- Enhanced with 6 exception handlers
- Standardized error response format
- Field-level error reporting for JSR-303 violations

### 2. **Utility Classes** (1 new)

#### `InputValidator.java`
- Static utility methods for validation
- 20+ validation methods
- Centralized validation logic

**Methods:**
```java
// Required field validation
validateRequired(String value, String fieldName)
validateNotNull(Object value, String fieldName)

// String validation
validateLength(String value, int minLength, int maxLength, String fieldName)
validateEmail(String email)
validatePhoneNumber(String phoneNumber)
validateGuestName(String guestName)
validateNotes(String notes)

// Numeric validation
validatePositive(long value, String fieldName)
validatePositive(int value, String fieldName)
validateRange(int value, int minValue, int maxValue, String fieldName)
validateNumberOfGuests(int numberOfGuests)
validateGuestCountAgainstCapacity(int numberOfGuests, int roomCapacity)

// Date validation
validateDateRange(LocalDate checkInDate, LocalDate checkOutDate)
validateCheckInDateNotInPast(LocalDate checkInDate)
validateMinimumStay(LocalDate checkInDate, LocalDate checkOutDate)
validateMaximumFutureDate(LocalDate checkOutDate)

// Reservation validation
validateReservationNumber(String reservationNumber)
```

### 3. **Custom Validators** (2 new)

#### `ValidDateRange.java`
- Custom JSR-303 annotation
- Validates date range at class level
- Used on `ReservationRequestDTO`

#### `ValidDateRangeValidator.java`
- Implements `ConstraintValidator`
- Checks check-out after check-in
- Integrates with Spring's validation framework

---

## 🔄 Updated Components

### 1. **ReservationRequestDTO.java**
**Changes:**
- Added `@ValidDateRange` annotation for cross-field validation
- Improved phone pattern regex (supports international formats)
- Enhanced Javadoc documentation
- Better error messages

**Validation Patterns:**
```
Phone: +1 (555) 123-4567, +1-555-123-4567, +1 555 123 4567, 15551234567
Email: RFC 5322 simplified pattern
Date Range: check-out must be after check-in
Date Past Check: check-in cannot be before today
```

### 2. **ReservationService.java**
**Changes:**
- Accepts `ReservationRequestDTO` instead of `ReservationDTO`
- Uses `InputValidator` for all validation
- Comprehensive validation chain:
  1. Required fields
  2. Format validation (email, phone, name)
  3. Range validation (guests, capacity)
  4. Date validation (range, past check, minimum stay)
  5. Resource availability check
  6. Duplicate prevention

### 3. **GlobalExceptionHandler.java**
**New Handlers:**
```
1. ValidationException → 400 Bad Request
2. ResourceNotFoundException → 404 Not Found
3. InvalidReservationException → 400 Bad Request
4. DuplicateReservationException → 409 Conflict
5. MethodArgumentNotValidException → 400 Bad Request (JSR-303)
6. Exception → 500 Internal Server Error
```

**Response Format:**
```json
{
  "timestamp": "2026-02-16T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Email format is invalid: invalid-email",
  "path": "/api/reservations",
  "fieldErrors": {
    "email": "Invalid email format",
    "phone": "Invalid phone format"
  }
}
```

---

## ✅ Validation Rules

### Required Fields
| Field | Type | Error Message |
|-------|------|---------------|
| Room ID | Long | "Room ID is required" |
| Guest Name | String | "Guest name is required" |
| Guest Email | String | "Guest email is required" |
| Guest Phone | String | "Guest phone is required" |
| Check-in Date | LocalDate | "Check-in date is required" |
| Check-out Date | LocalDate | "Check-out date is required" |
| Number of Guests | Integer | "Number of guests is required" |

### Format Validation
| Field | Pattern/Rule | Error Message |
|-------|--------------|---------------|
| Email | RFC 5322 | "Email format is invalid: {email}" |
| Phone | International formats | "Phone number format is invalid: {phone}" |
| Guest Name | 2-100 characters | "Guest name must be 2-100 characters" |
| Notes | Max 500 characters | "Notes cannot exceed 500 characters" |

### Date Validation
| Rule | Error Message |
|------|---------------|
| Check-out after Check-in | "Check-out date must be after check-in date" |
| Check-in not in past | "Check-in date cannot be in the past" |
| Minimum 1 night stay | "Minimum stay is 1 night" |
| Max 2 years future | "Check-out date cannot be more than 2 years in the future" |

### Guest/Room Validation
| Rule | Error Message |
|------|---------------|
| Guests 1-6 | "Number of guests must be between 1 and 6" |
| Not exceed capacity | "Number of guests ({guests}) exceeds room capacity ({capacity})" |

### Business Logic Validation
| Rule | Error Message | HTTP Code |
|------|---------------|-----------|
| Room exists | "Room not found with ID: {id}" | 404 |
| Room not booked | "Room is already booked for the selected dates..." | 409 |
| Status valid | "Invalid reservation status: {status}" | 400 |
| Not checked out | "Cannot cancel a checked-out reservation" | 400 |

---

## 📝 Usage Examples

### Example 1: Valid Reservation Creation
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestName": "John Doe",
    "guestEmail": "john.doe@example.com",
    "guestPhone": "+1 (555) 123-4567",
    "checkInDate": "2026-03-15",
    "checkOutDate": "2026-03-20",
    "numberOfGuests": 2,
    "notes": "Late arrival expected"
  }'
```

**Response: 201 Created**
```json
{
  "id": 1,
  "roomId": 1,
  "roomType": "Deluxe Ocean View",
  "roomNumber": "301",
  "guestName": "John Doe",
  "status": "PENDING",
  "totalPrice": 1000.00
}
```

### Example 2: Invalid Email Format
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestName": "John Doe",
    "guestEmail": "invalid-email",
    "guestPhone": "+1 (555) 123-4567",
    "checkInDate": "2026-03-15",
    "checkOutDate": "2026-03-20",
    "numberOfGuests": 2
  }'
```

**Response: 400 Bad Request**
```json
{
  "timestamp": "2026-02-16T10:35:22.123456",
  "status": 400,
  "error": "Validation Error",
  "message": "Email format is invalid: invalid-email",
  "path": "/api/reservations",
  "fieldErrors": {
    "guestEmail": "Guest email should be valid"
  }
}
```

### Example 3: Invalid Phone Format
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestName": "John Doe",
    "guestEmail": "john@example.com",
    "guestPhone": "123",
    "checkInDate": "2026-03-15",
    "checkOutDate": "2026-03-20",
    "numberOfGuests": 2
  }'
```

**Response: 400 Bad Request**
```json
{
  "timestamp": "2026-02-16T10:36:15.789012",
  "status": 400,
  "error": "Validation Error",
  "message": "Phone number format is invalid: 123",
  "path": "/api/reservations"
}
```

### Example 4: Check-out Before Check-in
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestName": "John Doe",
    "guestEmail": "john@example.com",
    "guestPhone": "+1 (555) 123-4567",
    "checkInDate": "2026-03-20",
    "checkOutDate": "2026-03-15",
    "numberOfGuests": 2
  }'
```

**Response: 400 Bad Request**
```json
{
  "timestamp": "2026-02-16T10:37:08.456789",
  "status": 400,
  "error": "Validation Error",
  "message": "Check-out date must be after check-in date",
  "path": "/api/reservations"
}
```

### Example 5: Room Double Booking (Duplicate Date Conflict)
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestName": "Jane Smith",
    "guestEmail": "jane@example.com",
    "guestPhone": "+1-555-987-6543",
    "checkInDate": "2026-03-15",
    "checkOutDate": "2026-03-18",
    "numberOfGuests": 2
  }'
```

**Response: 409 Conflict**
```json
{
  "timestamp": "2026-02-16T10:38:45.234567",
  "status": 409,
  "error": "Conflict",
  "message": "Room is already booked for the selected dates (2026-03-15 to 2026-03-18)",
  "path": "/api/reservations"
}
```

### Example 6: Guest Count Exceeds Room Capacity
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestName": "John Doe",
    "guestEmail": "john@example.com",
    "guestPhone": "+1 (555) 123-4567",
    "checkInDate": "2026-03-15",
    "checkOutDate": "2026-03-20",
    "numberOfGuests": 8
  }'
```

**Response: 400 Bad Request**
```json
{
  "timestamp": "2026-02-16T10:39:22.567890",
  "status": 400,
  "error": "Validation Error",
  "message": "Number of guests (8) exceeds room capacity (6)",
  "path": "/api/reservations"
}
```

### Example 7: Multiple Validation Errors
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 1,
    "guestName": "J",
    "guestEmail": "invalid",
    "guestPhone": "123",
    "checkInDate": "2026-03-20",
    "checkOutDate": "2026-03-15",
    "numberOfGuests": 8
  }'
```

**Response: 400 Bad Request**
```json
{
  "timestamp": "2026-02-16T10:40:00.000000",
  "status": 400,
  "error": "Validation Error",
  "message": "Request validation failed",
  "path": "/api/reservations",
  "fieldErrors": {
    "guestName": "Guest name must be 2-100 characters",
    "guestEmail": "Guest email should be valid",
    "guestPhone": "Guest phone must be valid (e.g., +1 (555) 123-4567)",
    "numberOfGuests": "Number of guests cannot exceed 6"
  }
}
```

---

## 🧪 Testing Scenarios

### Positive Test Cases
1. ✅ Create reservation with all valid data
2. ✅ Valid international phone numbers (+44, +1, +86, etc.)
3. ✅ Various email formats (firstname.lastname@domain.co.uk)
4. ✅ Minimum guests (1) and maximum (6)
5. ✅ Dates 2 years in future (accepted)
6. ✅ Same-day check-in and late check-out

### Negative Test Cases
1. ❌ Missing required fields
2. ❌ Invalid email format
3. ❌ Invalid phone format
4. ❌ Check-out before check-in
5. ❌ Check-in in the past
6. ❌ Room capacity exceeded
7. ❌ Room already booked for dates
8. ❌ Non-existent room ID
9. ❌ Check-out more than 2 years future
10. ❌ Less than 1 night stay

---

## 📊 Error Response Codes

| HTTP Code | Scenario | Exception |
|-----------|----------|-----------|
| **200** | Get request successful | N/A |
| **201** | Reservation created successfully | N/A |
| **204** | Delete successful (no content) | N/A |
| **400** | Required field missing | ValidationException |
| **400** | Invalid format (email, phone, etc.) | ValidationException |
| **400** | Invalid date range | ValidationException |
| **400** | Business logic violation | InvalidReservationException |
| **404** | Resource not found | ResourceNotFoundException |
| **409** | Room double booking / Conflict | DuplicateReservationException |
| **500** | Server error | Exception |

---

## 🔐 Security Considerations

### SQL Injection Prevention
- All user input goes through DTOs with validation
- JPA repositories use parameterized queries
- No string concatenation in database queries

### XSS Prevention
- User input validated on backend
- API returns JSON (not HTML)
- All strings sanitized through validation

### Input Sanitization
- Email format enforced via regex
- Phone format enforced via regex
- String lengths limited
- No special characters in reservation numbers

---

## 📋 Implementation Checklist

✅ **Exception Classes**
- [x] ValidationException created
- [x] DuplicateReservationException created
- [x] GlobalExceptionHandler updated

✅ **Validation Utility**
- [x] InputValidator class created (20+ methods)
- [x] Custom ValidDateRange annotation
- [x] ValidDateRangeValidator implementation

✅ **DTOs**
- [x] ReservationRequestDTO updated with validators
- [x] Phone pattern enhanced
- [x] Custom validator integration

✅ **Service Layer**
- [x] ReservationService updated
- [x] Comprehensive validation chain
- [x] Error handling with specific exceptions
- [x] Duplicate prevention logic

✅ **Error Handling**
- [x] Global exception handler
- [x] Field-level error reporting
- [x] Standardized response format
- [x] Request path tracking

---

## 🚀 Deployment Notes

### Configuration
No additional configuration needed. Validation rules are:
- Hardcoded in validators
- Enforced at startup
- Applied to all API endpoints

### Testing
Before deployment, verify:
```bash
# Test required field validation
POST /api/reservations with missing fields → 400

# Test format validation
POST /api/reservations with invalid email → 400

# Test date validation
POST /api/reservations with check-out before check-in → 400

# Test double booking prevention
POST /api/reservations with conflicting dates → 409

# Test successful creation
POST /api/reservations with all valid data → 201
```

---

## 📞 Support

For questions about validation:
1. See `InputValidator.java` for all validation methods
2. Check `GlobalExceptionHandler.java` for error handling
3. Review `ReservationRequestDTO.java` for DTO validation
4. Check service layer for business logic validation

---

**Version**: 1.0  
**Last Updated**: February 16, 2026  
**Status**: ✅ Production Ready
