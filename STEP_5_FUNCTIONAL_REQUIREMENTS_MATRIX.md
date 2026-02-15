# STEP 5 - Functional Requirements Matrix

**Date**: February 15, 2026  
**Document**: Requirements Traceability Matrix (RTM)  
**Version**: 1.0.0  
**Status**: DRAFT

---

## Executive Summary

This document provides a traceability matrix connecting functional requirements to design components, tests, and acceptance criteria. It enables tracking of requirements from specification through implementation and testing.

---

## Functional Requirements Matrix

### FR-1: User Authentication & Authorization

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-1.1.1 | User login with email/password | AuthenticationService | login(email, password) | Returns valid session token | PLANNED |
| FR-1.1.2 | Password hashing with BCrypt | SecurityConfig | PasswordEncoder bean | No plaintext passwords in DB | PLANNED |
| FR-1.1.3 | Failed login lockout (3 attempts) | AuthenticationService | Lockout mechanism | Max 3 attempts → 30min lockout | PLANNED |
| FR-1.1.4 | Session timeout after 30 min | SessionManagementFilter | Activity tracking | Session invalid after 30min | PLANNED |
| FR-1.2.1 | User logout functionality | AuthenticationService | logout() | Session invalidated | PLANNED |
| FR-1.3.1 | Role-based access control | AuthorizationService | @PreAuthorize("hasRole()") | Correct roles assigned | PLANNED |
| FR-1.3.2 | Guest sees only own data | ReservationRepository | @Query filtering by userId | Guests can't access other users' data | PLANNED |

### FR-2: Room Management

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-2.1.1 | Search available rooms | RoomService | findAvailableRooms(dates, guests) | Returns only available rooms | PLANNED |
| FR-2.1.2 | Validate search dates | RoomService | Validation logic | Checkout > checkin, in valid range | PLANNED |
| FR-2.1.3 | Calculate total cost | RoomService | calculateCost(nightly, nights) | Cost = nightly × nights | PLANNED |
| FR-2.1.4 | Filter by room type | RoomService | findAvailableRooms(roomType) | Returns only matching type | PLANNED |
| FR-2.2.1 | Display room details | RoomController | /api/rooms/{roomId} | All details shown | PLANNED |
| FR-2.2.2 | Show room ratings | RoomService | getRoomRatings(roomId) | Average rating calculated | PLANNED |
| FR-2.3.1 | Update room status | AdminRoomService | updateRoomStatus(roomId, status) | Only admins/staff | PLANNED |

### FR-3: Reservation Management

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-3.1.1 | Create reservation | ReservationService | createReservation(request) | Reservation created, PENDING status | PLANNED |
| FR-3.1.2 | Generate reservation number | ReservationService | generateReservationNumber() | Format: RES-YYYY-XXXX, unique | PLANNED |
| FR-3.1.3 | Prevent double-booking | ReservationService | Conflict checking | No overlapping reservations | PLANNED |
| FR-3.1.4 | Send confirmation email | EmailService | sendReservationConfirmation() | Email sent within 5 seconds | PLANNED |
| FR-3.2.1 | View user reservations | ReservationService | getUserReservations(userId) | Returns only user's reservations | PLANNED |
| FR-3.2.2 | Filter by status | ReservationService | Filter by status enum | PENDING, CONFIRMED, etc. | PLANNED |
| FR-3.3.1 | View reservation details | ReservationService | getReservationDetails(id) | Full details displayed | PLANNED |
| FR-3.4.1 | Modify dates | ReservationService | modifyReservation(id, newDates) | Dates updated, conflicts checked | PLANNED |
| FR-3.4.2 | Recalculate cost | ReservationService | calculateCost(newDates) | New total calculated | PLANNED |
| FR-3.5.1 | Cancel reservation | ReservationService | cancelReservation(id) | Status changed to CANCELLED | PLANNED |
| FR-3.5.2 | Calculate refund | BillingService | calculateRefund(reservation) | Per policy amounts | PLANNED |

### FR-4: Billing & Payments

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-4.1.1 | Calculate room charges | BillingService | calculateRoomCharges() | nightly_rate × nights | PLANNED |
| FR-4.1.2 | Add taxes | BillingService | calculateTax(subtotal) | Tax = subtotal × 0.10 | PLANNED |
| FR-4.1.3 | Display bill breakdown | BillingController | /api/billing/{reservationId} | All line items shown | PLANNED |
| FR-4.2.1 | Process payment | PaymentService | processPayment(payment) | Status updated to PAID | PLANNED |
| FR-4.2.2 | Log payment transaction | PaymentService | Log transaction | Payment logged with details | PLANNED |

