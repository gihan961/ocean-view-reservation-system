# STEP 6 Phase 2 Quick Start Guide - Repository Layer 🚀

**Phase**: STEP 6 - Backend Architecture Implementation  
**Current Phase**: Phase 1 ✅ COMPLETE  
**Next Phase**: Phase 2 - Repository Layer  
**Start Date**: February 16, 2026  
**Duration**: 1.5 days  

---

## Overview

Phase 2 focuses on creating the data access layer using Spring Data JPA. All 5 repository interfaces will be created with custom queries for complex operations like availability checking and conflict detection.

**Deliverables**: 5 Repository interfaces with 15+ custom query methods

---

## Phase 2 Tasks

### Task 1: Create RoleRepository

**File**: `src/main/java/com/oceanview/reservation/repository/RoleRepository.java`

```java
package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Find role by name
     */
    Optional<Role> findByName(String name);
    
    /**
     * Check if role exists by name
     */
    boolean existsByName(String name);
}
```

**Expected Output**: Simple repository with 2 custom queries

---

### Task 2: Create UserRepository

**File**: `src/main/java/com/oceanview/reservation/repository/UserRepository.java`

```java
package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by email for authentication
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if user exists by email
     */
    boolean existsByEmail(String email);
    
    /**
     * Find all active users
     */
    List<User> findByIsActiveTrue();
    
    /**
     * Find all users with specific role
     */
    List<User> findByRole_Id(Long roleId);
    
    /**
     * Check if user is admin
     */
    boolean existsByIsActiveTrueAndRole_Id(Long roleId);
}
```

**Expected Output**: 5 query methods for user operations

---

### Task 3: Create RoomRepository

**File**: `src/main/java/com/oceanview/reservation/repository/RoomRepository.java`

```java
package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    /**
     * Find room by room number
     */
    Optional<Room> findByRoomNumber(String roomNumber);
    
    /**
     * Find all available rooms
     */
    List<Room> findByStatusEquals(String status);
    
    /**
     * Find rooms by type
     */
    List<Room> findByRoomTypeEquals(String roomType);
    
    /**
     * Find available rooms for specific date range and capacity
     */
    @Query("SELECT r FROM Room r WHERE r.status = 'AVAILABLE' " +
           "AND r.capacity >= :capacity " +
           "AND r.id NOT IN (SELECT res.room.id FROM Reservation res " +
           "WHERE res.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN') " +
           "AND ((res.checkInDate < :checkOutDate) AND (res.checkOutDate > :checkInDate)))")
    List<Room> findAvailableRooms(@Param("checkInDate") LocalDate checkInDate,
                                   @Param("checkOutDate") LocalDate checkOutDate,
                                   @Param("capacity") Integer capacity);
    
    /**
     * Find rooms by price range
     */
    List<Room> findByPricePerNightBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Count available rooms
     */
    long countByStatusEquals(String status);
}
```

**Expected Output**: 7 query methods including complex availability query

---

### Task 4: Create ReservationRepository

**File**: `src/main/java/com/oceanview/reservation/repository/ReservationRepository.java`

```java
package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    /**
     * Find all reservations for a user
     */
    List<Reservation> findByUser_IdOrderByCreatedAtDesc(Long userId);
    
    /**
     * Find all reservations for a room
     */
    List<Reservation> findByRoom_IdOrderByCheckInDateDesc(Long roomId);
    
    /**
     * Find reservations by status
     */
    List<Reservation> findByStatusEquals(String status);
    
    /**
     * Find conflicting reservations for a room (date overlap)
     */
    @Query("SELECT r FROM Reservation r WHERE r.room.id = :roomId " +
           "AND r.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN') " +
           "AND ((r.checkInDate < :checkOutDate) AND (r.checkOutDate > :checkInDate))")
    List<Reservation> findConflictingReservations(@Param("roomId") Long roomId,
                                                   @Param("checkInDate") LocalDate checkInDate,
                                                   @Param("checkOutDate") LocalDate checkOutDate);
    
    /**
     * Find reservations within date range
     */
    List<Reservation> findByCheckInDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * Count pending reservations
     */
    long countByStatusEquals(String status);
    
    /**
     * Find user's current/upcoming reservations
     */
    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId " +
           "AND r.checkOutDate >= CURRENT_DATE " +
           "AND r.status != 'CANCELLED' " +
           "ORDER BY r.checkInDate DESC")
    List<Reservation> findUpcomingReservations(@Param("userId") Long userId);
}
```

