# 🗄️ DATABASE DOCUMENTATION — Ocean View Reservation System

## Entity-Relationship Diagram (ER Diagram)

```
┌──────────────────────┐         ┌──────────────────────┐
│       USERS          │         │       ROOMS          │
├──────────────────────┤         ├──────────────────────┤
│ id (PK)              │         │ id (PK)              │
│ username (UNIQUE)    │         │ room_number (UNIQUE) │
│ email (UNIQUE)       │         │ capacity             │
│ password (BCrypt)    │         │ price_per_night      │
│ first_name           │         │ status               │
│ last_name            │         │ amenities (JSON)     │
│ phone                │         │ floor                │
│ address              │         │ description          │
│ role (ENUM)          │         │ created_at           │
│ created_at           │         │ updated_at           │
│ updated_at           │         │                      │
└──────────────────────┘         └──────────────────────┘
         △ 1                                △ 1
         │                                  │
         │ 1:N                              │ 1:N
         │ user_id (FK)                     │ room_id (FK)
         │                                  │
         │                                  │
         └──────────────────────────────────┘
                    ┌──────────────────────────┐
                    │    RESERVATIONS          │
                    ├──────────────────────────┤
                    │ id (PK)                  │
                    │ user_id (FK)             │
                    │ room_id (FK)             │
                    │ check_in_date            │
                    │ check_out_date           │
                    │ total_price              │
                    │ status (ENUM)            │
                    │ special_requests         │
                    │ created_at               │
                    │ updated_at               │
                    └──────────────────────────┘
```

---

## 📋 Table Definitions

### USERS Table

**Purpose**: Store user account information

```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) UNIQUE NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  first_name VARCHAR(50),
  last_name VARCHAR(50),
  phone VARCHAR(20),
  address VARCHAR(255),
  role ENUM('ADMIN', 'USER', 'GUEST') DEFAULT 'USER',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  INDEX idx_email (email),
  INDEX idx_username (username),
  INDEX idx_role (role)
);
```

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique user identifier |
| username | VARCHAR(50) | UNIQUE, NOT NULL | User login username |
| email | VARCHAR(100) | UNIQUE, NOT NULL | User email address |
| password | VARCHAR(255) | NOT NULL | BCrypt hashed password |
| first_name | VARCHAR(50) | NULLABLE | User's first name |
| last_name | VARCHAR(50) | NULLABLE | User's last name |
| phone | VARCHAR(20) | NULLABLE | Phone number |
| address | VARCHAR(255) | NULLABLE | Physical address |
| role | ENUM | DEFAULT 'USER' | ADMIN, USER, or GUEST |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Account creation time |
| updated_at | TIMESTAMP | ON UPDATE CURRENT_TIMESTAMP | Last update time |

**Indexes**:
- PRIMARY KEY on `id` - Fast user lookup
- UNIQUE on `email` - Prevent duplicate accounts
- UNIQUE on `username` - Prevent duplicate usernames
- INDEX on `role` - Fast permission queries

**Sample Data**:
```sql
INSERT INTO users VALUES (
  1,
  'john_doe',
  'john@example.com',
  '$2a$10$abcd...',  -- BCrypt hash
  'John',
  'Doe',
  '+1234567890',
  '123 Main St, City',
  'USER',
  '2024-01-15 10:00:00',
  '2024-01-15 10:00:00'
);
```

---

### ROOMS Table

**Purpose**: Store room inventory information

```sql
CREATE TABLE rooms (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  room_number VARCHAR(10) UNIQUE NOT NULL,
  capacity INT NOT NULL,
  price_per_night DECIMAL(10, 2) NOT NULL,
  status ENUM('AVAILABLE', 'OCCUPIED', 'MAINTENANCE') DEFAULT 'AVAILABLE',
  amenities JSON,
  floor INT,
  description TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  INDEX idx_status (status),
  INDEX idx_floor (floor),
  INDEX idx_capacity (capacity)
);
```

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY | Unique room identifier |
| room_number | VARCHAR(10) | UNIQUE, NOT NULL | Room number (e.g., "101") |
| capacity | INT | NOT NULL | Max guests (2-10) |
| price_per_night | DECIMAL(10,2) | NOT NULL | Price in dollars/euros |
| status | ENUM | DEFAULT 'AVAILABLE' | AVAILABLE, OCCUPIED, or MAINTENANCE |
| amenities | JSON | NULLABLE | Array of amenities |
| floor | INT | NULLABLE | Floor number |
| description | TEXT | NULLABLE | Room description |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | ON UPDATE | Last update time |

**Indexes**:
- PRIMARY KEY on `id` - Fast room lookup
- UNIQUE on `room_number` - Prevent duplicate room numbers
- INDEX on `status` - Fast availability queries
- INDEX on `floor` - Fast floor-based queries
- INDEX on `capacity` - Fast capacity-based searches

