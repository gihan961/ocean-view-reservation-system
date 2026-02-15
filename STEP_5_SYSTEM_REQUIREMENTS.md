# STEP 5 - System Requirements Specification

**Date**: February 15, 2026  
**Version**: 1.0.0  
**Status**: In Definition  
**Project**: Ocean View Reservation System  
**Audience**: Developers, Architects, QA Engineers, Product Managers

---

## 📋 Table of Contents

1. [Executive Summary](#executive-summary)
2. [System Overview](#system-overview)
3. [Functional Requirements](#functional-requirements)
4. [Non-Functional Requirements](#non-functional-requirements)
5. [Use Cases](#use-cases)
6. [Data Requirements](#data-requirements)
7. [API Specifications](#api-specifications)
8. [Error Handling & Recovery](#error-handling--recovery)
9. [Security Requirements](#security-requirements)
10. [Performance Requirements](#performance-requirements)
11. [Compliance & Standards](#compliance--standards)
12. [Constraints & Assumptions](#constraints--assumptions)

---

## Executive Summary

The **Ocean View Reservation System** is a web-based hotel reservation management platform designed to streamline room booking, reservation management, and guest services. The system enables guests to search for available rooms, make reservations, manage bookings, and provide feedback, while allowing hotel staff to manage inventory and process reservations.

### Key Objectives
- ✅ Enable secure user authentication and role-based access
- ✅ Provide comprehensive reservation management
- ✅ Support real-time room availability checking
- ✅ Generate accurate billing information
- ✅ Maintain data integrity and security
- ✅ Deliver responsive user experience

### Target Users
- **Guests**: Book rooms, manage reservations, view billing
- **Staff**: Process reservations, manage room inventory
- **Administrators**: System management, user management, reporting

---

## System Overview

### Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Frontend Layer                       │
│         HTML5 / CSS3 / Vanilla JavaScript              │
│              (Responsive Web Interface)                │
└────────────────────┬────────────────────────────────────┘
                     │ HTTP/REST
                     │
┌────────────────────▼────────────────────────────────────┐
│                    API Layer (REST)                     │
│              Spring Boot 3.2.0 Endpoints               │
│         (Authentication, Validation, Error Handling)   │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│                Service Layer (Business Logic)          │
│    - User Management  - Reservation Management         │
│    - Room Management  - Billing Engine                │
│    - Authentication   - Authorization                 │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│              Repository Layer (Data Access)            │
│           Spring Data JPA / Hibernate ORM             │
│        (CRUD Operations, Custom Queries)              │
└────────────────────┬────────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────────┐
│            Database Layer (Persistence)                │
│           MySQL 8.0+ / InnoDB Storage                 │
│    (oceanview_db with 5 normalized tables)            │
└─────────────────────────────────────────────────────────┘
```

### Technology Stack

| Layer | Component | Version | Purpose |
|-------|-----------|---------|---------|
| **Frontend** | HTML5, CSS3, JavaScript | ES6+ | User interface |
| **Backend** | Spring Boot | 3.2.0 | Application framework |
| **ORM** | Hibernate | 6.x (via Spring Data JPA) | Object-relational mapping |
| **Security** | Spring Security | 6.x | Authentication & Authorization |
| **Validation** | JSR-380 (Bean Validation) | Jakarta | Input validation |
| **Build** | Maven | 3.9.12 | Build automation |
| **Java** | OpenJDK | 21 LTS | Runtime environment |
| **Database** | MySQL | 8.0+ | Data persistence |
| **Testing** | JUnit 5 / Mockito | Latest | Unit & integration testing |

---

## Functional Requirements

### FR-1: User Authentication & Authorization

#### FR-1.1: User Login
**Actor**: Guest, Staff, Administrator  
**Trigger**: User opens application  
**Precondition**: User has valid account in system  

**Flow**:
1. System displays login page
2. User enters email address
3. User enters password
4. System validates credentials against user database
5. On success:
   - System generates session token
   - System loads user profile and permissions
   - System redirects to appropriate dashboard (based on role)
6. On failure:
   - System displays error message
   - System logs failed attempt
   - System allows retry (max 3 attempts)

**Postcondition**: User authenticated session active

**Acceptance Criteria**:
- ✅ Login form validates email format (RFC 5322)
- ✅ Password field masks input characters
- ✅ Login succeeds with correct credentials
- ✅ Login fails with incorrect credentials (security message: "Invalid email or password")
- ✅ Failed login attempts locked after 3 attempts (30-minute lockout)
- ✅ Session timeout after 30 minutes of inactivity
- ✅ Login attempt logged with timestamp and IP address

**Related**:
- Data: Users table (email, password_hash)
- Service: AuthenticationService.login(email, password)
- Controller: /api/auth/login (POST)

#### FR-1.2: User Logout
**Actor**: Any authenticated user  
**Trigger**: User clicks logout button  

**Flow**:
1. User clicks "Logout" button
2. System invalidates session token
3. System clears user context
4. System clears sensitive data from session
5. System redirects to login page

**Postcondition**: User unauthenticated, session terminated

**Acceptance Criteria**:
- ✅ Session token invalidated immediately
- ✅ Back button doesn't restore authenticated session
- ✅ Logout logged with timestamp
- ✅ All sensitive data cleared from memory
- ✅ Redirect to login page

**Related**:
- Service: AuthenticationService.logout()
- Controller: /api/auth/logout (POST)

#### FR-1.3: Role-Based Access Control (RBAC)
**Actor**: System  
**Trigger**: User authentication success  

**Rules**:
- **ADMIN**: Full system access, user management, reporting
- **STAFF**: Reservation management, room management, inventory
- **GUEST**: Room search, reservation creation, personal bookings

**Implementation**:
```
Guest ← Role ID 3 ← allowed endpoints: /api/rooms/available, /api/reservations/my
Staff ← Role ID 2 ← allowed endpoints: /api/reservations/*, /api/rooms/manage
Admin ← Role ID 1 ← allowed endpoints: /api/admin/*, /api/users/*
```

**Acceptance Criteria**:
- ✅ Each endpoint enforces role requirement via @PreAuthorize
- ✅ Unauthorized access returns 403 Forbidden
- ✅ Role-based data filtering (guests see only own reservations)
- ✅ Permission denied errors logged
- ✅ All endpoints protected except /auth/login

**Related**:
- Data: roles table, users.role_id
- Service: AuthorizationService.hasPermission(user, action)
- Controller: @PreAuthorize("hasRole('GUEST')")

---

### FR-2: Room Management

#### FR-2.1: View Available Rooms
**Actor**: Guest, Staff  
**Trigger**: User navigates to "Search Rooms" page  

**Flow**:
1. User enters search criteria:
   - Check-in date
   - Check-out date
   - Number of guests
   - Optional: Room type filter
2. System validates dates:
   - Check-out date > check-in date
   - Check-in date >= today
   - Check-out date <= 365 days from today
3. System queries available rooms using stored procedure/view
4. System calculates nightly rate × number of nights
5. System returns list of available rooms with:
   - Room number, type, capacity
   - Price per night, total cost
   - Amenities, description
   - Available quantity

**Postcondition**: Filtered room list displayed

**Acceptance Criteria**:
- ✅ Only shows rooms with capacity >= guests requested
- ✅ Only shows rooms without overlapping reservations
- ✅ Shows accurate pricing calculation
- ✅ Rooms sorted by price (ascending)
- ✅ Filters work correctly (room type, capacity)
- ✅ Query returns results in < 500ms

**Related**:
- Data: rooms table, reservations table
- View: available_rooms (or custom query)
- Procedure: check_room_availability()
- Service: RoomService.findAvailableRooms(checkIn, checkOut, guests)
- Controller: /api/rooms/available (GET)

#### FR-2.2: View Room Details
**Actor**: Guest, Staff  
**Trigger**: User clicks on room listing  

**Flow**:
1. System retrieves room details including:
   - Room number, type, capacity, floor
   - Price per night, amenities
   - Photo/description
   - Current availability status
   - Recent ratings/reviews
2. System displays information

**Postcondition**: Room details displayed

**Acceptance Criteria**:
- ✅ All room information displayed accurately
- ✅ Recent ratings shown (average rating, count)
- ✅ Amenities listed clearly
- ✅ Price displayed clearly
- ✅ Availability indicator updated

**Related**:
- Data: rooms table, room_ratings table
- Service: RoomService.getRoomById(roomId)
- Controller: /api/rooms/{roomId} (GET)

#### FR-2.3: Manage Room Inventory (Staff/Admin)
**Actor**: Staff, Administrator  
**Trigger**: Staff navigates to room management section  

**Features**:
- View all rooms with status
- Mark room as unavailable (maintenance)
- Update room details (price, amenities)
- View room occupancy rates
- Generate occupancy reports

**Acceptance Criteria**:
- ✅ Only Staff/Admin can access
- ✅ Changes logged with staff ID and timestamp
- ✅ Cannot double-book rooms
- ✅ Availability updates reflected in real-time

**Related**:
- Service: RoomService.updateRoomStatus()
- Controller: /api/admin/rooms/* (PUT, PATCH)

---

### FR-3: Reservation Management

#### FR-3.1: Create Reservation
**Actor**: Guest  
**Trigger**: User clicks "Book Now" button  

**Flow**:
1. System displays booking form with:
   - Selected room and dates (pre-populated)
   - Number of guests
   - Special requests (optional)
2. User enters required information
3. System validates:
   - Room still available for dates
   - Guest count <= room capacity
   - User logged in
   - Special requests length <= 500 chars
4. System calculates total price:
   - nights = checkout_date - checkin_date
   - total = price_per_night × nights
5. System creates reservation record:
   - Generates unique reservation number (RES-YYYY-XXXX)
   - Sets status to PENDING
   - Sets payment_status to UNPAID
6. System sends confirmation email
7. System redirects to reservation details page

**Postcondition**: Reservation created with PENDING status

**Acceptance Criteria**:
- ✅ Reservation number unique and formatted correctly
- ✅ Dates validated (checkout > checkin, valid range)
- ✅ Total cost calculated correctly
- ✅ Confirmation email sent within 5 seconds
- ✅ Reservation appears in user's bookings
- ✅ Payment status set to UNPAID
- ✅ Double-booking prevented

**Related**:
- Data: reservations table, rooms table
- Service: ReservationService.createReservation()
- Controller: /api/reservations (POST)
- Events: ReservationCreatedEvent → send email

#### FR-3.2: View My Reservations
**Actor**: Guest  
**Trigger**: User clicks "My Reservations" menu  

**Flow**:
1. System retrieves all reservations for logged-in user
2. System displays reservations in list with:
   - Reservation number
   - Room number & type
   - Check-in / Check-out dates
   - Reservation status
   - Total cost
   - Action buttons (View, Modify, Cancel)
3. User can filter/sort by:
   - Status (upcoming, past)
   - Date range
   - Sort by date

**Postcondition**: Filtered reservation list displayed

**Acceptance Criteria**:
- ✅ Only user's own reservations shown
- ✅ Shows past and upcoming reservations
- ✅ Filters work correctly
- ✅ List updated in real-time
- ✅ Query returns results in < 500ms

**Related**:
- Data: reservations table with user_id filter
- View: guest_reservations (or custom query)
- Service: ReservationService.getUserReservations(userId)
- Controller: /api/reservations/my (GET)

#### FR-3.3: View Reservation Details
**Actor**: Guest, Staff  
**Trigger**: User clicks on reservation  

**Flow**:
1. System retrieves reservation details:
   - Reservation number, guest info
   - Room details (number, type, amenities)
   - Check-in/check-out dates
   - Number of guests, special requests
   - Reservation status
   - Payment status
   - Total cost
2. System displays all information
3. System shows available actions based on status:
   - If PENDING: Modify, Cancel, Proceed to Payment
   - If CONFIRMED: Modify, Cancel, View Bill
   - If CHECKED_IN: View Bill
   - If CHECKED_OUT: Rate Room, Rebook

**Postcondition**: Detailed reservation view displayed

**Acceptance Criteria**:
- ✅ All reservation details displayed
- ✅ Guest can only see own reservations
- ✅ Staff can see all reservations
- ✅ Action buttons based on reservation status
- ✅ Cannot modify checked-out reservations

**Related**:
- Data: reservations table with full joins
- Service: ReservationService.getReservationDetails(reservationId)
- Controller: /api/reservations/{reservationId} (GET)

#### FR-3.4: Modify Reservation
**Actor**: Guest, Staff  
**Trigger**: User clicks "Modify" on PENDING or CONFIRMED reservation  

**Allowed Changes** (based on status):
- PENDING: All fields (dates, room, guests, requests)
- CONFIRMED: Dates, special requests only
- CHECKED_IN: Special requests only

**Flow**:
1. System loads modification form with current values
2. User updates allowed fields
3. System validates changes:
   - New dates valid and available
   - Room capacity still sufficient
   - Not modifying locked fields
4. System checks for conflicts (date overlap with other reservations)
5. If conflict exists:
   - Alert user
   - Suggest alternative dates/rooms
   - Allow retry
6. On success:
   - System updates reservation
   - Recalculates total cost if needed
   - Logs modification (who, what, when)
   - Sends update confirmation email

**Postcondition**: Reservation updated with new details

**Acceptance Criteria**:
- ✅ Cannot modify CHECKED_OUT or CANCELLED reservations
- ✅ Field modifications validated based on status
- ✅ Date conflicts detected and prevented
- ✅ Cost recalculated if dates changed
- ✅ Modification logged with user and timestamp
- ✅ Confirmation email sent
- ✅ Changes appear immediately in UI

**Related**:
- Service: ReservationService.modifyReservation()
- Controller: /api/reservations/{reservationId} (PUT)

#### FR-3.5: Cancel Reservation
**Actor**: Guest, Staff  
**Trigger**: User clicks "Cancel" on reservation  

**Cancellation Policy**:
- PENDING: Full refund (100%)
- CONFIRMED (>7 days before check-in): 90% refund
- CONFIRMED (3-7 days before check-in): 50% refund
- CONFIRMED (<3 days before check-in): 0% refund
- CHECKED_IN: Cannot cancel
- CHECKED_OUT: Cannot cancel

**Flow**:
1. System displays cancellation dialog with policy
2. System calculates refund amount
3. User confirms cancellation
4. System updates reservation status to CANCELLED
5. System updates payment_status based on refund
6. System processes refund (if applicable)
7. System sends cancellation confirmation email
8. System makes room available again

**Postcondition**: Reservation cancelled, refund processed

**Acceptance Criteria**:
- ✅ Refund calculated correctly per policy
- ✅ Cannot cancel CHECKED_IN/CHECKED_OUT
- ✅ Cancellation logged
- ✅ Confirmation email sent
- ✅ Room availability updated immediately
- ✅ Refund processed within 3 business days

**Related**:
- Service: ReservationService.cancelReservation()
- Controller: /api/reservations/{reservationId} (DELETE)
- Events: ReservationCancelledEvent → process refund

---

### FR-4: Billing & Payments

#### FR-4.1: View Billing Information
**Actor**: Guest, Staff  
**Trigger**: User clicks "View Bill" or billing section  

**Information Displayed**:
- Reservation number and dates
- Room details (number, type, nightly rate)
- Number of nights
- Room charges (nightly rate × nights)
- Additional charges (if any)
- Discounts applied (if any)
- Tax calculation (10% of subtotal)
- **Total amount due**
- Payment status (UNPAID, PARTIAL, PAID, REFUNDED)
- Due date

**Formula**:
```
Subtotal = (nightly_rate × number_of_nights) + additional_charges - discounts
Tax = Subtotal × 0.10
Total = Subtotal + Tax
```

**Example**:
```
Room 201 (Double): $149.99/night × 3 nights = $449.97
Additional Charges: $0.00
Discounts: $0.00
Subtotal: $449.97
Tax (10%): $45.00
TOTAL DUE: $494.97
```

**Acceptance Criteria**:
- ✅ Calculation accurate to 2 decimal places
- ✅ All charges itemized
- ✅ Tax calculated correctly
- ✅ Total amount correct
- ✅ Bill printable/downloadable as PDF
- ✅ Only authorized users can view billing

**Related**:
- Service: BillingService.calculateBill(reservationId)
- Controller: /api/billing/{reservationId} (GET)
- DTO: BillDTO with all calculated fields

#### FR-4.2: Process Payment
**Actor**: Guest  
**Trigger**: User clicks "Pay Now" button  

**Payment Methods** (Phase 1):
- Credit Card (via Stripe integration - future phase)
- Debit Card (via Stripe integration - future phase)
- Bank Transfer (manual verification - Phase 1)

**Flow** (Phase 1 - Bank Transfer):
1. System displays payment instructions
2. System shows bank account details and reference number
3. System shows amount due and due date
4. User makes payment via bank
5. User uploads proof of payment (screenshot/PDF)
6. Staff verifies payment and marks as PAID
7. System updates payment_status to PAID
8. System sends payment confirmation email

**Acceptance Criteria**:
- ✅ Payment instructions clear
- ✅ Amount and reference number correct
- ✅ Payment proof validated
- ✅ Payment status updated promptly
- ✅ Confirmation email sent within 5 seconds
- ✅ Can mark partial payments

**Related**:
- Service: PaymentService.processPayment()
- Controller: /api/payments (POST)
- Data: Payment history logged

---

### FR-5: Rating & Feedback

#### FR-5.1: Rate Room (Post-Stay)
**Actor**: Guest  
**Trigger**: User views checked-out reservation  

**Flow**:
1. System checks if reservation is CHECKED_OUT
2. System checks if guest already rated this room/reservation
3. System displays rating form:
   - Star rating (1-5, with hover preview)
   - Text comment (optional, max 500 chars)
4. User submits rating
5. System validates:
   - Rating between 1-5
   - Comment length <= 500
   - User hasn't already rated this reservation
6. System saves rating to room_ratings table
7. System updates room average rating
8. System displays confirmation message

**Postcondition**: Rating saved, visible to other guests

**Acceptance Criteria**:
- ✅ Rating saved correctly
- ✅ Cannot rate same reservation twice
- ✅ Can only rate after checkout
- ✅ Average rating recalculated
- ✅ Rating visible to other guests within 24 hours
- ✅ Inappropriate comments filtered/moderated

**Related**:
- Data: room_ratings table
- Service: RatingService.addRating()
- Controller: /api/ratings (POST)

#### FR-5.2: View Room Ratings
**Actor**: Guest, Staff  
**Trigger**: User views room details or management page  

**Information Displayed**:
- Average rating (1-5 stars, to 1 decimal place)
- Total number of ratings
- Rating distribution (1★, 2★, 3★, 4★, 5★ counts)
- Recent comments (last 5, sorted by most recent)
- Helpful/unhelpful buttons for comments

**Acceptance Criteria**:
- ✅ Average rating calculated correctly
- ✅ Rating distribution accurate
- ✅ Comments sorted newest first
- ✅ Helpful votes tracked
- ✅ Unhelpful comments flagged for moderation

**Related**:
- Data: room_ratings table
- Service: RatingService.getRoomRatings(roomId)
- Controller: /api/ratings/rooms/{roomId} (GET)

---

### FR-6: Help & Support

#### FR-6.1: Help Section
**Actor**: Any user  
**Trigger**: User clicks "Help" menu  

**Content**:
- **FAQ**: Frequently asked questions (expandable)
- **User Guide**: Step-by-step guides for common tasks
- **Contact Support**: Email/phone/chat form
- **System Status**: Current system status page
- **Documentation**: Downloadable user manual (PDF)

**Topics**:
- How to book a room
- Cancellation policy
- Payment methods
- Reservation modification
- Billing questions
- Technical support

**Acceptance Criteria**:
- ✅ Help accessible without authentication
- ✅ Searchable content
- ✅ Responsive design
- ✅ Contact form functional
- ✅ Support response within 24 hours

**Related**:
- Frontend: Static HTML pages + JavaScript search
- Service: Support ticket system (future phase)

#### FR-6.2: System Notifications
**Actor**: Any user  
**Trigger**: System events (reservation created, payment received, checkout reminder)  

**Notification Methods**:
- Email notifications
- In-app notifications (bell icon with unread count)
- SMS notifications (optional, Phase 2)

**Events Triggering Notifications**:
- Reservation created
- Reservation modified
- Reservation cancelled
- Payment received
- Check-in reminder (24 hours before)
- Checkout reminder (1 hour before)
- Room rating reply notification

**Acceptance Criteria**:
- ✅ Notifications sent within 5 seconds of event
- ✅ User can disable notifications (per type)
- ✅ Notifications include action links
- ✅ User can view notification history
- ✅ Unread count accurate

**Related**:
- Service: NotificationService
- Events: Spring Events system

---

### FR-7: Session Management

#### FR-7.1: Session Timeout
**Actor**: System  
**Trigger**: User inactive for 30 minutes  

**Flow**:
1. System tracks user activity (mouse, keyboard, page scroll)
2. After 30 minutes of inactivity:
   - System displays warning modal (5 minutes before timeout)
   - User can click "Continue" to extend session
3. After 35 minutes total inactivity:
   - System invalidates session
   - User redirected to login page
   - Message: "Your session has expired. Please login again."
4. Logout event logged

**Acceptance Criteria**:
- ✅ Inactivity timeout works correctly
- ✅ Warning shows before timeout
- ✅ Session extensible via warning
- ✅ No data loss on timeout
- ✅ Timeout event logged

**Related**:
- Frontend: Session timer JavaScript
- Service: SessionManagementService
- Configuration: spring.session.timeout=1800

#### FR-7.2: Concurrent Session Management
**Actor**: System  
**Precondition**: User logged in from multiple devices  

**Behavior**:
- Allow concurrent sessions from multiple devices (default)
- Option to "Logout from all other sessions" (security feature)
- Session ID unique per login

**Acceptance Criteria**:
- ✅ Multiple simultaneous sessions allowed
- ✅ "Logout all" option available
- ✅ Session IDs unique and secure
- ✅ One session invalidation doesn't affect others

**Related**:
- Service: SessionManagementService
- Configuration: Spring Session configuration

---

### FR-8: Data Validation

#### FR-8.1: Input Validation
**Actor**: System  
**Trigger**: Form submission  

**Validation Rules**:

| Field | Rule | Error Message |
|-------|------|---------------|
| Email | RFC 5322 format, <= 100 chars | "Invalid email format" |
| Password | >= 8 chars, 1 uppercase, 1 number | "Password must be >= 8 chars with uppercase and number" |
| Phone | E.164 format, optional | "Invalid phone format" |
| Date | ISO 8601 format, in valid range | "Invalid date" |
| Special Requests | Text, <= 500 chars | "Special requests too long" |
| Room Capacity | 1-6 guests | "Invalid guest count" |
| Rating | 1-5 integer | "Rating must be 1-5 stars" |
| Price | Decimal, >= 0, <= 999,999.99 | "Invalid price format" |

**Validation Location**:
- Client-side: JavaScript (UX feedback)
- Server-side: Spring Validation annotations (@NotNull, @Email, etc.)
- Database: Constraints (CHECK, UNIQUE, NOT NULL)

**Acceptance Criteria**:
- ✅ All inputs validated on server
- ✅ Clear error messages shown
- ✅ No invalid data persisted to database
- ✅ XSS/SQL injection prevented via parameterized queries

**Related**:
- Frontend: HTML5 validation + JavaScript
- Backend: JSR-380 annotations (@Valid, @NotNull, @Email, etc.)
- Service: Custom validators for business rules

#### FR-8.2: Data Integrity Validation
**Actor**: System  
**Trigger**: Data modification operation  

**Checks**:
- ✅ Checkout date > check-in date
- ✅ Guest count > 0
- ✅ Room capacity >= guest count
- ✅ Reservation not double-booked
- ✅ User modifying own data only (unless admin)
- ✅ Status transitions valid (PENDING → CONFIRMED, etc.)

**Acceptance Criteria**:
- ✅ All constraints enforced at application level
- ✅ Database constraints also enforce
- ✅ Clear error messages on validation failure
- ✅ Transaction rolled back on validation failure

**Related**:
- Service: Business logic validation
- Repository: Database constraints (CHECK, FK)

---

## Non-Functional Requirements

### NFR-1: Security

#### NFR-1.1: Authentication
**Requirement**: All non-public endpoints require authentication

**Implementation**:
```java
@PreAuthorize("isAuthenticated()")
@GetMapping("/api/reservations/my")
public List<ReservationDTO> getMyReservations() { ... }
```

**Mechanism**:
- Session-based authentication (HttpSession + JSESSIONID cookie)
- Optional: JWT tokens for API clients (Phase 2)
- Password hashing: BCrypt with salt rounds >= 10
- Password policy: Min 8 chars, uppercase, number

**Acceptance Criteria**:
- ✅ All endpoints protected
- ✅ Passwords hashed with BCrypt
- ✅ Session cookies secure (HttpOnly, Secure flags)
- ✅ CSRF protection enabled
- ✅ Failed login attempts throttled

#### NFR-1.2: Authorization
**Requirement**: Users can only access data they're authorized for

**Implementation**:
- Role-based access control (RBAC) via @PreAuthorize
- Data-level filtering (guests see only own reservations)
- Admin override capabilities logged

**Acceptance Criteria**:
- ✅ Unauthorized access returns 403 Forbidden
- ✅ Role-based endpoint protection working
- ✅ Data filtering per user role
- ✅ Permission denied events logged

#### NFR-1.3: Data Protection
**Requirement**: Sensitive data protected in transit and at rest

**Implementation**:
- HTTPS only (TLS 1.3+)
- Passwords hashed (BCrypt)
- PII encrypted at rest (Phase 2: application-level encryption)
- Database connection encrypted
- No sensitive data in logs

**Acceptance Criteria**:
- ✅ All endpoints use HTTPS
- ✅ Passwords never logged
- ✅ No credit card data stored (PCI DSS compliance)
- ✅ Secure headers configured (CSP, HSTS, X-Frame-Options)

#### NFR-1.4: Audit Logging
**Requirement**: All significant actions logged for compliance

**Events Logged**:
- Login/logout (timestamp, user ID, IP)
- Failed login attempts (threshold: 3 = lockout)
- Authorization failures
- Data modifications (who, what, when, old/new values)
- Admin actions
- Payment transactions
- System errors

**Storage**: Audit log table (audit_logs)  
**Retention**: Minimum 1 year

**Acceptance Criteria**:
- ✅ All required events logged
- ✅ Logs tamper-evident (append-only)
- ✅ Logs accessible to admins only
- ✅ Log queries performant

#### NFR-1.5: Input Sanitization
**Requirement**: Prevention of injection attacks (SQL injection, XSS)

**Implementation**:
- Parameterized SQL queries (JPQL, Spring Data)
- Output encoding for HTML/JavaScript
- Input validation (whitelist approach)
- No dynamic SQL construction

**Acceptance Criteria**:
- ✅ No raw SQL construction
- ✅ XSS attack vectors blocked
- ✅ SQL injection impossible
- ✅ Validation testing includes OWASP Top 10

---

### NFR-2: Scalability

#### NFR-2.1: Concurrent Users
**Requirement**: Support minimum 100 concurrent users

**Implementation**:
- Tomcat thread pool: default size
- Connection pool: 20 connections
- Database indexes on frequently queried columns
- Lazy loading of relationships

**Acceptance Criteria**:
- ✅ Supports 100 concurrent users without degradation
- ✅ Response times remain < 2 seconds at peak load
- ✅ No connection pool exhaustion
- ✅ Database connections reused properly

#### NFR-2.2: Data Volume
**Requirement**: Support 10,000+ rooms and 100,000+ reservations

**Implementation**:
- Composite indexes for complex queries
- Pagination for large result sets (max 100 per page)
- Archival strategy for old data (Phase 2)

**Acceptance Criteria**:
- ✅ Queries return results in < 500ms with large data set
- ✅ Pagination working correctly
- ✅ No memory leaks with large result sets

#### NFR-2.3: Database Scaling
**Requirement**: Database support for growth to 1M+ records

**Implementation**:
- Normalized schema (3NF) for efficient storage
- Proper indexing strategy
- Query optimization
- Read replicas for reporting (Phase 2)

**Acceptance Criteria**:
- ✅ Schema supports 1M+ records efficiently
- ✅ Indexes prevent table scans
- ✅ Queries < 500ms with large data

---

### NFR-3: Data Integrity

#### NFR-3.1: ACID Compliance
**Requirement**: All transactions follow ACID principles

**Implementation**:
- InnoDB storage engine (inherent ACID support)
- Transactional services (Spring @Transactional)
- Proper exception handling and rollback

**Example**:
```java
@Transactional
public ReservationDTO createReservation(ReservationCreateRequest req) {
    // If any step fails, entire transaction rolled back
    Reservation reservation = reservationRepository.save(...);
    emailService.sendConfirmation(...);
    notificationService.notify(...);
    return reservationMapper.toDTO(reservation);
}
```

**Acceptance Criteria**:
- ✅ Partial transactions don't commit
- ✅ Rollback works on exception
- ✅ Double-booking prevented
- ✅ Data consistency maintained

#### NFR-3.2: Referential Integrity
**Requirement**: Foreign key relationships enforced

**Implementation**:
- Foreign key constraints with CASCADE/RESTRICT
- No orphaned records
- Database enforces relationships

**Acceptance Criteria**:
- ✅ Cannot delete user with active reservations (RESTRICT)
- ✅ Ratings deleted when reservation deleted (CASCADE)
- ✅ No orphaned data in database
- ✅ Constraints enforced at DB level

#### NFR-3.3: Data Consistency
**Requirement**: No concurrent modification conflicts

**Implementation**:
- Optimistic locking (optional, Phase 2)
- Pessimistic locking for critical resources
- Reservation room allocation atomic

**Acceptance Criteria**:
- ✅ No double-booking occurs
- ✅ Concurrent modifications handled gracefully
- ✅ Last-write-wins or user notified of conflict

---

### NFR-4: Performance

#### NFR-4.1: Response Time
**Requirement**: API endpoints respond within specified times

| Endpoint | Target | Notes |
|----------|--------|-------|
| Login | < 500ms | Crypto operations |
| Search rooms | < 500ms | Complex query |
| View reservation | < 200ms | Simple lookup |
| Create reservation | < 1000ms | Email send + DB |
| View bill | < 200ms | Calculation + query |

**Measurement**:
- HTTP request to response
- Excluding network latency
- 95th percentile under target

**Acceptance Criteria**:
- ✅ 95% of requests meet target time
- ✅ p99 (99th percentile) < 2× target
- ✅ No requests timeout

#### NFR-4.2: Database Query Performance
**Requirement**: Database queries < 100ms for normal operations

**Implementation**:
- Strategic indexing (20+ indexes in schema)
- Query optimization via JPQL/native queries
- Connection pooling (20 connections)
- Lazy loading relationships when appropriate

**Queries Optimized**:
- Available rooms for date range (composite index)
- User reservation history (indexed by user_id)
- Room occupancy reports (indexed aggregation)

**Acceptance Criteria**:
- ✅ All critical queries < 100ms
- ✅ No full table scans
- ✅ Indexes utilized properly (EXPLAIN ANALYZE)

#### NFR-4.3: Memory Usage
**Requirement**: Application memory usage < 512MB under normal load

**Implementation**:
- Spring Boot default memory settings
- Garbage collection tuning (G1GC for Java 21)
- Lazy initialization of beans
- Streaming responses for large data

**Acceptance Criteria**:
- ✅ Memory < 512MB at startup
- ✅ Memory < 700MB under peak load
- ✅ No memory leaks over time
- ✅ GC pause times < 100ms

---

### NFR-5: Maintainability

#### NFR-5.1: Code Quality
**Requirement**: Clean, maintainable code following Java best practices

**Standards**:
- Google Java Style Guide
- SOLID principles
- DRY (Don't Repeat Yourself)
- Meaningful naming conventions

**Tools**:
- SonarQube for code analysis (Phase 2)
- Checkstyle for style enforcement
- Code reviews required for all PRs

**Acceptance Criteria**:
- ✅ Code passes SonarQube quality gate
- ✅ No code smells or major issues
- ✅ Test coverage >= 80%
- ✅ Documentation for complex logic

#### NFR-5.2: Testability
**Requirement**: Code designed for comprehensive testing

**Test Strategy**:
- Unit tests: >= 80% coverage
- Integration tests: Core business flows
- End-to-end tests: User workflows
- Performance tests: Load testing

**Test Framework**: JUnit 5 + Mockito + TestContainers (Phase 2)

**Acceptance Criteria**:
- ✅ >= 80% code coverage
- ✅ All services have unit tests
- ✅ Critical flows have integration tests
- ✅ Tests run in < 5 minutes

#### NFR-5.3: Documentation
**Requirement**: Comprehensive documentation for developers

**Documentation Types**:
- **Code comments**: Complex logic explained
- **API documentation**: Swagger/OpenAPI (Phase 2)
- **README**: Setup and run instructions
- **Architecture guide**: Design decisions
- **Database schema**: Entity relationships
- **Deployment guide**: Production deployment steps

**Acceptance Criteria**:
- ✅ README complete and accurate
- ✅ Complex code commented
- ✅ Architecture decisions documented
- ✅ New developer can run project in 30 minutes

---

### NFR-6: Usability

#### NFR-6.1: User Interface
**Requirement**: Intuitive, responsive user interface

**Design Principles**:
- Responsive design (mobile, tablet, desktop)
- Accessibility (WCAG 2.1 AA standard)
- Consistent styling and navigation
- Clear error messages

**Acceptance Criteria**:
- ✅ Works on devices from 320px (mobile) to 4K
- ✅ All interactive elements keyboard-accessible
- ✅ Color contrast ratios meet WCAG standards
- ✅ Page load < 3 seconds on 4G connection

#### NFR-6.2: Error Messages
**Requirement**: User-friendly error messages and recovery

**Guidelines**:
- Clear description of problem
- Actionable solution
- Example: "Check-out date must be after check-in date. Please try again."
- Not: "Invalid date range"

**Acceptance Criteria**:
- ✅ Error messages non-technical and helpful
- ✅ Suggestions provided for recovery
- ✅ Error state recoverable without page reload

#### NFR-6.3: Help & Support
**Requirement**: Accessible help resources

**Resources**:
- Help/FAQ section
- Contact support form
- Video tutorials (Phase 2)
- User manual (PDF)

**Acceptance Criteria**:
- ✅ Help accessible without authentication
- ✅ Support response within 24 hours
- ✅ Common issues documented

---

## Use Cases

### Use Case 1: Guest Books a Room

**Actor**: Guest  
**Precondition**: Guest has valid account

**Main Flow**:
1. Guest logs in
2. Guest navigates to "Search Rooms"
3. Guest enters check-in date, check-out date, number of guests
4. System displays available rooms
5. Guest selects room "201 - Double"
6. System shows room details and pricing
7. Guest clicks "Book Now"
8. System displays booking form
9. Guest optionally enters special requests
10. System displays booking summary and total price
11. Guest clicks "Confirm Booking"
12. System creates reservation with PENDING status
13. System sends confirmation email
14. Guest sees booking confirmation page with reservation number

**Alternative Flows**:
- 3a. No rooms available → Suggest alternative dates
- 11a. Payment required → Redirect to payment page

**Postcondition**: Reservation created and confirmed to guest

---

### Use Case 2: Guest Cancels Reservation

**Actor**: Guest  
**Precondition**: Guest has active CONFIRMED reservation

**Main Flow**:
1. Guest logs in
2. Guest navigates to "My Reservations"
3. Guest clicks on reservation to view details
4. System displays reservation details
5. Guest clicks "Cancel Reservation"
6. System displays cancellation policy and refund amount
7. Guest confirms cancellation
8. System updates reservation status to CANCELLED
9. System processes refund (if applicable)
10. System sends cancellation confirmation email
11. Guest sees cancellation confirmation

**Postcondition**: Reservation cancelled, refund processed

---

### Use Case 3: Staff Processes Check-In

**Actor**: Staff  
**Precondition**: Guest has CONFIRMED reservation for today

**Main Flow**:
1. Staff logs in
2. Staff navigates to "Check-In"
3. Staff enters guest name or reservation number
4. System displays reservation details
5. Staff verifies guest identity
6. Staff clicks "Check In"
7. System updates reservation status to CHECKED_IN
8. System generates room key/access code
9. System sends guest welcome email
10. System displays check-in confirmation

**Postcondition**: Reservation marked CHECKED_IN, guest can access room

---

### Use Case 4: Guest Rates Room

**Actor**: Guest  
**Precondition**: Reservation status is CHECKED_OUT

**Main Flow**:
1. Guest logs in
2. Guest navigates to "My Reservations"
3. Guest sees past reservation marked CHECKED_OUT
4. Guest clicks "Rate Room"
5. System displays rating form
6. Guest selects 5-star rating
7. Guest enters comment: "Excellent room with great ocean view!"
8. Guest clicks "Submit Rating"
9. System saves rating to database
10. System updates room average rating
11. Guest sees confirmation "Thank you for your feedback!"

**Postcondition**: Rating saved and visible to other guests

---

## Data Requirements

### Data Classification

| Data Type | Sensitivity | Encryption | Backup |
|-----------|-------------|-----------|--------|
| User credentials | High | Hashed (BCrypt) | Yes |
| Personal info (name, email, phone) | Medium | Optional | Yes |
| Payment info | Critical | Not stored | Yes |
| Reservation data | Medium | Optional | Yes |
| Audit logs | Medium | Not encrypted | Yes |
| Room inventory | Low | Not encrypted | Yes |

### Data Retention

| Data Type | Retention Period | Archive Method |
|-----------|------------------|-----------------|
| Active reservations | Keep until checkout | Active database |
| Historical reservations | 7 years | Archive database |
| Ratings | Indefinite | Active database |
| Audit logs | 1 year | Archive database |
| Payment records | 7 years | Secure archive |

### Data Backup

- **Frequency**: Daily automated backups
- **Retention**: 30-day rolling backup window
- **Recovery**: < 1 hour RTO (Recovery Time Objective)
- **RPO**: < 1 hour RPO (Recovery Point Objective)

---

## API Specifications

### Authentication Endpoints

```
POST /api/auth/login
  Request: { email, password }
  Response: { sessionId, userId, role, name }
  Status: 200 OK or 401 Unauthorized

POST /api/auth/logout
  Response: { message: "Logged out successfully" }
  Status: 200 OK
```

### Room Endpoints

```
GET /api/rooms/available
  Query: { checkInDate, checkOutDate, guests }
  Response: [ { roomId, number, type, capacity, pricePerNight, total } ]
  Status: 200 OK

GET /api/rooms/{roomId}
  Response: { roomId, number, type, floor, capacity, price, amenities, ratings }
  Status: 200 OK or 404 Not Found
```

### Reservation Endpoints

```
POST /api/reservations
  Request: { roomId, checkInDate, checkOutDate, guests, specialRequests }
  Response: { reservationId, number, status, totalCost }
  Status: 201 Created

GET /api/reservations/my
  Response: [ { reservationId, number, room, dates, status } ]
  Status: 200 OK

GET /api/reservations/{reservationId}
  Response: { full reservation details }
  Status: 200 OK

PUT /api/reservations/{reservationId}
  Request: { checkInDate, checkOutDate, specialRequests }
  Response: { updated reservation }
  Status: 200 OK

DELETE /api/reservations/{reservationId}
  Response: { reservationId, cancellationReason, refundAmount }
  Status: 200 OK
```

### Billing Endpoints

```
GET /api/billing/{reservationId}
  Response: { roomCharges, additionalCharges, discounts, subtotal, tax, total }
  Status: 200 OK

POST /api/payments
  Request: { reservationId, amount, method }
  Response: { paymentId, status, transactionReference }
  Status: 201 Created
```

### Rating Endpoints

```
POST /api/ratings
  Request: { reservationId, rating, comment }
  Response: { ratingId, created, visible }
  Status: 201 Created

GET /api/ratings/rooms/{roomId}
  Response: { averageRating, totalRatings, distribution, recentComments }
  Status: 200 OK
```

---

## Error Handling & Recovery

### Error Categories

| Category | HTTP Code | Example | Recovery |
|----------|-----------|---------|----------|
| Validation Error | 400 | Invalid date format | Show error, retry |
| Unauthorized | 401 | Not logged in | Redirect to login |
| Forbidden | 403 | Guest viewing another's reservation | Show access denied |
| Not Found | 404 | Reservation doesn't exist | Show 404 page |
| Conflict | 409 | Double-booking attempt | Suggest alternatives |
| Server Error | 500 | Database connection lost | Show error, retry |

### Error Response Format

```json
{
  "error": "VALIDATION_ERROR",
  "message": "Check-out date must be after check-in date",
  "timestamp": "2026-02-15T10:30:00Z",
  "path": "/api/reservations",
  "details": {
    "checkOutDate": "Must be greater than check-in date"
  }
}
```

### Retry Strategy

- **Network errors**: Retry up to 3 times with exponential backoff (1s, 2s, 4s)
- **Server errors (5xx)**: Retry up to 3 times
- **Validation errors (4xx)**: Don't retry, show user
- **Timeout**: Fail after 10 seconds

---

## Security Requirements

### Authentication Security

- ✅ Passwords hashed with BCrypt (salt rounds ≥ 10)
- ✅ Failed login lockout: 3 attempts → 30-minute lockout
- ✅ Session timeout: 30 minutes inactivity
- ✅ Session cookie: HttpOnly, Secure, SameSite=Strict

### Transport Security

- ✅ HTTPS only (TLS 1.3 minimum)
- ✅ HSTS header: strict-transport-security: max-age=31536000
- ✅ CSP header: Content-Security-Policy with strict whitelist

### Authorization Security

- ✅ Role-based access control (RBAC)
- ✅ Data-level filtering per user
- ✅ Admin override logged and audited

### Data Protection

- ✅ No sensitive data in logs
- ✅ Passwords never transmitted in plaintext
- ✅ Credit card data: Not stored (PCI DSS)
- ✅ PII encrypted at rest (Phase 2)

---

## Performance Requirements

### System-Wide Performance

| Metric | Target | Rationale |
|--------|--------|-----------|
| Login response | < 500ms | User experience |
| Room search | < 500ms | Complex query |
| Reservation creation | < 1000ms | Email + DB write |
| Page load time | < 3s | 4G connection |
| Database query | < 100ms | Normal operations |
| Memory usage | < 512MB | Modest server |
| Concurrent users | 100+ | Peak traffic |

### Monitoring

- Application Insights (Azure) / DataDog (Phase 2)
- New Relic APM (Phase 2)
- Prometheus metrics (Phase 2)

---

## Compliance & Standards

### Applicable Standards

- **Security**: OWASP Top 10
- **Data Protection**: GDPR (if EU users)
- **Payment**: PCI DSS (not storing card data)
- **Accessibility**: WCAG 2.1 AA
- **Code**: Google Java Style Guide
- **APIs**: REST API best practices

### Audit & Compliance

- All modifications logged (user, timestamp, change)
- Audit logs retained 1 year minimum
- Security incident response plan
- Regular security audits (Phase 2)

---

## Constraints & Assumptions

### Constraints

- **Technology Stack**: Fixed as per STEP 3 configuration
- **Database**: MySQL 8.0+ required
- **Browser Support**: Chrome, Firefox, Safari, Edge (latest 2 versions)
- **Deployment**: Single server (Phase 1), multi-region failover (Phase 2)
- **Budget**: No third-party payment processors (Phase 1)

### Assumptions

- **Users**: Single hotel chain with multiple properties (future phase)
- **Time Zone**: All times in system time zone (future: per-property)
- **Language**: English only (Phase 1)
- **Tax**: Fixed 10% (future: configurable per region)
- **Refund Policy**: As specified in FR-3.5
- **Room Capacity**: 1-6 guests maximum

---

## Glossary

| Term | Definition |
|------|-----------|
| **Reservation** | Booking of a room for specific dates |
| **Check-in** | Guest arrival and room access activation |
| **Check-out** | Guest departure and room release |
| **Status** | Reservation lifecycle state (PENDING, CONFIRMED, etc.) |
| **Role** | User permission level (ADMIN, STAFF, GUEST) |
| **Session** | Authenticated user interaction period |
| **RBAC** | Role-Based Access Control (permission model) |
| **ACID** | Atomicity, Consistency, Isolation, Durability |
| **HTTPS** | HTTP Secure (encrypted transport) |
| **API** | Application Programming Interface |
| **DTO** | Data Transfer Object (API communication) |
| **JPA** | Java Persistence API (ORM) |
| **JPQL** | Java Persistence Query Language |
| **NFR** | Non-Functional Requirement |
| **FR** | Functional Requirement |

---

## Document Control

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0.0 | 2026-02-15 | Development Team | Initial release |

---

## Approval

| Role | Name | Date | Signature |
|------|------|------|-----------|
| Product Manager | TBD | TBD | — |
| Technical Lead | TBD | TBD | — |
| QA Lead | TBD | TBD | — |

---

## Sign-Off

**Document Status**: DRAFT (Ready for Review)  
**Last Updated**: February 15, 2026  
**Next Review**: February 22, 2026  

**Prepared By**: Development Team  
**For**: Ocean View Reservation System Project  
**Phase**: STEP 5 - System Requirements Definition

---

*This document is a living document and will be updated as requirements are refined and new phases are initiated.*
