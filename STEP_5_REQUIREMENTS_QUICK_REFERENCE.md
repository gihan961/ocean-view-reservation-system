# STEP 5 - Requirements Quick Reference

**Version**: 1.0.0  
**Date**: February 15, 2026  
**Purpose**: Quick lookup for functional and non-functional requirements

---

## 🎯 Functional Requirements at a Glance

### FR-1: Authentication & Authorization

**FR-1.1 - User Login**
- Email + password authentication
- BCrypt password hashing (salt rounds ≥ 10)
- Failed login lockout: 3 attempts → 30-minute lockout
- Session timeout: 30 minutes inactivity

**FR-1.2 - User Logout**
- Session invalidation
- Sensitive data cleared

**FR-1.3 - Role-Based Access Control**
- ADMIN: Full access
- STAFF: Reservation/room management
- GUEST: Own reservations only

### FR-2: Room Management

**FR-2.1 - View Available Rooms**
- Search by check-in, check-out, guest count
- Filter by room type
- Shows: room number, type, capacity, price, total cost
- Query target: < 500ms

**FR-2.2 - View Room Details**
- Room information, amenities, price
- Recent ratings and reviews
- Average rating display

**FR-2.3 - Manage Room Inventory (Staff/Admin)**
- Update room status, price, amenities
- View occupancy rates
- Restrict to staff/admin only

### FR-3: Reservation Management

**FR-3.1 - Create Reservation**
- Select room, dates, guests
- Generate unique reservation number (RES-YYYY-XXXX)
- Prevent double-booking
- Send confirmation email (< 5 seconds)
- Status: PENDING, Payment: UNPAID

**FR-3.2 - View My Reservations**
- List all user reservations
- Filter by status
- Sort by date

**FR-3.3 - View Reservation Details**
- Full reservation information
- Action buttons based on status
- Guest/staff/admin views differ

**FR-3.4 - Modify Reservation**
- PENDING: All fields
- CONFIRMED: Dates + special requests only
- Recalculate cost
- Send confirmation email

**FR-3.5 - Cancel Reservation**
- Refund policy:
  - PENDING: 100%
  - 7+ days before: 90%
  - 3-7 days before: 50%
  - < 3 days: 0%

### FR-4: Billing & Payments

**FR-4.1 - View Bill**
- Room charges (nightly × nights)
- Tax (10% of subtotal)
- Additional charges/discounts
- **Formula**: Total = (nightly × nights + other) × 1.10

**FR-4.2 - Process Payment**
- Bank transfer (Phase 1)
- Payment status: UNPAID → PAID
- Transaction logged
- Confirmation email

### FR-5: Rating & Feedback

**FR-5.1 - Rate Room**
- 1-5 star rating
- Optional comment (≤ 500 chars)
- Only after checkout
- Cannot rate same reservation twice

**FR-5.2 - View Ratings**
- Average rating (to 1 decimal place)
- Rating distribution (1-5 star counts)
- Recent comments (sorted newest first)

### FR-6: Help & Support

**FR-6.1 - Help Section**
- FAQ, user guides, contact support
- Searchable content
- No authentication required

**FR-6.2 - Notifications**
- Email on: reservation created/modified/cancelled, payment, check-in reminder, rating reply
- In-app notification bell with unread count

### FR-7: Session Management

**FR-7.1 - Session Timeout**
- 30 minutes inactivity
- Warning modal 5 minutes before timeout
- User can extend via "Continue" button

**FR-7.2 - Concurrent Sessions**
- Multiple sessions per device allowed
- Session IDs unique and secure
- "Logout all" option available

### FR-8: Data Validation

**FR-8.1 - Input Validation**

| Field | Rule | Error |
|-------|------|-------|
| Email | RFC 5322, ≤ 100 chars | Invalid email format |
| Password | ≥ 8 chars, 1 uppercase, 1 number | Password requirements |
| Phone | E.164 format (optional) | Invalid phone format |
| Date | ISO 8601, valid range | Invalid date |
| Special Requests | ≤ 500 chars | Too long |
| Guest Count | 1-6 | Invalid count |
| Rating | 1-5 integer | Rating must be 1-5 |
| Price | Decimal ≥ 0 | Invalid price |

