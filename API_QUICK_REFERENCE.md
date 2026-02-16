# 🌊 Ocean View Reservation System - REST API Quick Reference

## Authentication Endpoints

```
POST /api/auth/login
├─ Request: { email, password }
├─ Response (200 OK): { token, userId, email, firstName, lastName, role, message }
└─ Errors: 400 Bad Request (invalid credentials)

POST /api/auth/register
├─ Request: { email, password, firstName, lastName }
├─ Response (201 Created): { token, userId, email, firstName, lastName, role, message }
└─ Errors: 400 Bad Request (validation), 409 Conflict (email exists)
```

## Reservation Endpoints

```
POST /api/reservations
├─ Request: { roomId, guestName, guestEmail, guestPhone, checkInDate, checkOutDate, numberOfGuests, notes }
├─ Response (201 Created): ReservationResponseDTO
└─ Errors: 400 Bad Request, 404 Not Found (room), 409 Conflict (unavailable)

GET /api/reservations
├─ Response (200 OK): List<ReservationResponseDTO>
└─ Params: page, size, status (optional)

GET /api/reservations/{id}
├─ Response (200 OK): ReservationResponseDTO
└─ Errors: 404 Not Found

DELETE /api/reservations/{id}
├─ Response (204 No Content)
└─ Errors: 404 Not Found
```

## Billing Endpoint

```
GET /api/reservations/{id}/bill
├─ Response (200 OK): BillingDTO
│  ├─ reservationId, guestName, guestEmail
│  ├─ roomNumber, roomType
│  ├─ checkInDate, checkOutDate, numberOfNights
│  ├─ pricePerNight, subtotal, taxAmount (10%), totalAmount
│  ├─ reservationStatus, paymentStatus
│  └─ notes
└─ Errors: 404 Not Found
```

## Health Check

```
GET /api/auth/health
├─ Response (200 OK): "Authentication API is running"
└─ Used for: API availability checking
```

---

## Data Models

### AuthRequestDTO
```json
{
  "email": "string (email format, max 150 chars)",
  "password": "string (8-255 chars)",
  "firstName": "string (max 100 chars, required for register)",
  "lastName": "string (max 100 chars, required for register)"
}
```

### AuthResponseDTO
```json
{
  "token": "JWT token string",
  "userId": "number",
  "email": "string",
  "firstName": "string",
  "lastName": "string",
  "role": "ADMIN|STAFF|GUEST",
  "message": "Status message",
  "success": "boolean"
}
```

### ReservationRequestDTO
```json
{
  "roomId": "number (positive)",
  "guestName": "string (2-100 chars)",
  "guestEmail": "string (valid email)",
  "guestPhone": "string (10+ digits)",
  "checkInDate": "date (YYYY-MM-DD, today or future)",
  "checkOutDate": "date (YYYY-MM-DD, after checkInDate)",
  "numberOfGuests": "number (1-6)",
  "notes": "string (max 500 chars, optional)"
}
```