### FR-5: Rating & Feedback

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-5.1.1 | Rate room (1-5 stars) | RatingService | addRating(rating) | Rating 1-5 stored | PLANNED |
| FR-5.1.2 | Prevent duplicate ratings | RatingService | Check prior rating | Cannot rate same reservation twice | PLANNED |
| FR-5.2.1 | Calculate average rating | RatingService | calculateAverageRating(roomId) | Avg = sum/count | PLANNED |
| FR-5.2.2 | Display rating distribution | RatingController | /api/ratings/rooms/{roomId} | 1-5 star counts shown | PLANNED |

### FR-6: Help & Support

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-6.1.1 | Help section accessible | HelpController | /help | Content loads | PLANNED |
| FR-6.2.1 | Send notifications | NotificationService | sendNotification(event) | Email sent within 5s | PLANNED |

### FR-7: Session Management

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-7.1.1 | Inactivity timeout | SessionManagementFilter | Timeout after 30 min | Session invalidated | PLANNED |
| FR-7.2.1 | Multiple concurrent sessions | SessionManagementService | Multiple sessions per user | Sessions independent | PLANNED |

### FR-8: Data Validation

| Requirement ID | Requirement | Component | Method | Validation | Status |
|---|---|---|---|---|---|
| FR-8.1.1 | Email validation | EmailValidator | @Email annotation | RFC 5322 format | PLANNED |
| FR-8.1.2 | Date validation | DateValidator | Custom validator | ISO 8601 format, valid range | PLANNED |
| FR-8.2.1 | Checkout > Checkin | ReservationValidator | CHECK constraint | Database enforces | PLANNED |
| FR-8.2.2 | No double-booking | ReservationValidator | Query overlap check | Database enforces | PLANNED |

---

## Component-to-Requirement Mapping

### Frontend Components

| Component | Requirements | Purpose | Modules |
|-----------|--------------|---------|---------|
| Login Form | FR-1.1, FR-8.1 | User authentication | index.html, app.js |
| Room Search | FR-2.1, FR-8.1 | Search available rooms | search.html, search.js |
| Reservation Form | FR-3.1, FR-8.1, FR-8.2 | Create reservations | reservation.html, reservation.js |
| Bill Display | FR-4.1 | Show billing breakdown | billing.html, billing.js |
| Rating Form | FR-5.1, FR-8.1 | Submit ratings | rating.html, rating.js |

### Backend Components (Services)

| Service | Requirements | Methods | Status |
|---------|--------------|---------|--------|
| AuthenticationService | FR-1.1, FR-1.2 | login(), logout(), changePassword() | PLANNED |
| AuthorizationService | FR-1.3 | hasRole(), hasPermission() | PLANNED |
| RoomService | FR-2.1, FR-2.2, FR-2.3 | findAvailableRooms(), getRoomById(), updateRoom() | PLANNED |
| ReservationService | FR-3.1-3.5 | createReservation(), modifyReservation(), cancelReservation() | PLANNED |
| BillingService | FR-4.1, FR-3.5.2 | calculateBill(), calculateRefund() | PLANNED |
| PaymentService | FR-4.2 | processPayment(), refund() | PLANNED |
| RatingService | FR-5.1, FR-5.2 | addRating(), getRoomRatings() | PLANNED |
| NotificationService | FR-6.2 | sendEmailNotification() | PLANNED |

### Backend Components (Repositories)

| Repository | Requirements | Key Methods | Status |
|------------|--------------|-------------|--------|
| UserRepository | FR-1.1, FR-1.3 | findByEmail(), findByRole() | PLANNED |
| RoomRepository | FR-2.1, FR-2.2 | findAvailable(), findByType() | PLANNED |
| ReservationRepository | FR-3.1-3.5 | findByUserId(), findConflicting() | PLANNED |
| RatingRepository | FR-5.1, FR-5.2 | findByReservationId(), findByRoomId() | PLANNED |

### Database Components

| Table | Requirements | Key Constraints | Status |
|-------|--------------|-----------------|--------|
| roles | FR-1.3 | role_name UNIQUE | READY |
| users | FR-1.1, FR-1.3, FR-8.1 | email UNIQUE, role_id FK | READY |
| rooms | FR-2.1, FR-2.2, FR-2.3 | room_number UNIQUE, check is_available | READY |
| reservations | FR-3.1-3.5, FR-8.2 | reservation_number UNIQUE, date validation | READY |
| room_ratings | FR-5.1, FR-5.2, FR-8.1 | rating CHECK 1-5 | READY |

