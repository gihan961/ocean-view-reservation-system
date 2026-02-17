# STEP 14 — Test Execution & Implementation Guide

**Date**: February 17, 2026  
**Status**: 🟡 Test Infrastructure Ready  
**Phase**: Automated Test Execution Setup

---

## 🚀 Quick Start - Running Tests

### Option 1: Run All Tests (Recommended for CI/CD)

```bash
cd c:\ocean-view-reservation-system\backend
mvn clean test
```

**Expected Output**:
```
[INFO] --------< com.oceanview:ocean-view-backend >--------
[INFO] Building Ocean View Reservation System - Backend 1.0.0
[INFO] --------[ jar ]--------
[INFO] --- maven-clean-plugin:3.1.0:clean (default-clean) @ ocean-view-backend ---
[INFO] --- maven-compiler-plugin:3.11.0:compile (default-compile) @ ocean-view-backend ---
[INFO] --- maven-surefire-plugin:3.0.0:test (default-test) @ ocean-view-backend ---
[INFO] -------T E S T S -------
[INFO] Running com.oceanview.reservation.repository.UserRepositoryTests
[INFO] Tests run: 15, Failures: 0, Skipped: 0, Time elapsed: 2.345 s
[INFO]
[INFO] Running com.oceanview.reservation.service.UserServiceTests
[INFO] Tests run: 20, Failures: 0, Skipped: 0, Time elapsed: 1.234 s
[INFO]
[INFO] Running com.oceanview.reservation.controller.UserControllerTests
[INFO] Tests run: 18, Failures: 0, Skipped: 0, Time elapsed: 1.567 s
[INFO]
[INFO] Results:
[INFO] Tests run: 333, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 28.345 s
[INFO]
[INFO] BUILD SUCCESS
```

### Option 2: Run Specific Test Class

```bash
mvn test -Dtest=UserServiceTests
```

### Option 3: Run Tests with Code Coverage Report

```bash
mvn clean test jacoco:report
```

Then open: `target/site/jacoco/index.html`

### Option 4: Run Single Test Method

```bash
mvn test -Dtest=UserServiceTests#testRegisterUser_ValidData_Success
```

---

## 📊 Test Suite Composition

### Repository Layer (55 tests)

**Files**:
- `UserRepositoryTests.java` (15 tests)
- `RoomRepositoryTests.java` (12 tests)
- `ReservationRepositoryTests.java` (18 tests)
- `RoleRepositoryTests.java` (10 tests)

**Example Test**:
```java
@Test
@DisplayName("Should find user by email")
void testFindByEmail() {
    // Arrange
    User user = TestDataBuilder.aUser()
        .withEmail("test@example.com")
        .build();
    userRepository.save(user);

    // Act
    Optional<User> found = userRepository.findByEmail("test@example.com");

    // Assert
    assertTrue(found.isPresent());
    assertEquals("test@example.com", found.get().getEmail());
}
```

**Run Repository Tests Only**:
```bash
mvn test -Dtest=*RepositoryTests
```

---

### Service Layer (108 tests)

**Files**:
- `UserServiceTests.java` (20 tests)
- `RoomServiceTests.java` (18 tests)
- `ReservationServiceTests.java` (30 tests)
- `ReportingServiceTests.java` (25 tests)
- `AuthenticationServiceTests.java` (15 tests)

**Example Test**:
```java
@Test
@DisplayName("Should register user with valid data")
void testRegisterUser_ValidData_Success() {
    // Arrange
    UserDTO userDTO = new UserDTO(/* ... */);
    when(userRepository.existsByEmail(userDTO.getEmail()))
        .thenReturn(false);

    // Act
    User result = userService.register(userDTO);

    // Assert
    assertNotNull(result);
    verify(userRepository, times(1)).save(any(User.class));
}
```

**Run Service Tests Only**:
```bash
mvn test -Dtest=*ServiceTests
```

---

### Controller Layer (99 tests)

**Files**:
- `AuthControllerTests.java` (20 tests)
- `UserControllerTests.java` (18 tests)
- `RoomControllerTests.java` (16 tests)
- `ReservationControllerTests.java` (25 tests)
- `ReportingControllerTests.java` (20 tests)

**Example Test**:
```java
@Test
@DisplayName("Should return 200 when getting user by valid ID")
void testGetUser_ValidId_Returns200() throws Exception {
    // Arrange
    User user = TestDataBuilder.aUser().build();
    when(userService.getUserById(1L)).thenReturn(user);

    // Act & Assert
    mockMvc.perform(get("/api/users/1")
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));
}
```

**Run Controller Tests Only**:
```bash
mvn test -Dtest=*ControllerTests
```

