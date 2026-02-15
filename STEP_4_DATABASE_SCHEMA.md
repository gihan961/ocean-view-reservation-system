# STEP 4 - Database Schema Design and Implementation

**Status**: ✅ COMPLETE  
**Date Completed**: February 15, 2026  
**Version**: 2.0.0  
**Module**: database/schema.sql

## 📋 Table of Contents

1. [Overview](#overview)
2. [Database Architecture](#database-architecture)
3. [Schema Design](#schema-design)
4. [Table Descriptions](#table-descriptions)
5. [Relationships](#relationships)
6. [Constraints and Validation](#constraints-and-validation)
7. [Indexes and Performance](#indexes-and-performance)
8. [Database Views](#database-views)
9. [Stored Procedures](#stored-procedures)
10. [Seed Data](#seed-data)
11. [Verification Steps](#verification-steps)

---

## Overview

**Database Name**: `oceanview_db`  
**Storage Engine**: InnoDB  
**Character Set**: UTF-8 (utf8mb4_unicode_ci)  
**Tables**: 5 normalized tables  
**Relationships**: 4 foreign key relationships  
**Constraints**: CHECK, UNIQUE, PRIMARY KEY, FOREIGN KEY  
**Indexes**: 20+ performance indexes  
**Views**: 3 database views  
**Procedures**: 1 stored procedure  

### Design Principles

- ✅ **Normalization**: Third Normal Form (3NF) - eliminates data redundancy
- ✅ **Relationships**: Proper foreign key relationships with cascade rules
- ✅ **Integrity**: Comprehensive constraints ensure data consistency
- ✅ **Performance**: Strategic indexing for common queries
- ✅ **Security**: Role-based user management
- ✅ **Scalability**: Structure supports future enhancements

---

## Database Architecture

### High-Level Design

```
┌─────────────┐
│   roles     │ (Reference Data)
└──────┬──────┘
       │ 1:N
       │
┌──────▼──────┐     ┌───────────────┐
│   users     │ ────│ (1:N)         │
└─────────────┘     │ reservations  │ (1:N) ────┐
                    │               │           │
                    └───────────────┘           │
                            │                  │
                            │ N:1              │
                            │                  │
                    ┌───────▼─────────┐  ┌─────▼──────┐
                    │   rooms         │  │room_ratings│
                    └─────────────────┘  └────────────┘
```

### Design Decisions

| Decision | Rationale |
|----------|-----------|
| INT AUTO_INCREMENT for IDs | Fast, simple, widely supported |
| ENUM for status fields | Type-safe, limited values |
| DECIMAL for pricing | Accurate financial calculations |
| TIMESTAMP for auditing | Automatic tracking of changes |
| Soft cascading | Preserve historical data |
| Comprehensive indexes | Optimize query performance |

---

## Schema Design

### Core Concept

The Ocean View Reservation System database follows a star/snowflake hybrid pattern:

1. **Central Fact Table**: `reservations` (core business transaction)
2. **Dimension Tables**: `users`, `rooms`, `roles`, `room_ratings`
3. **Hierarchy**: roles → users → reservations ← rooms

This design supports:
- Flexible user management with role-based access
- Comprehensive room inventory tracking
- Detailed reservation lifecycle management
- Guest feedback collection
- Performance analytics

---

## Table Descriptions

### 1. ROLES Table

**Purpose**: Manage user roles and permissions  
**Records**: ~3-5 expected  
**Usage**: Authorization and access control

```sql
CREATE TABLE roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
```

**Columns**:
- `role_id`: Unique identifier (PK)
- `role_name`: Role name (UNIQUE) - ADMIN, STAFF, GUEST
- `description`: Role description and permissions
- `created_at`: Creation timestamp (audit)
- `updated_at`: Last modification timestamp (audit)

**Seed Data**:
- ADMIN: Administrator - Full system access
- STAFF: Hotel staff - Reservation and room management
- GUEST: Regular guest - Booking access

### 2. USERS Table

**Purpose**: Store user account information  
**Records**: ~1000s expected  
**Usage**: Authentication, profile, contact information

```sql
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    address VARCHAR(255),
    city VARCHAR(100),
    state_province VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    role_id INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(role_id) ON DELETE RESTRICT
)
```

**Columns**:
- `user_id`: Unique identifier (PK)
- `email`: Email address (UNIQUE) - Login credential
- `password_hash`: BCrypt hashed password
- `first_name`, `last_name`: User name components
- `phone_number`: Contact phone number
- `address`, `city`, `state_province`, `postal_code`, `country`: Full address
- `role_id`: Foreign key to roles (FK) - On Delete RESTRICT (preserve roles)
- `is_active`: Account status (soft delete alternative)
- `created_at`, `updated_at`: Audit timestamps

**Key Features**:
- Email-based login (unique)
- Complete address information for billing/shipping
- Role-based authorization
- Active/inactive status management

### 3. ROOMS Table

**Purpose**: Manage hotel room inventory  
**Records**: ~10-1000 expected (per hotel size)  
**Usage**: Room availability, pricing, characteristics

```sql
CREATE TABLE rooms (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(10) UNIQUE NOT NULL,
    room_type ENUM('SINGLE', 'DOUBLE', 'SUITE', 'DELUXE', 'PENTHOUSE'),
    floor_number INT NOT NULL,
    capacity INT NOT NULL DEFAULT 2,
    price_per_night DECIMAL(10, 2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    description TEXT,
    amenities TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
```

**Columns**:
- `room_id`: Unique identifier (PK)
- `room_number`: Room identifier (UNIQUE) - "101", "201", etc.
- `room_type`: ENUM type (type-safe) - SINGLE, DOUBLE, SUITE, DELUXE, PENTHOUSE
- `floor_number`: Floor location
- `capacity`: Maximum guests
- `price_per_night`: Nightly rate (DECIMAL for accuracy)
- `is_available`: Current availability status
- `description`: Room description
- `amenities`: Amenities list (JSON format possible in future)
- `created_at`, `updated_at`: Audit timestamps

**Room Types**:
| Type | Capacity | Price | Use Case |
|------|----------|-------|----------|
| SINGLE | 1 | $99.99 | Solo travelers |
| DOUBLE | 2 | $149.99 | Couples |
| SUITE | 4 | $249.99 | Groups/families |
| DELUXE | 2 | $199.99 | Premium couples |
| PENTHOUSE | 6 | $499.99 | Large groups/VIP |

### 4. RESERVATIONS Table

**Purpose**: Core business logic - store all booking information  
**Records**: ~100,000s expected  
**Usage**: Main transaction data for revenue, occupancy, reporting

```sql
CREATE TABLE reservations (
    reservation_id INT AUTO_INCREMENT PRIMARY KEY,
    reservation_number VARCHAR(50) UNIQUE NOT NULL,
    user_id INT NOT NULL,
    room_id INT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    number_of_guests INT NOT NULL,
    special_requests TEXT,
    reservation_status ENUM('PENDING', 'CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED'),
    total_price DECIMAL(10, 2),
    payment_status ENUM('UNPAID', 'PARTIAL', 'PAID', 'REFUNDED'),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE RESTRICT,
    CONSTRAINT chk_dates CHECK (check_out_date > check_in_date),
    CONSTRAINT chk_guests CHECK (number_of_guests > 0)
)
```

**Columns**:
- `reservation_id`: Unique identifier (PK)
- `reservation_number`: Business identifier (UNIQUE) - "RES-2026-0001"
- `user_id`: Foreign key to users (on delete CASCADE - preserve user history)
- `room_id`: Foreign key to rooms (on delete RESTRICT - preserve room inventory)
- `check_in_date`: Arrival date
- `check_out_date`: Departure date
- `number_of_guests`: Party size
- `special_requests`: Special requirements (room type, amenities, etc.)
- `reservation_status`: ENUM - PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED
- `total_price`: Calculated total (nightly_rate * nights)
- `payment_status`: ENUM - UNPAID, PARTIAL, PAID, REFUNDED
- `created_at`, `updated_at`: Audit timestamps

**Key Constraints**:
- CHECK: `check_out_date > check_in_date` (validates stay duration)
- CHECK: `number_of_guests > 0` (ensures valid party size)
- UNIQUE: `reservation_number` (business identifier)

**Status Flows**:
```
PENDING → CONFIRMED → CHECKED_IN → CHECKED_OUT
       ↘ CANCELLED
```

### 5. ROOM_RATINGS Table

**Purpose**: Collect guest feedback and ratings  
**Records**: ~10,000s expected (post-stay feedback)  
**Usage**: Quality management, analytics, recommendations

```sql
CREATE TABLE room_ratings (
    rating_id INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL,
    user_id INT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
)
```

**Columns**:
- `rating_id`: Unique identifier (PK)
- `reservation_id`: Foreign key to reservations (cascade - remove feedback when reservation deleted)
- `user_id`: Foreign key to users (cascade - anonymize when user deleted)
- `rating`: Numeric rating (CHECK constraint: 1-5)
- `comment`: Guest feedback text
- `created_at`: Submission timestamp

---

## Relationships

### Foreign Key Relationships

#### 1. roles ← users (1:N)

**Type**: One-to-Many  
**Role**: Reference data  
**Cascade**: ON DELETE RESTRICT (preserve roles)

```
Role A (ADMIN) ─── User 1
              ├─── User 2
              └─── User 3
```

**Purpose**: Users belong to exactly one role. Roles cannot be deleted if users reference them.

#### 2. users ← reservations (1:N)

**Type**: One-to-Many  
**Role**: Core relationship  
**Cascade**: ON DELETE CASCADE (preserve user history)

```
User A ─── Reservation 1 (2026-02-20 to 23)
       ├── Reservation 2 (2026-03-05 to 08)
       └── Reservation 3 (2026-03-15 to 18)
```

**Purpose**: Users make multiple reservations over time. When user is deleted, their reservations are also deleted (soft cascade in practice).

#### 3. rooms ← reservations (1:N)

**Type**: One-to-Many  
**Role**: Inventory management  
**Cascade**: ON DELETE RESTRICT (preserve room history)

```
Room 101 ─── Reservation A (confirmed)
         ├── Reservation B (pending)
         └── Reservation C (cancelled)
```

**Purpose**: Rooms are booked in multiple reservations. Room history is preserved even if cancelled.

#### 4. reservations ← room_ratings (1:N)

**Type**: One-to-Many  
**Role**: Feedback collection  
**Cascade**: ON DELETE CASCADE (cleanup ratings)

```
Reservation 1 ─── Rating (5 stars, "Great room!")
              ├── Rating (4 stars, "Clean but noisy")
              └── Rating (5 stars, "Excellent view!")
```

**Purpose**: Reservations may have multiple ratings from same user or through aggregate feedback.

---

## Constraints and Validation

### Primary Key Constraints

All tables use `INT AUTO_INCREMENT` for database-generated surrogate keys:
- ✅ Performance (integer comparison vs UUID)
- ✅ Simplicity (auto-increment)
- ✅ Compatibility (all ORMs support)
- ✅ Deterministic (order-preserving)

### Unique Constraints

| Table | Column(s) | Purpose |
|-------|-----------|---------|
| roles | role_name | Prevent duplicate role names |
| users | email | Unique login credential |
| rooms | room_number | Unique room identifier |
| reservations | reservation_number | Unique business identifier |

### Foreign Key Constraints

| Source | Target | Cascade | Purpose |
|--------|--------|---------|---------|
| users.role_id | roles.role_id | RESTRICT | Preserve roles, allow no deletions |
| reservations.user_id | users.user_id | CASCADE | Delete reservations when user deleted |
| reservations.room_id | rooms.room_id | RESTRICT | Preserve room inventory history |
| room_ratings.reservation_id | reservations.reservation_id | CASCADE | Clean ratings when reservation deleted |
| room_ratings.user_id | users.user_id | CASCADE | Clean ratings when user deleted |

### Check Constraints

| Table | Constraint | Validation |
|-------|-----------|-----------|
| reservations | chk_dates | `check_out_date > check_in_date` (stay > 0 nights) |
| reservations | chk_guests | `number_of_guests > 0` (minimum 1 guest) |
| room_ratings | rating CHECK | `rating >= 1 AND rating <= 5` (valid star rating) |

### ENUM Constraints (Type-Safe Domains)

| Column | Values | Purpose |
|--------|--------|---------|
| rooms.room_type | SINGLE, DOUBLE, SUITE, DELUXE, PENTHOUSE | Room classification |
| reservations.reservation_status | PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED | Lifecycle tracking |
| reservations.payment_status | UNPAID, PARTIAL, PAID, REFUNDED | Financial tracking |

---

## Indexes and Performance

### Index Strategy

**Indexing Principles Used**:
1. ✅ **Index Primary Keys** - Automatic (clustered index)
2. ✅ **Index Foreign Keys** - Faster JOIN operations
3. ✅ **Index WHERE Clauses** - Common filter columns
4. ✅ **Index ORDER BY** - Sorting performance
5. ✅ **Composite Indexes** - Range queries and multi-column filters

### Detailed Index List

#### Roles Table (1 index)
```sql
INDEX idx_role_name (role_name)  -- Quick lookup by name
```

#### Users Table (4 indexes)
```sql
INDEX idx_email (email)           -- Authentication lookup
INDEX idx_user_role (role_id)     -- Role-based filtering
INDEX idx_active_users (is_active) -- Active user queries
INDEX idx_created_at (created_at) -- Time-based sorting
```

#### Rooms Table (4 indexes)
```sql
INDEX idx_room_number (room_number)   -- Lookup by number
INDEX idx_room_type (room_type)       -- Filter by type
INDEX idx_availability (is_available) -- Available rooms query
INDEX idx_floor (floor_number)        -- Floor-based queries
```

#### Reservations Table (8 indexes + 2 composite)
```sql
-- Single-column indexes for WHERE clause filtering
INDEX idx_reservation_number (reservation_number)
INDEX idx_user_id (user_id)
INDEX idx_room_id (room_id)
INDEX idx_check_in (check_in_date)
INDEX idx_check_out (check_out_date)
INDEX idx_status (reservation_status)
INDEX idx_payment_status (payment_status)
INDEX idx_created_at (created_at)

-- Composite indexes for complex queries
INDEX idx_user_checkin (user_id, check_in_date)
  -- Query: SELECT * FROM reservations WHERE user_id=? AND check_in_date >= ?

INDEX idx_room_dates (room_id, check_in_date, check_out_date)
  -- Query: SELECT * FROM reservations WHERE room_id=? AND check_in BETWEEN ? AND ?
```

#### Room Ratings Table (3 indexes)
```sql
INDEX idx_reservation_rating (reservation_id) -- Join with reservations
INDEX idx_user_rating (user_id)               -- User's ratings
INDEX idx_rating_value (rating)               -- Quality filtering
```

### Query Performance Examples

**Query 1: Find available rooms for date range**
```sql
-- Uses: rooms.idx_availability, reservations.idx_room_dates
SELECT DISTINCT r.* FROM rooms r
LEFT JOIN reservations res ON r.room_id = res.room_id
  AND res.check_in_date < '2026-02-28'
  AND res.check_out_date > '2026-02-20'
  AND res.reservation_status IN ('CONFIRMED', 'CHECKED_IN')
WHERE r.is_available = TRUE
  AND res.reservation_id IS NULL;

-- Execution: Index scans (fast), minimal table scans
```

**Query 2: Get user's reservation history**
```sql
-- Uses: users.idx_email, reservations.idx_user_checkin
SELECT * FROM reservations 
WHERE user_id = (SELECT user_id FROM users WHERE email = 'john@example.com')
ORDER BY check_in_date DESC
LIMIT 10;

-- Execution: Index seek on email, then index range scan on user_id/date
```

**Query 3: Room occupancy analysis**
```sql
-- Uses: rooms.idx_room_number, reservations.idx_room_dates
SELECT r.room_number, 
       COUNT(res.reservation_id) as reservations,
       SUM(DATEDIFF(res.check_out_date, res.check_in_date)) as total_nights
FROM rooms r
LEFT JOIN reservations res ON r.room_id = res.room_id
WHERE res.reservation_status = 'CHECKED_OUT'
GROUP BY r.room_id
ORDER BY total_nights DESC;

-- Execution: Index scan with aggregation
```

---

## Database Views

### View 1: available_rooms

**Purpose**: Quickly find available rooms for UI and API

```sql
CREATE VIEW available_rooms AS
SELECT room_id, room_number, room_type, capacity, price_per_night, floor_number
FROM rooms
WHERE is_available = TRUE
ORDER BY floor_number, room_number;
```

**Usage**:
```sql
SELECT * FROM available_rooms WHERE room_type = 'DOUBLE';
-- Shows all available double rooms
```

### View 2: guest_reservations

**Purpose**: Guest-facing view of reservations with human-readable data

```sql
CREATE VIEW guest_reservations AS
SELECT res.reservation_id, res.reservation_number,
       u.first_name, u.last_name, u.email,
       r.room_number, r.room_type,
       res.check_in_date, res.check_out_date,
       res.reservation_status, res.payment_status, res.total_price
FROM reservations res
JOIN users u ON res.user_id = u.user_id
JOIN rooms r ON res.room_id = r.room_id
ORDER BY res.created_at DESC;
```

**Usage**:
```sql
SELECT * FROM guest_reservations 
WHERE email = 'john@example.com' AND reservation_status = 'CONFIRMED';
-- Shows John's confirmed reservations with all details
```

### View 3: room_occupancy

**Purpose**: Management analytics - occupancy and performance metrics

```sql
CREATE VIEW room_occupancy AS
SELECT r.room_id, r.room_number, r.room_type, r.capacity, r.price_per_night,
       COUNT(DISTINCT res.reservation_id) as total_reservations,
       SUM(DATEDIFF(res.check_out_date, res.check_in_date)) as total_nights_booked
FROM rooms r
LEFT JOIN reservations res ON r.room_id = res.room_id 
  AND res.reservation_status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT')
GROUP BY r.room_id
ORDER BY r.room_number;
```

**Usage**:
```sql
SELECT * FROM room_occupancy WHERE total_nights_booked > 100;
-- Shows most frequently booked rooms
```

---

## Stored Procedures

### Procedure: check_room_availability

**Purpose**: Efficiently check room availability for given date range and type

**Parameters**:
- `p_check_in_date`: Check-in date
- `p_check_out_date`: Check-out date  
- `p_room_type`: Room type (SINGLE, DOUBLE, SUITE, DELUXE, PENTHOUSE)

**Returns**: Available rooms matching criteria

```sql
CALL check_room_availability('2026-02-20', '2026-02-23', 'DOUBLE');
-- Returns all available double rooms for Feb 20-23
```

**Logic**:
1. Find rooms of specified type that are available
2. Exclude rooms with overlapping confirmed/checked-in reservations
3. Return results ordered by price
4. ORM layer uses this in Spring Data JPA named queries

---

## Seed Data

### Initial Roles (3 records)

| role_id | role_name | description |
|---------|-----------|-------------|
| 1 | ADMIN | Administrator - Full system access |
| 2 | STAFF | Hotel staff - Reservation and room management |
| 3 | GUEST | Regular guest - Booking access |

### Initial Users (4 records)

| user_id | email | first_name | last_name | role_id |
|---------|-------|-----------|-----------|---------|
| 1 | admin@oceanview.com | Admin | User | 1 |
| 2 | staff@oceanview.com | Staff | Member | 2 |
| 3 | john.doe@example.com | John | Doe | 3 |
| 4 | jane.smith@example.com | Jane | Smith | 3 |

**Note**: Password hashes use bcrypt format (placeholder for demo)

### Initial Rooms (10 records)

**Floor 1**:
- 101: SINGLE, $99.99/night
- 102: SINGLE, $99.99/night

**Floor 2**:
- 201: DOUBLE, $149.99/night
- 202: DOUBLE, $149.99/night

**Floor 3**:
- 301: SUITE, $249.99/night
- 302: SUITE, $249.99/night

**Floor 4**:
- 401: DELUXE, $199.99/night
- 402: DELUXE, $199.99/night

**Floor 5**:
- 501: PENTHOUSE, $499.99/night
- 502: PENTHOUSE, $499.99/night

### Initial Reservations (3 sample bookings)

| res# | guest | room | check-in | check-out | status | total |
|-----|-------|------|----------|-----------|--------|-------|
| RES-2026-0001 | John Doe | 101 | 2026-02-20 | 2026-02-23 | CONFIRMED | $299.97 |
| RES-2026-0002 | Jane Smith | 201 | 2026-02-25 | 2026-02-28 | CONFIRMED | $449.97 |
| RES-2026-0003 | John Doe | 301 | 2026-03-05 | 2026-03-08 | PENDING | $749.97 |

---

## Verification Steps

### Step 1: Connect to MySQL

```bash
mysql -u root -p
Enter password: [your_password]
```

### Step 2: Create Database

```bash
mysql> source /path/to/database/schema.sql;
```

Or execute entire file:

```bash
mysql -u root -p < database/schema.sql
```

### Step 3: Verify Database Creation

```sql
USE oceanview_db;
SHOW TABLES;
```

**Expected Output**:
```
+------------------+
| Tables_in_oceanview_db |
+------------------+
| roles            |
| users            |
| rooms            |
| reservations     |
| room_ratings     |
+------------------+
```

### Step 4: Verify Table Structure

```sql
DESCRIBE roles;
DESCRIBE users;
DESCRIBE rooms;
DESCRIBE reservations;
DESCRIBE room_ratings;
```

### Step 5: Verify Seed Data

```sql
SELECT COUNT(*) as role_count FROM roles;           -- Expected: 3
SELECT COUNT(*) as user_count FROM users;           -- Expected: 4
SELECT COUNT(*) as room_count FROM rooms;           -- Expected: 10
SELECT COUNT(*) as reservation_count FROM reservations; -- Expected: 3
```

### Step 6: Verify Indexes

```sql
SHOW INDEXES FROM roles;
SHOW INDEXES FROM users;
SHOW INDEXES FROM rooms;
SHOW INDEXES FROM reservations;
SHOW INDEXES FROM room_ratings;
```

### Step 7: Verify Views

```sql
SHOW FULL TABLES IN oceanview_db WHERE table_type = 'VIEW';
```

**Expected Output**:
```
+---------------------------+------------+
| Tables_in_oceanview_db    | Table_type |
+---------------------------+------------+
| available_rooms           | VIEW       |
| guest_reservations        | VIEW       |
| room_occupancy            | VIEW       |
+---------------------------+------------+
```

### Step 8: Test Views

```sql
SELECT * FROM available_rooms;
SELECT * FROM guest_reservations;
SELECT * FROM room_occupancy;
```

### Step 9: Test Stored Procedure

```sql
CALL check_room_availability('2026-02-20', '2026-02-23', 'DOUBLE');
```

### Step 10: Verify Constraints

```sql
-- This should fail (checkout before checkin)
INSERT INTO reservations (reservation_number, user_id, room_id, 
    check_in_date, check_out_date, number_of_guests, reservation_status, total_price, payment_status)
VALUES ('RES-2026-9999', 1, 1, '2026-03-10', '2026-03-05', 1, 'PENDING', 299.97, 'UNPAID');

-- This should fail (0 guests)
INSERT INTO reservations (reservation_number, user_id, room_id, 
    check_in_date, check_out_date, number_of_guests, reservation_status, total_price, payment_status)
VALUES ('RES-2026-9998', 1, 1, '2026-03-05', '2026-03-10', 0, 'PENDING', 299.97, 'UNPAID');

-- This should fail (duplicate email)
INSERT INTO users (email, password_hash, first_name, last_name, role_id)
VALUES ('john.doe@example.com', 'hashedpw', 'John', 'Different', 3);
```

---

## Next Steps (STEP 5)

The database schema is now complete and ready for JPA entity mapping.

**STEP 5 - Entity Classes Implementation** will:
1. Create JPA entities for each table
2. Implement relationships using Hibernate annotations
3. Add validation annotations (@NotNull, @Email, etc.)
4. Configure with Lombok for cleaner code
5. Add entity lifecycle callbacks for auditing

**Files to Create**:
- `backend/src/main/java/com/oceanview/reservation/model/Role.java`
- `backend/src/main/java/com/oceanview/reservation/model/User.java`
- `backend/src/main/java/com/oceanview/reservation/model/Room.java`
- `backend/src/main/java/com/oceanview/reservation/model/Reservation.java`
- `backend/src/main/java/com/oceanview/reservation/model/RoomRating.java`

---

## Summary

| Aspect | Details |
|--------|---------|
| **Status** | ✅ Complete |
| **Database** | oceanview_db |
| **Tables** | 5 normalized tables |
| **Relationships** | 4 foreign key relationships |
| **Constraints** | Primary, Foreign, Unique, Check |
| **Indexes** | 20+ performance indexes |
| **Views** | 3 database views |
| **Procedures** | 1 stored procedure |
| **Seed Data** | 3 roles, 4 users, 10 rooms, 3 reservations |
| **Validation** | 10-step verification process |
| **Design Pattern** | 3NF with star schema for analytics |

**Key Achievements**:
✅ Eliminated data redundancy through normalization  
✅ Enforced referential integrity with foreign keys  
✅ Optimized queries with strategic indexing  
✅ Enabled future scaling with proper structure  
✅ Provided seed data for testing  
✅ Created views and procedures for common operations  

---

**Documentation Version**: 2.0.0  
**Last Updated**: February 15, 2026  
**Next Phase**: STEP 5 - Entity Classes Implementation