**Sample Data**:
```sql
INSERT INTO rooms VALUES (
  1,
  '101',
  2,
  150.00,
  'AVAILABLE',
  '["WiFi", "AC", "TV", "Private Bathroom"]',
  1,
  'Cozy double room with ocean view',
  '2024-01-01 08:00:00',
  '2024-01-01 08:00:00'
);
```

---

### RESERVATIONS Table

**Purpose**: Store reservation bookings

```sql
CREATE TABLE reservations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  room_id BIGINT NOT NULL,
  check_in_date DATE NOT NULL,
  check_out_date DATE NOT NULL,
  total_price DECIMAL(10, 2) NOT NULL,
  status ENUM('CONFIRMED', 'CANCELLED', 'COMPLETED') DEFAULT 'CONFIRMED',
  special_requests TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE RESTRICT,
  
  INDEX idx_user_id (user_id),
  INDEX idx_room_id (room_id),
  INDEX idx_status (status),
  INDEX idx_check_in_date (check_in_date),
  INDEX idx_check_out_date (check_out_date),
  UNIQUE KEY unique_room_dates (room_id, check_in_date, check_out_date)
);
```

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY | Unique reservation identifier |
| user_id | BIGINT | FOREIGN KEY, NOT NULL | Reference to USERS table |
| room_id | BIGINT | FOREIGN KEY, NOT NULL | Reference to ROOMS table |
| check_in_date | DATE | NOT NULL | Reservation start date |
| check_out_date | DATE | NOT NULL | Reservation end date |
| total_price | DECIMAL(10,2) | NOT NULL | Total booking price |
| status | ENUM | DEFAULT 'CONFIRMED' | CONFIRMED, CANCELLED, or COMPLETED |
| special_requests | TEXT | NULLABLE | Guest special requests |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Booking creation time |
| updated_at | TIMESTAMP | ON UPDATE | Last update time |

**Foreign Keys**:
- `user_id` → `users(id)` - Link to guest
- `room_id` → `rooms(id)` - Link to room

**Indexes**:
- PRIMARY KEY on `id` - Fast reservation lookup
- INDEX on `user_id` - Fast guest reservation queries
- INDEX on `room_id` - Fast room reservation queries
- INDEX on `status` - Fast status queries
- INDEX on `check_in_date` - Fast date range queries
- INDEX on `check_out_date` - Fast checkout queries
- UNIQUE on (room_id, check_in_date, check_out_date) - Prevent double-booking

**Sample Data**:
```sql
INSERT INTO reservations VALUES (
  1,
  1,
  1,
  '2024-02-20',
  '2024-02-22',
  300.00,
  'CONFIRMED',
  'High floor preferred, early check-in',
  '2024-02-15 10:00:00',
  '2024-02-15 10:00:00'
);
```

---

## 🔍 Key Relationships

### 1-N: User to Reservations
```
One user can have many reservations
SELECT r.* FROM reservations r
JOIN users u ON r.user_id = u.id
WHERE u.id = ?
```

### 1-N: Room to Reservations
```
One room can have many reservations (on different dates)
SELECT r.* FROM reservations r
WHERE r.room_id = ? AND r.status = 'CONFIRMED'
```

### Conflict Detection (Room Availability)
```
Check if room is available for date range:
SELECT COUNT(*) FROM reservations
WHERE room_id = ?
AND status = 'CONFIRMED'
AND check_in_date < ?  -- Requested checkout
AND check_out_date > ? -- Requested checkin
```

---

## 📊 Query Performance

### Top Queries by Frequency

**1. Find Available Rooms**
```sql
SELECT * FROM rooms
WHERE status = 'AVAILABLE'
AND id NOT IN (
  SELECT room_id FROM reservations
  WHERE status = 'CONFIRMED'
  AND check_in_date < ? AND check_out_date > ?
)
ORDER BY price_per_night
```
**Optimization**: Index on (status, room_id)

**2. Get User Reservations**
```sql
SELECT r.*, ro.room_number, ro.price_per_night
FROM reservations r
JOIN rooms ro ON r.room_id = ro.id
WHERE r.user_id = ?
ORDER BY r.check_in_date DESC
```
**Optimization**: Index on (user_id, check_in_date)

**3. Monthly Revenue Report**
```sql
SELECT
  DATE_TRUNC(r.check_in_date, MONTH) as month,
  SUM(r.total_price) as revenue,
  COUNT(*) as reservations
FROM reservations r
WHERE r.status IN ('CONFIRMED', 'COMPLETED')
GROUP BY DATE_TRUNC(r.check_in_date, MONTH)
ORDER BY month DESC
```
**Optimization**: Index on (check_in_date, status)

**4. Occupancy Report**
```sql
SELECT
  r.check_in_date as date,
  COUNT(DISTINCT r.room_id) as occupied_rooms,
  (SELECT COUNT(*) FROM rooms) as total_rooms
FROM reservations r
WHERE r.status = 'CONFIRMED'
GROUP BY r.check_in_date
ORDER BY date DESC
```
**Optimization**: Composite index on (status, check_in_date)

