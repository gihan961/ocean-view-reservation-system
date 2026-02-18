# 🏗️ ARCHITECTURE DOCUMENTATION — Ocean View Reservation System

## System Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER (Browser)                             │
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │  HTML5 | CSS3 | Vanilla JavaScript (No Framework)                    │  │
│  │  ├─ Login Page (index.html)                                          │  │
│  │  ├─ Dashboard (dashboard.html)                                       │  │
│  │  ├─ Room Management (rooms.html)                                     │  │
│  │  ├─ Reservations (reservations.html)                                │  │
│  │  ├─ Billing (billing.html)                                          │  │
│  │  ├─ Reports (reports.html)                                          │  │
│  │  └─ Profile (profile.html)                                          │  │
│  │                                                                       │  │
│  │  ApiClient (app.js)                                                 │  │
│  │  ├─ HTTP Request Handler                                            │  │
│  │  ├─ JWT Token Management                                            │  │
│  │  └─ Response Processing                                             │  │
│  └───────────────────────────────────────────────────────────────────────┘  │
│                                 ▼                                            │
│                         HTTP/REST API Calls                                 │
│                        JWT Authorization Header                             │
└─────────────────────────────────────────────────────────────────────────────┘
                              ▼ ▼ ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                    PRESENTATION/REST LAYER (Spring Boot)                    │
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │  Controllers (REST Endpoints)                                        │  │
│  │  ├─ AuthController (/api/auth)                                      │  │
│  │  │  ├─ POST /api/auth/register                                      │  │
│  │  │  ├─ POST /api/auth/login                                         │  │
│  │  │  ├─ POST /api/auth/refresh                                       │  │
│  │  │  └─ POST /api/auth/logout                                        │  │
│  │  ├─ UserController (/api/users)                                     │  │
│  │  │  ├─ GET /api/users/{id}                                          │  │
│  │  │  ├─ PUT /api/users/{id}                                          │  │
│  │  │  └─ DELETE /api/users/{id}                                       │  │
│  │  ├─ RoomController (/api/rooms)                                     │  │
│  │  │  ├─ GET /api/rooms                                               │  │
│  │  │  ├─ POST /api/rooms                                              │  │
│  │  │  ├─ PUT /api/rooms/{id}                                          │  │
│  │  │  └─ DELETE /api/rooms/{id}                                       │  │
│  │  ├─ ReservationController (/api/reservations)                       │  │
│  │  │  ├─ GET /api/reservations                                        │  │
│  │  │  ├─ POST /api/reservations                                       │  │
│  │  │  ├─ PUT /api/reservations/{id}                                   │  │
│  │  │  ├─ DELETE /api/reservations/{id}                                │  │
│  │  │  └─ GET /api/reservations/available                              │  │
│  │  └─ ReportController (/api/reports)                                 │  │
│  │     ├─ GET /api/reports/monthly-reservations                        │  │
│  │     ├─ GET /api/reports/revenue-analysis                            │  │
│  │     ├─ GET /api/reports/occupancy-rates                             │  │
│  │     ├─ GET /api/reports/customer-statistics                         │  │
│  │     └─ GET /api/reports/income-forecast                             │  │
│  │                                                                       │  │
│  │  Global Exception Handler (GlobalExceptionHandler.java)             │  │
│  │  ├─ ValidationException → 400 Bad Request                           │  │
│  │  ├─ ResourceNotFoundException → 404 Not Found                        │  │
│  │  ├─ InvalidReservationException → 409 Conflict                      │  │
│  │  └─ Exception → 500 Internal Server Error                           │  │
│  └───────────────────────────────────────────────────────────────────────┘  │
│                                 ▼                                            │
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │  Security Layer (Spring Security)                                    │  │
│  │  ├─ JWT Filter (@Component JwtTokenProvider)                         │  │
│  │  │  ├─ Token Validation                                              │  │
│  │  │  ├─ Claims Extraction                                             │  │
│  │  │  └─ User Authentication                                           │  │
│  │  ├─ Role-Based Authorization                                        │  │
│  │  │  ├─ ADMIN - Full access                                           │  │
│  │  │  ├─ USER - Limited access                                         │  │
│  │  │  └─ GUEST - Read-only access                                      │  │
│  │  └─ SecurityConfiguration (@Configuration)                           │  │
│  │     ├─ Password Encoder (BCrypt)                                     │  │
│  │     ├─ HTTP Security Rules                                           │  │
│  │     ├─ CORS Configuration                                            │  │
│  │     └─ JWT Authentication Manager                                    │  │
│  └───────────────────────────────────────────────────────────────────────┘  │
│                                 ▼                                            │
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │  Service Layer (Business Logic)                                      │  │
│  │  ├─ AuthService                                                      │  │
│  │  │  ├─ User Registration                                             │  │
│  │  │  ├─ User Authentication                                           │  │
│  │  │  └─ Token Management                                              │  │
│  │  ├─ UserService                                                      │  │
│  │  │  ├─ User CRUD                                                     │  │
│  │  │  ├─ Password Validation                                           │  │
│  │  │  └─ Email Validation                                              │  │
│  │  ├─ RoomService                                                      │  │
│  │  │  ├─ Room Management                                               │  │
│  │  │  ├─ Availability Checking                                         │  │
│  │  │  └─ Pricing Calculation                                           │  │
│  │  ├─ ReservationService                                               │  │
│  │  │  ├─ Reservation Creation                                          │  │
│  │  │  ├─ Conflict Detection                                            │  │
│  │  │  ├─ Cancellation Handling                                         │  │
│  │  │  └─ Status Updates                                                │  │
│  │  └─ ReportService                                                    │  │
│  │     ├─ Monthly Reservation Aggregation                               │  │
│  │     ├─ Revenue Analysis                                              │  │
│  │     ├─ Occupancy Rate Calculation                                    │  │
│  │     ├─ Customer Statistics                                           │  │
│  │     └─ Income Forecasting                                            │  │
│  │                                                                       │  │
│  │  Input Validation Layer                                              │  │
│  │  ├─ @Valid Annotations                                               │  │
│  │  ├─ Custom Validators                                                │  │
│  │  ├─ Business Rule Validation                                         │  │
│  │  └─ Conflict Detection                                               │  │
│  └───────────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────┘
                              ▼ ▼ ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│              DATA ACCESS LAYER (Spring Data JPA/Repositories)               │
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │  Repository Interfaces (Spring Data JPA)                             │  │
│  │  ├─ UserRepository                                                   │  │
│  │  │  └─ Custom Methods: findByEmail, findByUsername, etc.             │  │
│  │  ├─ RoomRepository                                                   │  │
│  │  │  └─ Custom Methods: findAvailableRooms, findByPriceRange, etc.    │  │
│  │  ├─ ReservationRepository                                            │  │
│  │  │  └─ Custom Methods: findConflicts, findByDateRange, etc.          │  │
│  │  └─ Automatic CRUD Operations (save, delete, findById, etc.)         │  │
│  │                                                                       │  │
│  │  Entity Mapping (ORM - Hibernate/JPA)                                │  │
│  │  ├─ Automatic SQL Generation                                         │  │
│  │  ├─ Relationship Management                                          │  │
│  │  ├─ Transaction Management                                           │  │
│  │  └─ Lazy/Eager Loading Configuration                                 │  │
│  └───────────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────┘
                              ▼ ▼ ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                      DATABASE LAYER (MySQL 8.2)                            │