**FR-8.2 - Data Integrity**
- Checkout > check-in (date constraint)
- Guest count > 0
- No double-booking
- User can only modify own data
- Valid status transitions

---

## 📊 Non-Functional Requirements at a Glance

### NFR-1: Security

| Requirement | Implementation |
|-------------|-----------------|
| Authentication | BCrypt password hashing, session-based |
| Authorization | RBAC via @PreAuthorize, data filtering |
| Transport Security | HTTPS only (TLS 1.3), HSTS header |
| Data Protection | No plaintext passwords, no card storage |
| Audit Logging | All significant actions logged |
| Input Sanitization | Parameterized SQL, output encoding |

### NFR-2: Scalability

| Metric | Target | Strategy |
|--------|--------|----------|
| Concurrent Users | 100+ | Connection pooling, thread management |
| Data Volume | 10,000 rooms, 100,000 reservations | Indexing, pagination |
| Database | 1M+ records | Normalized schema, query optimization |

### NFR-3: Data Integrity

| Principle | Implementation |
|-----------|-----------------|
| ACID | InnoDB, Spring @Transactional |
| Referential Integrity | Foreign keys with CASCADE/RESTRICT |
| Data Consistency | Constraints at app + DB level |
| Concurrency | Transaction isolation |

### NFR-4: Performance

| Endpoint | Target | Notes |
|----------|--------|-------|
| Login | < 500ms | Crypto operations |
| Room Search | < 500ms | Complex query |
| View Reservation | < 200ms | Simple lookup |
| Create Reservation | < 1000ms | Email + DB |
| View Bill | < 200ms | Calculation |
| Database Query | < 100ms | All operations |
| Memory | < 512MB | At startup |
| Concurrent Load | 100+ users | At 95th percentile |

### NFR-5: Maintainability

| Aspect | Standard |
|--------|----------|
| Code Quality | Google Java Style Guide, SOLID |
| Testing | ≥ 80% code coverage |
| Documentation | Architecture, API, setup guides |
| Testability | Unit + integration + E2E tests |

### NFR-6: Usability

| Aspect | Standard |
|--------|----------|
| Responsiveness | Mobile (320px) to 4K |
| Accessibility | WCAG 2.1 AA |
| Error Messages | Clear, actionable, non-technical |
| Help Resources | FAQ, guides, support form |
| Page Load | < 3 seconds on 4G |

---

## 🏗️ Component Mapping

### Backend Services

```
AuthenticationService
  ├─ login(email, password) → SessionToken
  ├─ logout() → void
  └─ changePassword() → void

RoomService
  ├─ findAvailableRooms(checkIn, checkOut, guests) → List<RoomDTO>
  ├─ getRoomById(roomId) → RoomDTO
  └─ updateRoomStatus(roomId, status) → void

ReservationService
  ├─ createReservation(request) → ReservationDTO
  ├─ getUserReservations(userId) → List<ReservationDTO>
  ├─ getReservationDetails(reservationId) → ReservationDTO
  ├─ modifyReservation(reservationId, updates) → ReservationDTO
  └─ cancelReservation(reservationId, reason) → CancellationDTO

BillingService
  ├─ calculateBill(reservationId) → BillDTO
  └─ calculateRefund(reservation) → RefundDTO

PaymentService
  ├─ processPayment(payment) → PaymentResultDTO
  └─ refund(paymentId) → RefundResultDTO

RatingService
  ├─ addRating(reservationId, rating) → RatingDTO
  └─ getRoomRatings(roomId) → RoomRatingsDTO

NotificationService
  └─ sendNotification(event) → void
```

### REST Endpoints