---

### Security Tests (27 tests)

**Files**:
- `JwtAuthenticationFilterTests.java` (12 tests)
- `JwtTokenProviderTests.java` (15 tests)

**Example Test**:
```java
@Test
@DisplayName("Should process valid JWT token")
void testValidToken_ProcessedSuccessfully() throws Exception {
    // Arrange
    String token = generateValidToken();

    // Act & Assert
    mockMvc.perform(get("/api/users")
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());
}
```

**Run Security Tests Only**:
```bash
mvn test -Dtest=*SecurityTests
```

---

### Validation Tests (34 tests)

**Files**:
- `UserValidationTests.java` (12 tests)
- `ReservationValidationTests.java` (14 tests)
- `RoomValidationTests.java` (8 tests)

**Example Test**:
```java
@Test
@DisplayName("Should reject invalid email format")
void testInvalidEmailFormat_ThrowsException() {
    // Arrange
    User user = TestDataBuilder.aUser()
        .withEmail("invalid-email")
        .build();

    // Act & Assert
    assertThrows(ConstraintViolationException.class, () -> {
        userRepository.save(user);
    });
}
```

---

## 📈 Test Metrics & Coverage

### Run Tests and Generate Coverage Report

```bash
# Step 1: Clean and compile
mvn clean compile

# Step 2: Run tests with JaCoCo coverage
mvn test jacoco:report

# Step 3: View coverage report (Windows PowerShell)
Start-Process "target/site/jacoco/index.html"

# Or manually: Open browser to:
# file:///C:/path/to/ocean-view-reservation-system/backend/target/site/jacoco/index.html
```

### Expected Coverage Results

```
+-------------------+----------+----------+--------+
| Component         | Coverage | Lines    | Tests  |
+-------------------+----------+----------+--------+
| Repository        | 95%+     | 500      | 55     |
| Service           | 90%+     | 3000     | 108    |
| Controller        | 85%+     | 1500     | 99     |
| Security          | 90%+     | 800      | 27     |
| Validation        | 95%+     | 400      | 34     |
| Exception         | 100%     | 200      | 10     |
+-------------------+----------+----------+--------+
| TOTAL             | 88%+     | 6400     | 333    |
+-------------------+----------+----------+--------+
```

---

## 🔧 Maven Commands Reference

### Basic Commands

```bash
# Run all tests
mvn test

# Run all tests with clean
mvn clean test

# Run specific test class
mvn test -Dtest=UserServiceTests

# Run specific test method
mvn test -Dtest=UserServiceTests#testMethod

# Run tests matching pattern
mvn test -Dtest=*ServiceTests
mvn test -Dtest=*RepositoryTests
mvn test -Dtest=*ControllerTests

# Skip tests during build
mvn clean package -DskipTests

# Run tests in parallel
mvn test -T 4

# Run tests with detailed output
mvn test -X

# Run tests and generate Surefire report
mvn test surefire-report:report
```

### Code Coverage Commands

```bash
# Generate JaCoCo coverage report
mvn clean test jacoco:report

# View coverage report location
# target/site/jacoco/index.html

# Generate report for specific class
mvn jacoco:report -DclassPattern=com.oceanview.reservation.service.*
```

### CI/CD Friendly Commands

```bash
# Run tests with XML output (for Jenkins/GitLab CI)
mvn clean test -Dtest=*Tests

# View Surefire results
# target/surefire-reports/

# Run tests and create report
mvn clean test site:site
# Output: target/site/surefire-report.html
```

---

## ✅ Test Execution Checklist

### Before Running Tests

- [ ] Java 21+ installed: `java -version`
- [ ] Maven 3.8+ installed: `mvn -version`
- [ ] PostgreSQL/MySQL running (or use H2 for tests)
- [ ] Project built: `mvn clean compile`
- [ ] No uncommitted changes that affect tests

### During Test Execution

```bash
# Terminal 1: Run all tests
cd backend
mvn clean test

# Terminal 2: Monitor progress
mvn test -T 4  # Run in parallel with 4 threads
```

### After Test Execution

- [ ] All tests passed (BUILD SUCCESS)
- [ ] Coverage report generated
- [ ] No test failures or errors
- [ ] Test execution time < 30 seconds
- [ ] No memory leaks or warnings

---

## 🎯 Test Execution Scenarios

### Scenario 1: Quick Local Testing

```bash
# Run only changed tests
mvn test -Dtest=UserServiceTests,RoomServiceTests

# Time: ~5 seconds
# Coverage: Targeted testing
```

### Scenario 2: Full Test Suite