│  ┌───────────────────────────────────────────────────────────────────────┐  │
│  │  Persistent Data Storage                                              │  │
│  │  ├─ USERS Table                                                       │  │
│  │  │  ├─ id (PK)                                                        │  │
│  │  │  ├─ email (UNIQUE)                                                 │  │
│  │  │  ├─ username (UNIQUE)                                              │  │
│  │  │  ├─ password (BCrypt hashed)                                       │  │
│  │  │  ├─ role (ADMIN, USER, GUEST)                                      │  │
│  │  │  ├─ created_at                                                     │  │
│  │  │  └─ updated_at                                                     │  │
│  │  ├─ ROOMS Table                                                       │  │
│  │  │  ├─ id (PK)                                                        │  │
│  │  │  ├─ room_number (UNIQUE)                                           │  │
│  │  │  ├─ capacity                                                       │  │
│  │  │  ├─ price_per_night                                                │  │
│  │  │  ├─ status (AVAILABLE, OCCUPIED, MAINTENANCE)                      │  │
│  │  │  ├─ amenities                                                      │  │
│  │  │  └─ floor                                                          │  │
│  │  ├─ RESERVATIONS Table                                                │  │
│  │  │  ├─ id (PK)                                                        │  │
│  │  │  ├─ user_id (FK → USERS)                                           │  │
│  │  │  ├─ room_id (FK → ROOMS)                                           │  │
│  │  │  ├─ check_in_date                                                  │  │
│  │  │  ├─ check_out_date                                                 │  │
│  │  │  ├─ total_price                                                    │  │
│  │  │  ├─ status (CONFIRMED, CANCELLED, COMPLETED)                       │  │
│  │  │  ├─ special_requests                                               │  │
│  │  │  ├─ created_at                                                     │  │
│  │  │  └─ updated_at                                                     │  │
│  │  └─ REPORTS Table (Aggregated Data)                                   │  │
│  │     ├─ id (PK)                                                        │  │
│  │     ├─ report_type                                                    │  │
│  │     ├─ report_data (JSON)                                             │  │
│  │     ├─ generated_at                                                   │  │
│  │     └─ period                                                         │  │
│  │                                                                       │  │
│  │  Connection Pool (HikariCP)                                           │  │
│  │  ├─ Min Connections: 5                                                │  │
│  │  ├─ Max Connections: 20                                               │  │
│  │  ├─ Connection Timeout: 30s                                           │  │
│  │  └─ Idle Timeout: 10 min                                              │  │
│  └───────────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Request Flow — Example: Create Reservation