---

## Test-to-Requirement Mapping

### Unit Tests (Service Layer)

| Test Class | Tests | Requirement | Expected Result |
|------------|-------|-------------|-----------------|
| AuthenticationServiceTest | testLogin_Success | FR-1.1.1 | Returns session token |
| AuthenticationServiceTest | testLogin_InvalidCredentials | FR-1.1.1 | Returns 401 |
| AuthenticationServiceTest | testLogin_Lockout | FR-1.1.3 | Lockout after 3 attempts |
| RoomServiceTest | testFindAvailableRooms | FR-2.1.1 | Returns non-overlapping rooms |
| RoomServiceTest | testCalculateCost | FR-2.1.3 | Cost = nightly × nights |
| ReservationServiceTest | testCreateReservation | FR-3.1.1 | Reservation created |
| ReservationServiceTest | testPreventDoubleBooking | FR-3.1.3 | Conflict detected |
| BillingServiceTest | testCalculateBill | FR-4.1 | Correct total calculated |
| RatingServiceTest | testPreventDuplicateRating | FR-5.1.2 | Cannot rate twice |

### Integration Tests

| Test Class | Tests | Requirement | Expected Result |
|------------|-------|-------------|-----------------|
| ReservationFlowTest | testCreateAndViewReservation | FR-3.1, FR-3.2 | Full workflow succeeds |
| BillingFlowTest | testCreateReservationAndGenerateBill | FR-3.1, FR-4.1 | Reservation and bill consistent |
| RatingFlowTest | testRateAfterCheckout | FR-5.1, FR-3.1 | Rating saves and displays |

### End-to-End Tests (API)

| Test Scenario | Steps | Requirements | Success Criteria |
|---------------|-------|--------------|------------------|
| Guest books room | 1. Login 2. Search 3. Book 4. View reservation | FR-1.1, FR-2.1, FR-3.1, FR-3.2 | Reservation created and visible |
| Guest cancels reservation | 1. Login 2. View reservations 3. Cancel | FR-1.1, FR-3.2, FR-3.5 | Status changed to CANCELLED |
| Guest rates room | 1. Login 2. View past reservations 3. Rate | FR-1.1, FR-5.1 | Rating saved and visible |

### Performance Tests

| Test | Requirement | Target | Acceptance Criteria |
|------|-------------|--------|-------------------|
| Search 1000 rooms | FR-2.1 | < 500ms | 95% under target |
| Create reservation | FR-3.1 | < 1000ms | 95% under target |
| Generate bill | FR-4.1 | < 200ms | 95% under target |

### Security Tests

| Test | Requirement | Scenario | Expected |
|------|-------------|----------|----------|
| XSS Prevention | FR-8.1 | Submit `<script>alert('XSS')</script>` | Script not executed |
| SQL Injection | FR-8.1 | Submit `'; DROP TABLE users; --` | Query fails safely |
| Authorization | FR-1.3 | Guest accesses admin endpoint | 403 Forbidden |
| Authentication | FR-1.1 | Access without login | 401 Unauthorized |

---

## Implementation Roadmap

### Phase 1: Core Features (Week 1-2)

| Requirement | Component | Estimated Effort | Dependencies |
|-------------|-----------|------------------|--------------|
| FR-1.1, FR-1.2 | AuthenticationService | 2 days | — |
| FR-1.3 | AuthorizationService | 1 day | FR-1.1 |
| FR-2.1, FR-2.2 | RoomService | 2 days | Database schema |
| FR-3.1, FR-3.2 | ReservationService (basic) | 2 days | FR-2.1, FR-1.1 |
| FR-4.1 | BillingService | 1 day | FR-3.1 |

**Phase 1 Goal**: Core CRUD operations for rooms, reservations, and billing

### Phase 2: Advanced Features (Week 3-4)

| Requirement | Component | Estimated Effort | Dependencies |
|-------------|-----------|------------------|--------------|
| FR-3.3, FR-3.4, FR-3.5 | ReservationService (advanced) | 2 days | FR-3.1 |
| FR-4.2 | PaymentService | 1 day | FR-4.1 |
| FR-5.1, FR-5.2 | RatingService | 1 day | FR-3.1 |
| FR-6.1, FR-6.2 | NotificationService | 1 day | FR-3.1 |

**Phase 2 Goal**: Full reservation lifecycle, payments, ratings

### Phase 3: Polish (Week 5)