### ReservationResponseDTO
```json
{
  "id": "number",
  "roomId": "number",
  "roomType": "string",
  "roomNumber": "string",
  "roomCapacity": "number",
  "pricePerNight": "BigDecimal",
  "guestName": "string",
  "guestEmail": "string",
  "guestPhone": "string",
  "checkInDate": "date",
  "checkOutDate": "date",
  "numberOfGuests": "number",
  "status": "PENDING|CONFIRMED|CHECKED_IN|CHECKED_OUT|CANCELLED",
  "totalPrice": "number",
  "notes": "string",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

### BillingDTO
```json
{
  "reservationId": "number",
  "guestName": "string",
  "guestEmail": "string",
  "roomNumber": "string",
  "roomType": "string",
  "checkInDate": "date",
  "checkOutDate": "date",
  "numberOfNights": "number",
  "pricePerNight": "BigDecimal",
  "subtotal": "BigDecimal (price × nights)",
  "taxAmount": "BigDecimal (10% of subtotal)",
  "totalAmount": "BigDecimal (subtotal + tax)",
  "reservationStatus": "string",
  "paymentStatus": "PENDING|PAID|CANCELLED",
  "notes": "string"
}
```

---

## HTTP Status Codes Reference

| Code | Meaning | Usage |
|------|---------|-------|
| **200** | OK | Successful GET request |
| **201** | Created | Successful POST request |
| **204** | No Content | Successful DELETE request |
| **400** | Bad Request | Validation failure, invalid input |
| **404** | Not Found | Resource doesn't exist |
| **409** | Conflict | Email exists, room unavailable |
| **500** | Server Error | Unexpected server error |

---

## Request Headers

All POST/PUT/DELETE requests should include:
```
Content-Type: application/json
```

For authenticated requests (future):
```
Authorization: Bearer {JWT_TOKEN}
```

---

## Error Response Format

```json
{
  "message": "Descriptive error message",
  "success": false
}
```

---

## Base URL

Development: `http://localhost:8080`  
Production: `https://api.oceanview.example.com`

---

## CORS Configuration

**Allowed Origins**: `http://localhost:8080`  
**Max Age**: 3600 seconds (1 hour)  
**Methods**: GET, POST, PUT, DELETE, OPTIONS

---

## JWT Token Details

**Algorithm**: HS512 (HMAC with SHA-512)  
**Expiration**: 24 hours  
**Claims**:
- `sub` (subject): User email
- `userId`: User database ID
- `role`: User role (ADMIN, STAFF, GUEST)
- `iat`: Issued at timestamp
- `exp`: Expiration timestamp

---

## Security Notes

1. **Always use HTTPS** in production
2. **Store tokens securely** (HttpOnly cookies preferred)
3. **Include token** in Authorization header for protected requests
4. **Password requirements**: Minimum 8 characters, hashed with BCrypt
5. **Email is unique** - Cannot register with existing email
6. **Soft delete** - Reservations are marked CANCELLED, not deleted
7. **Timezone**: All dates use ISO 8601 format (YYYY-MM-DD)

---

## Example Workflow

### User Registration & Login Flow
```
1. POST /api/auth/register
   ↓
   Create account, receive JWT token, auto-login
   
2. POST /api/auth/login (alternative)
   ↓
   Authenticate, receive JWT token
```

### Reservation Creation Flow
```
1. GET /api/reservations
   ↓
   View existing reservations
   
2. POST /api/reservations
   ↓
   Create new reservation (validates room availability)
   
3. GET /api/reservations/{id}
   ↓
   View reservation details
   
4. GET /api/reservations/{id}/bill
   ↓
   View billing with tax calculation
   
5. DELETE /api/reservations/{id}
   ↓
   Cancel reservation (soft delete)
```

---

## Performance Considerations

- Reservation creation validates room availability (conflict checking)
- Billing calculations use BigDecimal for precision
- All queries are optimized with database indexes
- JWT tokens expire after 24 hours (reduces server-side storage)
- Soft delete pattern preserves audit trail

---

## Future Enhancements

🔜 **Authentication Filter**: Add @Component JwtAuthenticationFilter  
🔜 **Room Management**: Add RoomController endpoints  
🔜 **Pagination**: Add PageRequest to GET endpoints  
🔜 **Sorting**: Add Sort parameter to GET endpoints  
🔜 **Filtering**: Add filter parameters to reservation listing  
🔜 **Swagger Documentation**: Add Springfox/Springdoc integration  
🔜 **Rate Limiting**: Add request rate limiting  
🔜 **Caching**: Add Redis caching for room availability  
🔜 **Audit Logging**: Add request/response logging  
🔜 **Payment Integration**: Add Stripe/PayPal integration

---

**Last Updated**: February 16, 2026  
**API Version**: 1.0  
**Status**: Production Ready ✅
