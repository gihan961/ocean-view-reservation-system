# STEP 14 — Testing Implementation Guide

**Date**: February 17, 2026  
**Status**: 🔵 Implementation In Progress  
**Phase**: Comprehensive Testing Framework

---

## 📚 Testing Framework Overview

This guide provides detailed instructions for implementing comprehensive unit and integration tests for the Ocean View Reservation System using:
- **Framework**: JUnit 5
- **Mocking**: Mockito
- **Integration**: Spring Test, Spring Boot Test
- **Database**: H2 (in-memory for tests)
- **Coverage**: 85%+ target

---

## 🧪 Test Types & Coverage

### 1. **Repository Layer Tests** (55+ test methods)
**Purpose**: Test JPA data persistence operations  
**Framework**: `@DataJpaTest`  
**Database**: H2 in-memory  

**Test Classes**:
- `UserRepositoryTests` (15 tests)
- `RoomRepositoryTests` (12 tests)
- `ReservationRepositoryTests` (18 tests)
- `RoleRepositoryTests` (10 tests)

**Example Test Structure**:
```java
@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTests {
    @Autowired
    private UserRepository userRepository;
    
    @Test
    void testFindByEmail() {
        // Arrange - create test data
        User user = TestDataBuilder.aUser()
            .withEmail("test@example.com")
            .build();
        userRepository.save(user);
        
        // Act - perform operation
        Optional<User> found = userRepository.findByEmail("test@example.com");
        
        // Assert - verify results
        assertTrue(found.isPresent());
        assertEquals("test@example.com", found.get().getEmail());
    }
}
```

**What Gets Tested**:
- ✅ CRUD operations (Create, Read, Update, Delete)
- ✅ Custom query methods
- ✅ Uniqueness constraints
- ✅ Relationship loading
- ✅ Pagination and sorting

---

### 2. **Service Layer Tests** (108+ test methods)
**Purpose**: Test business logic and calculations  
**Framework**: `@ExtendWith(MockitoExtension.class)`  
**Mocking**: Mockito for repository dependencies  

**Test Classes**:
- `UserServiceTests` (20 tests)
- `RoomServiceTests` (18 tests)
- `ReservationServiceTests` (30 tests)
- `ReportingServiceTests` (25 tests)
- `AuthenticationServiceTests` (15 tests)

**Example Test Structure**:
```java
@ExtendWith(MockitoExtension.class)
class UserServiceTests {
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private UserService userService;
    
    @Test
    void testRegisterUser_ValidData_Success() {
        // Arrange
        UserDTO userDTO = new UserDTO(/* ... */);
        when(userRepository.existsByEmail(userDTO.getEmail()))
            .thenReturn(false);
        when(userRepository.save(any(User.class)))
            .thenReturn(new User(/* ... */));
        
        // Act
        User result = userService.register(userDTO);
        
        // Assert
        assertNotNull(result);
        verify(userRepository, times(1)).save(any(User.class));
    }
}
```

**What Gets Tested**:
- ✅ Business logic validation
- ✅ Error handling
- ✅ State transitions
- ✅ Calculations and formulas
- ✅ Workflow orchestration

---

### 3. **Controller Layer Tests** (99+ test methods)
**Purpose**: Test REST API endpoints  
**Framework**: `@WebMvcTest` or `@SpringBootTest`  
**Client**: MockMvc for HTTP requests  

**Test Classes**:
- `AuthControllerTests` (20 tests)
- `UserControllerTests` (18 tests)
- `RoomControllerTests` (16 tests)
- `ReservationControllerTests` (25 tests)
- `ReportingControllerTests` (20 tests)

**Example Test Structure**:
```java
@WebMvcTest(UserController.class)
class UserControllerTests {
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private UserService userService;
    
    @Test
    void testGetUserById_ValidId_Returns200() throws Exception {
        // Arrange
        User user = TestDataBuilder.aUser().build();
        when(userService.getUserById(1L)).thenReturn(user);
        
        // Act & Assert
        mockMvc.perform(get("/api/users/1")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }
}
```

**What Gets Tested**:
- ✅ HTTP endpoints and methods
- ✅ Request/response handling
- ✅ Status codes
- ✅ JSON serialization
- ✅ Header handling

---

### 4. **Security Tests** (27+ test methods)
**Purpose**: Test authentication and authorization  
**Framework**: Spring Security Test  

**Test Classes**:
- `JwtAuthenticationFilterTests` (12 tests)
- `JwtTokenProviderTests` (15 tests)

**Example Test Structure**:
```java
@SpringBootTest
@AutoConfigureMockMvc
class JwtAuthenticationFilterTests {
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testValidToken_RequestSucceeds() throws Exception {
        String token = "valid.jwt.token";
        
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }
}
```