| Requirement | Component | Estimated Effort | Dependencies |
|-------------|-----------|------------------|--------------|
| FR-7.1, FR-7.2 | Session Management | 1 day | FR-1.1 |
| FR-8.1, FR-8.2 | Validation | 1 day | All services |
| Testing & QA | Test suites | 2 days | Phases 1-2 |

**Phase 3 Goal**: Complete system ready for UAT

---

## Acceptance Criteria Checklist

### FR-1: Authentication & Authorization

- [ ] User can login with correct email/password
- [ ] User cannot login with incorrect password
- [ ] Account locks after 3 failed login attempts
- [ ] Lockout lasts 30 minutes
- [ ] User can logout
- [ ] Guest users can only see own reservations
- [ ] Staff users can see all reservations
- [ ] Admin users can access admin functions
- [ ] Session invalidated after 30 minutes inactivity
- [ ] Password hashed with BCrypt (not plaintext)

### FR-2: Room Management

- [ ] Search returns only available rooms
- [ ] Search filters by date range correctly
- [ ] Search filters by guest count (capacity >= requested)
- [ ] Room details page shows all information
- [ ] Average rating displayed on room details
- [ ] Recent ratings shown with comments
- [ ] Only staff/admin can modify room status
- [ ] Changes to rooms logged with staff ID

### FR-3: Reservation Management

- [ ] User can create reservation for available room
- [ ] Reservation number generated (format: RES-YYYY-XXXX)
- [ ] Double-booking prevented
- [ ] Confirmation email sent within 5 seconds
- [ ] User can view own reservations
- [ ] User can view reservation details
- [ ] User can modify PENDING reservation
- [ ] User can modify CONFIRMED reservation (dates only)
- [ ] User can cancel PENDING or CONFIRMED reservation
- [ ] Refund calculated per cancellation policy
- [ ] Modification email sent

### FR-4: Billing

- [ ] Bill calculated correctly (nightly × nights + tax)
- [ ] Tax calculated correctly (10%)
- [ ] Bill shows line items (room charges, tax, total)
- [ ] Bill only viewable by authorized users
- [ ] Payment processed successfully
- [ ] Payment status updated

### FR-5: Ratings

- [ ] User can rate room after checkout
- [ ] Rating stored in database
- [ ] Cannot rate same reservation twice
- [ ] Average rating calculated correctly
- [ ] Rating visible on room details page

### FR-6 & FR-7: Support & Sessions

- [ ] Help section accessible without login
- [ ] Session timeout works after 30 minutes
- [ ] Warning shown before timeout
- [ ] Session extensible via warning button
- [ ] Multiple concurrent sessions allowed

### FR-8: Validation

- [ ] Email validation works (rejects invalid format)
- [ ] Date validation works (rejects past/invalid dates)
- [ ] Checkout date > check-in date enforced
- [ ] Guest count > 0 enforced
- [ ] Rating 1-5 enforced
- [ ] XSS attacks prevented
- [ ] SQL injection prevented

---

## Traceability Links

### Requirement to Code

| Requirement | Java Class | Method | Line Range |
|-------------|-----------|--------|-----------|
| FR-1.1.1 | AuthenticationService | login() | — (PLANNED) |
| FR-2.1.1 | RoomService | findAvailableRooms() | — (PLANNED) |
| FR-3.1.1 | ReservationService | createReservation() | — (PLANNED) |
| FR-4.1.1 | BillingService | calculateBill() | — (PLANNED) |

### Requirement to Database

| Requirement | Table | Column | Constraint |
|-------------|-------|--------|-----------|
| FR-1.1.1 | users | email, password_hash | NOT NULL |
| FR-2.1.1 | rooms, reservations | — | Queries with joins |
| FR-3.1.3 | reservations | room_id, check_in, check_out | Unique constraint per room/dates |
| FR-4.1.1 | reservations | total_price | Calculated field |

---

## Change Control

### Change Request Template

| Field | Value |
|-------|-------|
| Change ID | CR-001 |
| Date | YYYY-MM-DD |
| Requested By | Name |
| Requirement Affected | FR-X.X.X |
| Type | Enhancement / Bug / Clarification |
| Description | Detailed description |
| Impact | Components affected, effort estimate |
| Approval | TBD |

---

## Sign-Off

**Document Status**: DRAFT  
**Review Status**: Pending  
**Approved By**: — (TBD)  
**Date**: — (TBD)  

**Prepared By**: Development Team  
**For**: Ocean View Reservation System  
**Phase**: STEP 5 - Functional Requirements Definition

---

*This matrix will be updated as implementation progresses and requirements are clarified.*