**Expected Output**: 8 query methods including conflict detection

---

### Task 5: Create RoomRatingRepository

**File**: `src/main/java/com/oceanview/reservation/repository/RoomRatingRepository.java`

```java
package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.RoomRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRatingRepository extends JpaRepository<RoomRating, Long> {
    
    /**
     * Find all ratings for a room
     */
    List<RoomRating> findByRoom_IdOrderByCreatedAtDesc(Long roomId);
    
    /**
     * Find all ratings by a user
     */
    List<RoomRating> findByReservation_User_IdOrderByCreatedAtDesc(Long userId);
    
    /**
     * Check if rating exists for reservation (prevent duplicates)
     */
    boolean existsByReservation_Id(Long reservationId);
    
    /**
     * Get average rating for a room
     */
    @Query("SELECT AVG(rr.rating) FROM RoomRating rr WHERE rr.room.id = :roomId")
    Optional<Double> getAverageRatingForRoom(@Param("roomId") Long roomId);
    
    /**
     * Count ratings for a room
     */
    long countByRoom_Id(Long roomId);
    
    /**
     * Find high-rated rooms (avg rating >= threshold)
     */
    @Query("SELECT r.room FROM RoomRating r GROUP BY r.room.id " +
           "HAVING AVG(r.rating) >= :minRating")
    List<Long> findHighRatedRooms(@Param("minRating") Double minRating);
}
```

**Expected Output**: 6 query methods including aggregation

---

## Implementation Checklist

### Before Starting

- [ ] Review STEP_6_BACKEND_ARCHITECTURE_PLAN.md
- [ ] Understand entity relationships
- [ ] Review Spring Data JPA documentation
- [ ] Check database schema indexes

### During Implementation

- [ ] Create each repository interface
- [ ] Add @Repository annotation
- [ ] Implement custom @Query methods
- [ ] Add Javadoc for each method
- [ ] Use JPQL for queries (not native SQL when possible)
- [ ] Consider index effectiveness

### After Implementation

- [ ] Build project: `mvn clean compile`
- [ ] Verify no compilation errors
- [ ] Create repository tests (Phase 5)
- [ ] Update git commits
- [ ] Document in Phase 2 completion file

---

## Key Patterns

### Simple Query Method

```java
Optional<User> findByEmail(String email);
```
- Spring Data generates SQL: `SELECT * FROM users WHERE email = ?`

### Complex Query with @Query

```java
@Query("SELECT r FROM Room r WHERE r.status = 'AVAILABLE' " +
       "AND r.capacity >= :capacity")
List<Room> findAvailableRooms(@Param("capacity") Integer capacity);
```
- JPQL for complex queries
- `@Param` binds method parameters

### Aggregation Queries

```java
@Query("SELECT AVG(rr.rating) FROM RoomRating rr WHERE rr.room.id = :roomId")
Optional<Double> getAverageRatingForRoom(@Param("roomId") Long roomId);
```
- Aggregation functions: AVG, COUNT, SUM, MAX, MIN
- Return Optional for nullable results

---

## Testing Preview

**Phase 2 Testing** (Phase 5 execution):

```java
@DataJpaTest
class RoomRepositoryTest {
    
    @Test
    void testFindAvailableRooms() {
        // Create test data
        // Call findAvailableRooms()
        // Assert results
    }
    
    @Test
    void testFindConflictingReservations() {
        // Create conflicting reservation
        // Call findConflictingReservations()
        // Assert conflict detected
    }
}
```

---

## Performance Considerations

### Query Optimization

1. **Use Indexes**
   - Room status index for availability queries
   - Reservation dates index for conflict detection
   - User email index for authentication

2. **Fetch Strategy**
   - Lazy load relationships in queries
   - Avoid N+1 problem with joins

3. **Pagination**
   - Add Pageable parameter for large datasets
   - Example: `Page<Reservation> findByUser_Id(Long userId, Pageable pageable)`