```
1. CLIENT → REST API
   POST /api/reservations
   Body: { roomId, checkIn, checkOut, specialRequests }
   Header: Authorization: Bearer JWT_TOKEN

2. CONTROLLER (ReservationController)
   ├─ Receive request
   ├─ Parse ReservationDTO
   └─ Call ReservationService

3. SECURITY LAYER (JwtTokenProvider)
   ├─ Extract token from header
   ├─ Validate token signature
   ├─ Extract user ID
   └─ Set authentication context

4. SERVICE LAYER (ReservationService)
   ├─ Validate input (check dates, room exists)
   ├─ Call ReservationRepository.findConflicts()
   ├─ If conflicts exist → throw InvalidReservationException
   ├─ Calculate total price
   ├─ Create reservation object
   └─ Call repository to save

5. REPOSITORY LAYER (ReservationRepository)
   ├─ Convert object to INSERT SQL
   ├─ Execute transaction
   └─ Return saved object with ID

6. DATABASE LAYER (MySQL)
   ├─ INSERT into RESERVATIONS table
   ├─ Validate foreign keys (user_id, room_id)
   ├─ Check constraints (dates valid)
   └─ Return confirmation

7. RESPONSE BACK TO CLIENT
   ├─ HTTP 201 Created
   ├─ Body: ReservationDTO with ID
   └─ Frontend updates UI
```

---

## 🏛️ Architectural Patterns Used

### 1. **MVC (Model-View-Controller) Pattern**
- **Model**: Entity classes (User, Room, Reservation)
- **View**: HTML pages + JavaScript UI
- **Controller**: REST Controllers (@RestController)

### 2. **Repository Pattern**
- Spring Data JPA repositories provide data abstraction
- Decouples business logic from database queries
- Enables easy testing with mock repositories

### 3. **Service Layer Pattern**
- Business logic isolated from controllers
- Easier to test and maintain
- Reusable across multiple controllers

### 4. **DTO (Data Transfer Object) Pattern**
- ReservationDTO, RoomDTO, UserDTO
- Separates internal representation from API response
- Hides sensitive data from clients

### 5. **Security Pattern**
- JWT tokens for stateless authentication
- Role-based access control (RBAC)
- Filter-based authorization

### 6. **Global Exception Handler Pattern**
- Centralized error handling
- Consistent error response format
- Proper HTTP status codes

### 7. **Connection Pool Pattern**
- HikariCP manages database connections
- Reuses connections instead of creating new ones
- Improves performance and resource usage

---

## 📦 Component Interactions

### Authentication Flow
```
User → Login Form
  ↓
POST /api/auth/login
  ↓
AuthController → AuthService
  ↓
UserRepository.findByEmail()
  ↓
Password comparison (BCrypt)
  ↓
Generate JWT Token
  ↓
Return token to client
  ↓
Client stores token in localStorage
```

### Data Retrieval Flow
```
Client makes request with JWT
  ↓
JwtTokenProvider validates token
  ↓
Controller receives request
  ↓
Service applies business logic
  ↓
Repository queries database
  ↓
Database returns data
  ↓
Service transforms to DTO
  ↓
Controller returns JSON response
  ↓
Client receives and renders
```

---

## 🔐 Security Architecture

```
┌─────────────────────────────────────────┐
│   Spring Security Chain                  │
├─────────────────────────────────────────┤
│ 1. Request arrives                      │
│    ↓                                    │
│ 2. JwtTokenProvider filter              │
│    ├─ Extract token from Authorization │
│    ├─ Validate signature                │
│    ├─ Extract claims (user, roles)      │
│    └─ Create authentication object      │
│    ↓                                    │
│ 3. SecurityContext.setAuthentication()  │
│    ↓                                    │
│ 4. Authorization check                  │
│    ├─ Check if user has role            │
│    ├─ Check if user has permission      │
│    └─ Allow/deny access                 │
│    ↓                                    │
│ 5. Request proceeds to controller       │
│    ↓                                    │
│ 6. Response sent to client               │
└─────────────────────────────────────────┘
```

---

## 🎯 Key Design Decisions

1. **No Frameworks for Frontend**: Used vanilla JavaScript to keep dependencies minimal
2. **JWT over Sessions**: Stateless authentication for scalability
3. **Role-Based Access**: Simple but effective authorization model
4. **DTOs**: Separate API contracts from internal models
5. **Connection Pooling**: Improved database performance
6. **Global Exception Handler**: Consistent error responses
7. **Multi-Environment Config**: Easy deployment to different environments

---

## 📊 Scalability Considerations

### Current Architecture Supports:
- ✅ Horizontal scaling (stateless JWT)
- ✅ Database optimization (connection pooling)
- ✅ API rate limiting (can be added)
- ✅ Caching layer (can be added)
- ✅ Load balancing (stateless design)

### Future Improvements:
- Add Redis cache for frequently accessed data
- Implement API rate limiting
- Add message queue for async operations
- Implement database read replicas
- Add CDN for static assets

---

**Architecture Type**: 3-Tier (Presentation, Business Logic, Data)
**Communication**: REST/HTTP
**Authentication**: JWT Token-based
**Authorization**: Role-Based Access Control (RBAC)
**Database**: MySQL 8.2 with HikariCP pooling
**Status**: Production-Ready ✅