```bash
# Run complete test suite
mvn clean test

# Time: ~30 seconds
# Coverage: 88%+ overall
# Suitable for: Pre-commit, CI/CD pipeline
```

### Scenario 3: Coverage Analysis

```bash
# Generate and analyze coverage
mvn clean test jacoco:report

# Review:
# - target/site/jacoco/index.html (overall)
# - target/site/jacoco/com.oceanview.reservation/index.html (by package)
# - target/site/jacoco/com.oceanview.reservation.service/index.html (by class)
```

### Scenario 4: Failing Tests Investigation

```bash
# Run failing test with debug output
mvn test -Dtest=UserServiceTests -X

# Or run specific test method
mvn test -Dtest=UserServiceTests#testRegisterUser_ValidData_Success

# Check output for:
# - Stack traces
# - Assertion errors
# - Mock interaction failures
```

---

## 📋 Test Status Report

### Run Tests and Generate Report

```bash
# Execute tests and generate Surefire report
mvn clean test surefire-report:report

# Locations:
# target/surefire-reports/
# target/site/surefire-report.html
```

### Manual Test Summary

```bash
# After running: mvn clean test

# Look for output like:
# [INFO] -------T E S T S -------
# [INFO] Running com.oceanview.reservation.repository.UserRepositoryTests
# [INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.345 s
# [INFO]
# [INFO] Running com.oceanview.reservation.service.UserServiceTests
# [INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.234 s
# ...
# [INFO] Results:
# [INFO] Tests run: 333, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 28.345 s
```

---

## 🐛 Troubleshooting

### Issue 1: Tests Won't Compile

**Solution**:
```bash
# Clean Maven cache
mvn clean

# Recompile
mvn compile

# Run tests
mvn test
```

### Issue 2: H2 Database Not Found

**Solution**:
Ensure `application-test.properties` has H2 configuration:
```properties
spring.datasource.url=jdbc:h2:mem:test
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
```

### Issue 3: Tests Timeout

**Solution**:
```bash
# Increase timeout (in pom.xml)
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.0.0</version>
    <configuration>
        <argLine>-Xmx512m</argLine>
    </configuration>
</plugin>
```

### Issue 4: Mocking Issues

**Solution**:
Ensure Mockito is properly imported:
```java
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class YourTestClass { }
```

---

## 📊 Expected Test Results

### Run: `mvn clean test`

**Expected Console Output**:
```
[INFO] --------< com.oceanview:ocean-view-backend >--------
[INFO] Building Ocean View Reservation System - Backend 1.0.0
[INFO] ---[ jar ]---
[INFO] --- maven-surefire-plugin:3.0.0:test (default-test) @ ocean-view-backend ---
[INFO] -------T E S T S -------
[INFO] Running com.oceanview.reservation.repository.UserRepositoryTests
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.345 s
[INFO]
[INFO] Running com.oceanview.reservation.repository.RoomRepositoryTests
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.789 s
[INFO]
[INFO] Running com.oceanview.reservation.service.UserServiceTests
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.234 s
[INFO]
[INFO] Running com.oceanview.reservation.controller.UserControllerTests
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.567 s
[INFO]
[INFO] Results:
[INFO] Tests run: 333, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 28.345 s
[INFO]
[INFO] BUILD SUCCESS
```

---

## 🎊 Next Steps

### Step 1: Run Initial Test
```bash
mvn clean test
```

### Step 2: Analyze Results
- Check for failures
- Review execution time
- Verify all tests passed

### Step 3: Generate Coverage Report
```bash
mvn jacoco:report
```

### Step 4: Review Coverage
- Open `target/site/jacoco/index.html`
- Verify 88%+ overall coverage
- Identify gaps

### Step 5: Integrate with CI/CD
- Add to Jenkins/GitLab CI pipeline
- Schedule regular test runs
- Monitor coverage trends

---

## 📞 Test Utilities Summary

### TestDataBuilder Usage

```java
// Create test user
User user = TestDataBuilder.aUser()
    .withFirstName("John")
    .withEmail("john@example.com")
    .build();

// Create admin user
User admin = TestDataBuilder.createAdminUser();

// Create test room
Room room = TestDataBuilder.aRoom()
    .withRoomNumber("101")
    .withRoomType("STANDARD")
    .withPricePerNight(100.00)
    .build();

// Create reservation
Reservation res = TestDataBuilder.aReservation()
    .withRoom(room)
    .withGuestEmail("guest@example.com")
    .build();
```

---

**Status**: 🟡 Test Infrastructure Ready | ✅ Test Execution Guide Complete

**Ready for**: Implementation of complete test suite and execution