---

### 5. **Validation Tests** (34+ test methods)
**Purpose**: Test input validation and constraints  

**Test Classes**:
- `UserValidationTests` (12 tests)
- `ReservationValidationTests` (14 tests)
- `RoomValidationTests` (8 tests)

---

## 🛠️ Test Data Builder Usage

### User Builder Examples

```java
// Create basic user
User user = TestDataBuilder.aUser()
    .withFirstName("John")
    .withLastName("Doe")
    .withEmail("john@example.com")
    .build();

// Create admin user
User admin = TestDataBuilder.createAdminUser();

// Create staff user
User staff = TestDataBuilder.createStaffUser();

// Create inactive user
User inactive = TestDataBuilder.aUser()
    .withEmail("inactive@example.com")
    .inactive()
    .build();
```

### Room Builder Examples

```java
// Create basic room
Room room = TestDataBuilder.aRoom()
    .withRoomNumber("101")
    .withRoomType("STANDARD")
    .withPricePerNight(100.00)
    .withCapacity(2)
    .build();

// Create deluxe room
Room deluxe = TestDataBuilder.createDeluxeRoom();

// Create suite room
Room suite = TestDataBuilder.createSuiteRoom();

// Create maintenance room
Room maintenance = TestDataBuilder.aRoom()
    .withStatus("MAINTENANCE")
    .build();
```

### Reservation Builder Examples

```java
// Create basic reservation
User guest = TestDataBuilder.createGuestUser();
Room room = TestDataBuilder.createStandardRoom();
Reservation res = TestDataBuilder.aReservation()
    .withGuest(guest)
    .withRoom(room)
    .withCheckInDate(LocalDate.now().plusDays(1))
    .withCheckOutDate(LocalDate.now().plusDays(3))
    .build();

// Create confirmed reservation
Reservation confirmed = TestDataBuilder
    .createConfirmedReservation(guest, room);

// Create reservation for next week
Reservation nextWeek = TestDataBuilder.aReservation()
    .withCheckInDate(LocalDate.now().plusWeeks(1))
    .withCheckOutDate(LocalDate.now().plusWeeks(1).plusDays(2))
    .build();
```

---

## 🎯 Test Naming Convention

### Format
```
[MethodName]_[Scenario]_[ExpectedResult]
```

### Examples

**For Service Tests**:
- `createReservation_ValidData_ReservationCreated`
- `createReservation_InvalidDates_ThrowsException`
- `getReservationById_ExistingId_ReturnsReservation`
- `getReservationById_NonExistingId_ThrowsNotFoundException`
- `updateReservation_PendingToConfirmed_StatusUpdated`

**For Controller Tests**:
- `getUser_ValidId_Returns200`
- `getUser_InvalidId_Returns400`
- `createUser_ValidData_Returns201`
- `createUser_DuplicateEmail_Returns409`

**For Repository Tests**:
- `save_NewUser_UserPersisted`
- `findByEmail_ExistingEmail_ReturnsUser`
- `findByEmail_NonExistingEmail_ReturnsEmpty`
- `delete_ExistingUser_UserRemoved`

---

## ✅ Arrange-Act-Assert Pattern

All tests follow AAA pattern:

```java
@Test
void testExample() {
    // ARRANGE - Setup test data and mocks
    User testUser = TestDataBuilder.aUser()
        .withEmail("test@example.com")
        .build();
    when(userRepository.findByEmail("test@example.com"))
        .thenReturn(Optional.of(testUser));
    
    // ACT - Execute the method being tested
    User result = userService.getUserByEmail("test@example.com");
    
    // ASSERT - Verify the results
    assertNotNull(result);
    assertEquals("test@example.com", result.getEmail());
    verify(userRepository, times(1))
        .findByEmail("test@example.com");
}
```

---

## 🔍 Test Methods & Coverage Targets

### Repository Tests (55 tests)

**UserRepositoryTests** (15 tests):
- ✅ save() - 2 tests
- ✅ findByEmail() - 2 tests  
- ✅ findByEmailAndIsActiveTrue() - 2 tests
- ✅ findById() - 2 tests
- ✅ update() - 2 tests
- ✅ delete() - 2 tests
- ✅ existsByEmail() - 1 test

**RoomRepositoryTests** (12 tests):
- ✅ save() - 1 test
- ✅ findById() - 1 test
- ✅ findByRoomNumber() - 2 tests
- ✅ findByStatus() - 2 tests
- ✅ findByRoomType() - 2 tests
- ✅ update() - 2 tests
- ✅ delete() - 1 test
- ✅ findAll with pagination - 1 test