---

## Expected Metrics

### Phase 2 Targets

| Metric | Target | Expected |
|--------|--------|----------|
| Repository Classes | 5 | 5 |
| Total Query Methods | 20+ | 25+ |
| Lines of Code | 400+ | 450+ |
| Javadoc Coverage | 100% | 100% |
| Build Status | Pass | Pass |

---

## Timeline

| Task | Estimated Time |
|------|-----------------|
| RoleRepository | 15 min |
| UserRepository | 20 min |
| RoomRepository | 30 min |
| ReservationRepository | 30 min |
| RoomRatingRepository | 20 min |
| Documentation | 20 min |
| Testing/Verification | 15 min |
| **Total** | **2.5 hours** |

**Duration**: 1.5 days (including documentation and verification)

---

## Common Mistakes to Avoid

1. ❌ Don't use field injection in repositories
   - ✅ Do use constructor injection in services

2. ❌ Don't write native SQL when JPQL works
   - ✅ Do use JPQL for portability

3. ❌ Don't forget @Param annotations
   - ✅ Do name all parameters

4. ❌ Don't miss index effectiveness
   - ✅ Do review indexes before complex queries

5. ❌ Don't skip Javadoc
   - ✅ Do document each query method

---

## Success Criteria

**Phase 2 Complete When**:
- ✅ All 5 repositories created
- ✅ 25+ query methods implemented
- ✅ All methods have Javadoc
- ✅ Project builds without errors
- ✅ No compiler warnings
- ✅ Code follows Google Style Guide

---

## Next Phase Preview

### Phase 3: Service Layer

After Phase 2 is complete, Phase 3 will create 8 service classes:
- AuthenticationService
- UserService
- RoomService
- ReservationService
- RoomRatingService
- BillingService
- NotificationService
- ReportService

Each service will inject repositories and implement business logic with @Transactional annotations.

---

## Quick Reference

### Repository Interface Template

```java
package com.oceanview.reservation.repository;

import com.oceanview.reservation.model.YourEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface YourEntityRepository extends JpaRepository<YourEntity, Long> {
    
    /**
     * Javadoc describing the query
     */
    // Query method here
}
```

### @Query Template

```java
@Query("SELECT e FROM YourEntity e WHERE e.field = :parameter")
YourEntity findByField(@Param("parameter") String parameter);
```

### Named Parameter Template

```java
@Query("... WHERE e.field1 = :param1 AND e.field2 = :param2")
List<YourEntity> findBy(@Param("param1") String param1, 
                       @Param("param2") String param2);
```

---

## File Structure After Phase 2

```
src/main/java/com/oceanview/reservation/
├── model/                           ✅ Phase 1
│   ├── Role.java
│   ├── User.java
│   ├── Room.java
│   ├── Reservation.java
│   └── RoomRating.java
├── repository/                      🔄 Phase 2 (IN PROGRESS)
│   ├── RoleRepository.java
│   ├── UserRepository.java
│   ├── RoomRepository.java
│   ├── ReservationRepository.java
│   └── RoomRatingRepository.java
├── service/                         🔄 Phase 3 (Ready)
├── controller/                      🔄 Phase 4 (Ready)
├── dto/                             🔄 Phase 2-3 (Ready)
├── exception/                       🔄 Phase 2-3 (Ready)
├── config/                          🔄 Phase 2-3 (Ready)
└── util/                            🔄 Phase 5 (Ready)
```

---

## Getting Started

### Step 1: Create Repository Package
```bash
mkdir -p src/main/java/com/oceanview/reservation/repository
```

### Step 2: Create Repository Files
- Create RoleRepository.java
- Create UserRepository.java
- Create RoomRepository.java
- Create ReservationRepository.java
- Create RoomRatingRepository.java

### Step 3: Build & Test
```bash
mvn clean compile -DskipTests
```

### Step 4: Verify Success
- Check for compilation errors: None
- Check for warnings: None
- Check build time: ~4-5 seconds

---

**Status**: Ready for Phase 2 Implementation 🚀  
**Previous Phase**: Phase 1 ✅ COMPLETE  
**Next Phase**: Phase 2 Repository Layer  
**Start Date**: February 16, 2026  