---

## 🔒 Data Integrity Constraints

### Cascade Delete
```sql
-- When a user is deleted, their reservations are deleted
ALTER TABLE reservations
ADD CONSTRAINT fk_user_id
FOREIGN KEY (user_id) REFERENCES users(id)
ON DELETE CASCADE
```

### Restrict Delete
```sql
-- Cannot delete a room if it has reservations
ALTER TABLE reservations
ADD CONSTRAINT fk_room_id
FOREIGN KEY (room_id) REFERENCES rooms(id)
ON DELETE RESTRICT
```

### Check Constraints
```sql
-- Ensure checkout is after checkin
ALTER TABLE reservations
ADD CONSTRAINT check_dates
CHECK (check_out_date > check_in_date)

-- Ensure price is positive
ALTER TABLE rooms
ADD CONSTRAINT check_price
CHECK (price_per_night > 0)

-- Ensure capacity is valid
ALTER TABLE rooms
ADD CONSTRAINT check_capacity
CHECK (capacity BETWEEN 1 AND 10)
```

---

## 📈 Indexes for Performance

### USERS Table Indexes
```sql
-- Fast authentication
CREATE UNIQUE INDEX idx_email ON users(email);
CREATE UNIQUE INDEX idx_username ON users(username);

-- Fast role-based queries
CREATE INDEX idx_role ON users(role);

-- Fast user creation timestamp queries
CREATE INDEX idx_created_at ON users(created_at);
```

### ROOMS Table Indexes
```sql
-- Fast room lookup
CREATE UNIQUE INDEX idx_room_number ON rooms(room_number);

-- Fast availability search
CREATE INDEX idx_status ON rooms(status);
CREATE INDEX idx_capacity ON rooms(capacity);

-- Fast floor-based queries
CREATE INDEX idx_floor ON rooms(floor);
```

### RESERVATIONS Table Indexes
```sql
-- Fast user reservation lookup
CREATE INDEX idx_user_id ON reservations(user_id);

-- Fast room availability check
CREATE INDEX idx_room_id_dates ON reservations(room_id, check_in_date, check_out_date);

-- Fast status queries
CREATE INDEX idx_status ON reservations(status);

-- Fast date range queries
CREATE INDEX idx_check_in_date ON reservations(check_in_date);
CREATE INDEX idx_check_out_date ON reservations(check_out_date);

-- Prevent double-booking
CREATE UNIQUE INDEX idx_unique_booking ON reservations(room_id, check_in_date, check_out_date);
```

---

## 🗄️ Connection Pool Configuration

```yaml
# application-prod.yml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20      # Max connections
      minimum-idle: 5            # Min idle connections
      connection-timeout: 30000  # 30 seconds
      idle-timeout: 600000       # 10 minutes
      max-lifetime: 1800000      # 30 minutes
      auto-commit: true
```

**Performance Impact**:
- Reduces database connection overhead
- Improves response times for concurrent requests
- Prevents connection exhaustion

---

## 📊 Database Statistics

### Storage Estimation
```
USERS table:     ~1 MB (10,000 users)
ROOMS table:     ~100 KB (500 rooms)
RESERVATIONS:    ~50 MB (500,000 reservations)
Total:           ~51 MB (typical)
```

### Backup Strategy
```
Daily incremental backup
Weekly full backup
Retention: 30 days
Location: Secure external storage
```

---

## 🔄 Database Transactions

### ACID Properties
- **Atomicity**: All-or-nothing (reservation booking)
- **Consistency**: Data integrity maintained
- **Isolation**: Concurrent operations don't interfere
- **Durability**: Data persists after commit

### Transaction Example: Booking Room
```java
@Transactional
public Reservation createReservation(ReservationDTO dto) {
  // Step 1: Check availability (read lock)
  List<Reservation> conflicts = findConflicts(...);
  if (!conflicts.isEmpty()) {
    throw new InvalidReservationException();
  }
  
  // Step 2: Calculate price
  BigDecimal totalPrice = calculatePrice(dto);
  
  // Step 3: Create and save (write)
  Reservation reservation = new Reservation(...);
  return reservationRepository.save(reservation);
  
  // All steps succeed together or roll back together
}
```

---

## 🚀 Scaling Considerations

### Current Limits
- MySQL can handle: ~1M reservations/month
- Query response time: <100ms (with proper indexes)
- Concurrent connections: 20 default

### Future Optimization
1. **Database Replication**: Master-slave setup
2. **Read Replicas**: Separate read/write databases
3. **Partitioning**: Split reservations by year
4. **Caching**: Redis for frequently accessed data
5. **Archive**: Move old data to separate storage

---

**Database Type**: MySQL 8.2
**Version**: 1.0
**Status**: Production ✅
**Last Updated**: February 18, 2026