**ReservationRepositoryTests** (18 tests):
- ✅ save() - 1 test
- ✅ findByStatus() - 2 tests
- ✅ findByGuestEmail() - 2 tests
- ✅ findByRoomId() - 2 tests
- ✅ findByDateRange() - 3 tests
- ✅ Complex query scenarios - 4 tests
- ✅ update() - 1 test
- ✅ delete() - 1 test

**RoleRepositoryTests** (10 tests):
- ✅ save() - 1 test
- ✅ findByName() - 2 tests
- ✅ findAll() - 2 tests
- ✅ update() - 2 tests
- ✅ delete() - 1 test

---

### Service Tests (108 tests)

**UserServiceTests** (20 tests):
- registerUser_ValidData_UserCreated
- registerUser_DuplicateEmail_ThrowsException
- authenticateUser_ValidCredentials_ReturnsToken
- authenticateUser_InvalidPassword_ThrowsException
- getUserById_ValidId_ReturnsUser
- getUserById_InvalidId_ThrowsException
- updateUser_ValidData_UserUpdated
- deleteUser_ValidId_UserDeleted
- (+ 12 more tests)

**RoomServiceTests** (18 tests):
- createRoom_ValidData_RoomCreated
- isRoomAvailable_AvailableRoom_ReturnsTrue
- isRoomAvailable_OccupiedRoom_ReturnsFalse
- updateRoomStatus_NewStatus_StatusUpdated
- getAllAvailableRooms_ReturnsOnlyAvailable
- (+ 13 more tests)

**ReservationServiceTests** (30 tests):
- createReservation_ValidData_ReservationCreated
- createReservation_RoomNotAvailable_ThrowsException
- createReservation_InvalidDates_ThrowsException
- getReservationById_ValidId_ReturnsReservation
- updateReservationStatus_ValidTransition_StatusUpdated
- cancelReservation_PendingReservation_Cancelled
- getReservationsByGuestEmail_ValidEmail_ReturnsReservations
- (+ 23 more tests)

**ReportingServiceTests** (25 tests):
- generateMonthlyReservationReport_ValidMonth_ReportGenerated
- generateRevenueReport_ValidMonth_CalculationsCorrect
- generateOccupancyReport_ValidMonth_MetricsCalculated
- calculateRevPAR_ValidData_CorrectCalculation
- calculateOccupancyPercentage_ValidData_CorrectPercentage
- (+ 20 more tests)

**AuthenticationServiceTests** (15 tests):
- generateToken_ValidUser_TokenGenerated
- validateToken_ValidToken_ReturnsTrue
- validateToken_InvalidToken_ReturnsFalse
- extractClaims_ValidToken_ClaimsExtracted
- (+ 11 more tests)

---

### Controller Tests (99 tests)

**AuthControllerTests** (20 tests):
- register_ValidData_Returns201
- register_DuplicateEmail_Returns409
- login_ValidCredentials_Returns200WithToken
- login_InvalidCredentials_Returns401
- refresh_ValidToken_Returns200WithNewToken
- logout_ValidToken_Returns204
- (+ 14 more tests)

**UserControllerTests** (18 tests):
- getUser_ValidId_Returns200
- getUser_InvalidId_Returns404
- createUser_ValidData_Returns201
- updateUser_ValidData_Returns200
- deleteUser_ValidId_Returns204
- (+ 13 more tests)

**RoomControllerTests** (16 tests):
- getRooms_NoFilter_Returns200WithAllRooms
- getRooms_AvailableFilter_Returns200WithAvailableRooms
- getRoom_ValidId_Returns200
- createRoom_ValidData_Returns201
- updateRoom_ValidData_Returns200
- deleteRoom_ValidId_Returns204
- (+ 10 more tests)

**ReservationControllerTests** (25 tests):
- createReservation_ValidData_Returns201
- createReservation_RoomNotAvailable_Returns409
- getReservations_ValidUser_Returns200
- getReservation_ValidId_Returns200
- updateReservationStatus_ValidStatus_Returns200
- cancelReservation_ValidId_Returns200
- (+ 19 more tests)

**ReportingControllerTests** (20 tests):
- getMonthlyReservationReport_ValidMonth_Returns200
- getRevenueReport_ValidMonth_Returns200
- getOccupancyReport_ValidMonth_Returns200
- getDashboard_ValidMonth_Returns200
- getCurrent_ReturnsCurrentMonth_Returns200
- (+ 15 more tests)

---

## 📊 Test Execution

### Command Reference

**Run All Tests**:
```bash
mvn clean test
```

**Run Specific Test Class**:
```bash
mvn test -Dtest=UserServiceTests
```

**Run Tests with Coverage**:
```bash
mvn clean test jacoco:report
```

**Run Only Unit Tests**:
```bash
mvn test -Dtest=*Tests
```