```
POST /api/auth/login
  Request: { email, password }
  Response: { sessionId, userId, role }

POST /api/auth/logout
  Response: { message }

GET /api/rooms/available?checkInDate=...&checkOutDate=...&guests=...
  Response: [ { roomId, number, type, price, total } ]

GET /api/rooms/{roomId}
  Response: { room details + ratings }

POST /api/reservations
  Request: { roomId, checkInDate, checkOutDate, guests, specialRequests }
  Response: { reservationId, number, status, totalCost }

GET /api/reservations/my
  Response: [ { reservation } ]

GET /api/reservations/{reservationId}
  Response: { reservation details }

PUT /api/reservations/{reservationId}
  Request: { checkInDate, checkOutDate, specialRequests }
  Response: { updated reservation }

DELETE /api/reservations/{reservationId}
  Response: { cancellationReason, refundAmount }

GET /api/billing/{reservationId}
  Response: { roomCharges, tax, total }

POST /api/payments
  Request: { reservationId, amount, method }
  Response: { paymentId, status }

POST /api/ratings
  Request: { reservationId, rating, comment }
  Response: { ratingId }

GET /api/ratings/rooms/{roomId}
  Response: { averageRating, distribution, comments }
```

---

## 📅 Implementation Timeline

| Phase | Duration | Features | Components |
|-------|----------|----------|-----------|
| **Phase 1** | Week 1-2 | Core CRUD | Auth, Rooms, Basic Reservations, Billing |
| **Phase 2** | Week 3-4 | Advanced | Reservation modifications, Payments, Ratings, Notifications |
| **Phase 3** | Week 5 | Polish | Sessions, Validation, Testing, QA |

---

## ✅ Verification Checklist

### Before Implementation Start
- [ ] All requirements understood
- [ ] Architecture reviewed
- [ ] Database schema ready (✅ STEP 4)
- [ ] Technology stack agreed
- [ ] Team assignments made

### During Implementation
- [ ] Unit tests >= 80% coverage
- [ ] Integration tests for workflows
- [ ] All endpoints tested
- [ ] Performance benchmarks met
- [ ] Security review completed

### Before Production Deploy
- [ ] All acceptance criteria passed
- [ ] Load testing (100+ concurrent users)
- [ ] Security audit passed
- [ ] Documentation complete
- [ ] User training completed

---

## 🚨 Critical Success Factors

1. **No Double-Booking**: Reservation system must prevent overlapping bookings
2. **Accurate Billing**: Cost calculation must be exact to 2 decimal places
3. **Session Security**: Session timeout and authentication must work reliably
4. **Performance**: All endpoints must meet response time targets
5. **Data Integrity**: Database constraints enforce at application + DB level
6. **User Experience**: Error messages must be clear and helpful

---

## 📞 Key Contacts

| Role | Owner | Contact |
|------|-------|---------|
| Product Manager | TBD | TBD |
| Technical Lead | TBD | TBD |
| QA Lead | TBD | TBD |
| Database DBA | TBD | TBD |

---

## 📚 Related Documents

- `STEP_5_SYSTEM_REQUIREMENTS.md` - Detailed specifications
- `STEP_5_FUNCTIONAL_REQUIREMENTS_MATRIX.md` - Traceability matrix
- `STEP_4_DATABASE_SCHEMA.md` - Database design
- `STEP_3_DEPENDENCIES_CONFIGURATION.md` - Technology stack

---

## 🎓 Glossary

| Term | Definition |
|------|-----------|
| FR | Functional Requirement |
| NFR | Non-Functional Requirement |
| RBAC | Role-Based Access Control |
| API | Application Programming Interface |
| DTO | Data Transfer Object |
| ACID | Atomicity, Consistency, Isolation, Durability |
| Session | User authenticated interaction period |
| Double-booking | Two reservations for same room/dates |
| Refund | Money returned to guest on cancellation |
| Rating | Guest feedback (1-5 stars) |

---

**Document Version**: 1.0.0  
**Last Updated**: February 15, 2026  
**Status**: DRAFT - Ready for Review

*Use this as a quick lookup guide. Refer to STEP_5_SYSTEM_REQUIREMENTS.md for detailed specifications.*