**Run Only Integration Tests**:
```bash
mvn test -Dtest=*ControllerTests
```

**Run Single Test Method**:
```bash
mvn test -Dtest=UserServiceTests#testRegisterUser_ValidData_Success
```

---

## 🎯 Success Criteria

### Code Coverage
- ✅ Overall: 85%+
- ✅ Repository: 95%+
- ✅ Service: 90%+
- ✅ Controller: 85%+
- ✅ Security: 90%+

### Test Quality
- ✅ All tests follow AAA pattern
- ✅ Proper naming conventions
- ✅ No magic numbers (use constants)
- ✅ Isolated tests (no interdependencies)
- ✅ Deterministic results

### Execution Performance
- ✅ All tests complete in < 30 seconds
- ✅ No flaky tests
- ✅ Parallel execution enabled
- ✅ Memory usage < 500MB

---

## 📝 Test Documentation

Each test class should include:

```java
/**
 * [Service/Repository/Controller] Tests
 * 
 * Tests [specific functionality being tested]
 * 
 * Coverage:
 * - [Feature 1] - [# tests]
 * - [Feature 2] - [# tests]
 * - [Feature 3] - [# tests]
 * 
 * Dependencies:
 * - [Dependency 1]
 * - [Dependency 2]
 * 
 * Test Data:
 * Uses TestDataBuilder for consistent test data creation
 * Uses Mockito for mocking dependencies
 * Uses MockMvc for HTTP testing
 */
@ExtendWith(MockitoExtension.class)
class [ClassName]Tests {
    // test methods
}
```

---

## 🔄 Test-Driven Development (TDD)

### TDD Workflow

1. **Red** - Write failing test
   ```java
   @Test
   void testGetUserById_ValidId_ReturnsUser() {
       Optional<User> result = userService.getUserById(1L);
       assertTrue(result.isPresent());
   }
   ```

2. **Green** - Make test pass (minimal implementation)
   ```java
   public Optional<User> getUserById(Long id) {
       return userRepository.findById(id);
   }
   ```

3. **Refactor** - Improve code while maintaining passing tests
   ```java
   public Optional<User> getUserById(Long id) {
       if (id == null || id <= 0) {
           throw new InvalidIdException("User ID must be positive");
       }
       return userRepository.findById(id);
   }
   ```

---

## 🧩 Test File Template

```java
package com.oceanview.reservation.[module];

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * [Class] Tests
 * 
 * Tests [specific functionality]
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("[Class] Tests")
class [ClassName]Tests {

    @Mock
    private [Dependency1] dependency1;

    @InjectMocks
    private [ClassUnderTest] classUnderTest;

    @BeforeEach
    void setUp() {
        // Initialization if needed
    }

    // ==================== TEST_GROUP ====================

    @Test
    @DisplayName("Should [do something] when [condition]")
    void testMethodName_Scenario_ExpectedResult() {
        // Arrange
        
        // Act
        
        // Assert
    }
}
```

---

## 📋 Checklist for Each Test Class

- [ ] Class follows naming convention: `[ClassName]Tests`
- [ ] Has Javadoc explaining purpose and coverage
- [ ] Uses `@DisplayName` for test methods
- [ ] Tests follow AAA pattern
- [ ] Tests are isolated and independent
- [ ] Uses test data builder for consistent data
- [ ] Mocks dependencies properly
- [ ] Verifies mock interactions with `verify()`
- [ ] Tests both success and failure scenarios
- [ ] Covers edge cases and boundary conditions
- [ ] No hardcoded values (use constants/builders)
- [ ] Clear assertions with helpful messages

---

## 🚀 Implementation Status

### ✅ Completed
- [x] Test Plan Document
- [x] TestDataBuilder utility class
- [x] Test structure and organization
- [x] Naming conventions defined

### ⏳ In Progress
- [ ] Repository layer tests (55 tests)
- [ ] Service layer tests (108 tests)
- [ ] Controller layer tests (99 tests)
- [ ] Security tests (27 tests)
- [ ] Validation tests (34 tests)

### 📋 To Do
- [ ] Code coverage reporting setup
- [ ] CI/CD integration
- [ ] Performance testing
- [ ] Load testing

---

## 📞 Next Steps

1. **Implement Repository Tests**: Run against H2 in-memory database
2. **Implement Service Tests**: Mock repositories with Mockito
3. **Implement Controller Tests**: Test HTTP contracts with MockMvc
4. **Run Full Test Suite**: Verify 85%+ coverage achieved
5. **Generate Coverage Report**: Review coverage gaps
6. **Document Findings**: Update test documentation

---

**Date**: February 17, 2026  
**Status**: 🔵 Implementation Framework Complete  
**Next**: Begin Test Implementation

