# 🔗 STEP 12 - API INTEGRATION GUIDE

## Complete Frontend-Backend Integration with Fetch API

**Date**: February 16, 2026  
**Status**: 🟢 Ready for Implementation  
**Scope**: Connect all frontend forms to Spring Boot REST APIs with proper error handling and token management

---

## 📋 TABLE OF CONTENTS

1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Core Utilities](#core-utilities)
4. [Implementation Patterns](#implementation-patterns)
5. [Error Handling](#error-handling)
6. [Authentication Flow](#authentication-flow)
7. [Integration Checklist](#integration-checklist)
8. [Troubleshooting](#troubleshooting)

---

## 🎯 OVERVIEW

STEP 12 bridges the gap between frontend UI and backend REST APIs. This step focuses on:

- **Centralized API Communication**: Single point for all HTTP requests
- **Token Management**: JWT storage, injection, and expiration handling
- **Error Handling**: Graceful error recovery with user feedback
- **Authentication State**: Session persistence and auto-logout
- **User Feedback**: Consistent alerts, confirmations, and loading indicators

### Key Objectives
✅ Connect HTML forms to REST endpoints using fetch()  
✅ Implement JWT token lifecycle management  
✅ Handle success and error responses consistently  
✅ Maintain session across page reloads  
✅ Auto-logout on token expiration (401)  
✅ Provide clear user feedback for all operations  

---

## 🏗️ ARCHITECTURE

### 3-Tier Communication Stack

```
┌─────────────────────────────────────────────────────────────┐
│                    HTML Pages / UI Layer                    │
│                                                             │
│  login.html, register.html, dashboard.html, etc.          │
│  (User interaction, form validation, displays)            │
└──────────────────────────┬──────────────────────────────────┘
                           │ Uses
                           ↓
┌─────────────────────────────────────────────────────────────┐
│                  Utility Layer (Frontend)                   │
│                                                             │
│  ┌──────────────────┐  ┌──────────────────┐               │
│  │  ApiClient       │  │  AuthManager     │               │
│  │  (HTTP requests) │  │  (Auth state)    │               │
│  └──────────────────┘  └──────────────────┘               │
│                                                             │
│  ┌──────────────────┐  ┌──────────────────┐               │
│  │  UIManager       │  │  ApiError        │               │
│  │  (Feedback)      │  │  (Error info)    │               │
│  └──────────────────┘  └──────────────────┘               │
└──────────────────────────┬──────────────────────────────────┘
                           │ HTTP/JSON
                           │ Bearer Token Auth
                           ↓
┌─────────────────────────────────────────────────────────────┐
│              Spring Boot REST API (Backend)                  │
│                                                             │
│  /api/auth/login          → AuthenticationController       │
│  /api/auth/register       → AuthenticationController       │
│  /api/profile             → ProfileController             │
│  /api/reservations        → ReservationController         │
│  /api/rooms               → RoomController                │
└─────────────────────────────────────────────────────────────┘
```

---

## 📦 CORE UTILITIES

### 1. ApiClient (`frontend/js/api-client.js`)

**Purpose**: Centralized HTTP communication with automatic token injection

**Key Features**:
- Single base URL configuration
- Automatic JWT header injection
- Built-in timeout handling
- Comprehensive error handling
- Request/response logging
- Token storage management

**Usage**:
```javascript
// GET request
const profile = await apiClient.get('/profile');

// POST request
const response = await apiClient.post('/auth/login', {
    email: 'user@example.com',
    password: 'password123'
});

// PUT request (with ID)
const updated = await apiClient.put('/reservations/123', {
    status: 'cancelled'
});

// DELETE request
await apiClient.delete('/reservations/123');

// Handle errors
try {
    const data = await apiClient.get('/reservations');
} catch (error) {
    if (error.isAuthError()) {
        // Handle 401 Unauthorized
    } else if (error.isNetworkError()) {
        // Handle network issues
    }
}
```

### 2. AuthenticationManager (`frontend/js/auth-manager.js`)

**Purpose**: Manage user authentication state and session

**Key Features**:
- User login/logout
- Token lifecycle management
- Session persistence (localStorage/sessionStorage)
- Role-based access control
- Auth state listeners
- Auto-redirect on auth failure

**Usage**:
```javascript
// Login
const user = await authManager.login('user@example.com', 'password', true);
// true = Remember Me (persistent)

// Register
const newUser = await authManager.register({
    email: 'new@example.com',
    password: 'SecurePass123',
    firstName: 'John',
    lastName: 'Doe',
    phone: '(555) 123-4567'
});

// Check authentication
if (authManager.isAuthenticated()) {
    console.log('User is logged in');
}

// Get current user
const user = authManager.getCurrentUser();
console.log('Welcome,', user.firstName);

// Check role
if (authManager.hasRole('ADMIN')) {
    // Show admin features
}

// Logout
authManager.logout();

// Require authentication on page load
authManager.requireAuth('login.html');

// Listen for auth changes
authManager.onAuthChange((user) => {
    if (user) {
        console.log('User logged in:', user.email);
    } else {
        console.log('User logged out');
    }
});
```

### 3. UIManager (`frontend/js/ui-manager.js`)

**Purpose**: Consistent user feedback and UI interactions

**Key Features**:
- Alert/notification display
- Success/error/warning/info messages
- Loading indicators
- Confirmation dialogs
- Form validation feedback
- Data formatting utilities

**Usage**:
```javascript
// Initialize with alert container
ui.init('alertContainer');

// Show alerts
ui.success('Profile updated successfully!');
ui.error('Failed to create reservation');
ui.warning('Your session will expire soon');
ui.info('Loading reservation details...');

// Show loading spinner
const loader = ui.showLoader('Processing...');
// ... do something ...
ui.hideLoader(loader);

// Show confirmation dialog
const confirmed = await ui.showConfirmation(
    'Are you sure you want to cancel this reservation?',
    'Cancel Reservation',
    () => { /* on confirm */ },
    () => { /* on cancel */ }
);

// Form validation
ui.showFieldError('emailInput', 'Please enter a valid email');
ui.clearFieldError('emailInput');

// Format helpers
ui.formatCurrency(99.99);           // "$99.99"
ui.formatDate('2024-02-16');         // "February 16, 2024"
ui.formatDateTime('2024-02-16T10:30:00'); // "Feb 16, 2024 10:30 AM"
```

---

## 🔄 IMPLEMENTATION PATTERNS

### Pattern 1: Login Form Integration

**File**: `frontend/pages/login.html`

```html
<form id="loginForm">
    <input type="email" id="email" required>
    <input type="password" id="password" required>
    <input type="checkbox" id="rememberMe">
    <button type="submit">Login</button>
</form>

<script src="../js/api-client.js"></script>
<script src="../js/auth-manager.js"></script>
<script src="../js/ui-manager.js"></script>

<script>
    document.addEventListener('DOMContentLoaded', () => {
        // Initialize UI manager
        ui.init('alertContainer');

        // Handle form submission
        document.getElementById('loginForm').addEventListener('submit', async (e) => {
            e.preventDefault();

            const email = document.getElementById('email').value;
            const password = document.getElementById('password').value;
            const rememberMe = document.getElementById('rememberMe').checked;

            try {
                // Disable form during request
                ui.setFormDisabled(e.target, true);

                // Attempt login
                const user = await authManager.login(email, password, rememberMe);

                // Show success
                ui.success(`Welcome back, ${user.firstName}!`);

                // Redirect to dashboard
                setTimeout(() => {
                    window.location.href = 'dashboard.html';
                }, 1000);

            } catch (error) {
                // Show error
                ui.handleError(error);

            } finally {
                // Re-enable form
                ui.setFormDisabled(e.target, false);
            }
        });
    });
</script>
```

### Pattern 2: Protected Page (Requires Authentication)

**File**: `frontend/pages/dashboard.html`

```html
<script src="../js/api-client.js"></script>
<script src="../js/auth-manager.js"></script>
<script src="../js/ui-manager.js"></script>

<script>
    document.addEventListener('DOMContentLoaded', async () => {
        // Initialize
        ui.init('alertContainer');

        // Require authentication
        if (!authManager.requireAuth('login.html')) {
            return; // Not authenticated, will redirect
        }

        // Display user name
        document.getElementById('userName').textContent = 
            authManager.getDisplayName();

        // Load dashboard data
        try {
            // Show loading
            const loader = ui.showLoader('Loading dashboard...');

            // Fetch reservations
            const reservations = await apiClient.get('/reservations');

            // Hide loading
            ui.hideLoader(loader);

            // Display data
            displayReservations(reservations);

        } catch (error) {
            ui.handleError(error);
        }

        // Handle logout
        document.getElementById('logoutBtn').addEventListener('click', () => {
            authManager.logout();
            window.location.href = 'login.html';
        });
    });

    function displayReservations(reservations) {
        // ... render reservations ...
    }
</script>
```

### Pattern 3: Form Submission with API Call

**File**: `frontend/pages/add-reservation.html`

```html
<form id="reservationForm">
    <input type="date" id="checkIn" required>
    <input type="date" id="checkOut" required>
    <select id="roomType" required>
        <option value="STANDARD">Standard Room ($100/night)</option>
        <option value="DELUXE">Deluxe Room ($150/night)</option>
    </select>
    <textarea id="specialRequests"></textarea>
    <button type="submit">Create Reservation</button>
</form>

<script>
    document.addEventListener('DOMContentLoaded', () => {
        ui.init('alertContainer');

        // Require auth
        authManager.requireAuth('login.html');

        // Handle form submission
        document.getElementById('reservationForm').addEventListener('submit', async (e) => {
            e.preventDefault();

            try {
                // Collect form data
                const formData = {
                    checkInDate: document.getElementById('checkIn').value,
                    checkOutDate: document.getElementById('checkOut').value,
                    roomType: document.getElementById('roomType').value,
                    specialRequests: document.getElementById('specialRequests').value
                };

                // Validate
                if (!validateReservationForm(formData)) {
                    return;
                }

                // Disable form
                ui.setFormDisabled(e.target, true);

                // Create reservation
                const response = await apiClient.post('/reservations', formData);

                // Show success
                ui.success('Reservation created successfully!');

                // Redirect
                setTimeout(() => {
                    window.location.href = 'view-reservation.html';
                }, 2000);

            } catch (error) {
                ui.handleError(error);

            } finally {
                ui.setFormDisabled(e.target, false);
            }
        });
    });

    function validateReservationForm(data) {
        const checkIn = new Date(data.checkInDate);
        const checkOut = new Date(data.checkOutDate);

        if (checkOut <= checkIn) {
            ui.error('Check-out date must be after check-in date');
            return false;
        }

        if (checkIn < new Date()) {
            ui.error('Check-in date cannot be in the past');
            return false;
        }

        return true;
    }
</script>
```

### Pattern 4: Data List with Filtering

**File**: `frontend/pages/view-reservation.html`

```html
<div id="filterSection">
    <select id="statusFilter">
        <option value="">All Statuses</option>
        <option value="CONFIRMED">Confirmed</option>
        <option value="PENDING">Pending</option>
    </select>
</div>

<div id="reservationList"></div>

<script>
    let allReservations = [];

    document.addEventListener('DOMContentLoaded', async () => {
        ui.init('alertContainer');
        authManager.requireAuth('login.html');

        // Load reservations
        await loadReservations();

        // Handle filter change
        document.getElementById('statusFilter').addEventListener('change', filterReservations);

        // Handle reservation actions
        document.addEventListener('click', handleActions);
    });

    async function loadReservations() {
        try {
            const loader = ui.showLoader('Loading reservations...');

            allReservations = await apiClient.get('/reservations');

            ui.hideLoader(loader);
            displayReservations(allReservations);

        } catch (error) {
            ui.handleError(error);
        }
    }

    function filterReservations() {
        const status = document.getElementById('statusFilter').value;

        const filtered = status 
            ? allReservations.filter(r => r.status === status)
            : allReservations;

        displayReservations(filtered);
    }

    async function handleActions(e) {
        // Handle cancel button click
        if (e.target.dataset.action === 'cancel') {
            const reservationId = e.target.dataset.id;
            await cancelReservation(reservationId);
        }
    }

    async function cancelReservation(id) {
        const confirmed = await ui.showConfirmation(
            'Are you sure you want to cancel this reservation?',
            'Cancel Reservation'
        );

        if (!confirmed) return;

        try {
            const loader = ui.showLoader('Cancelling reservation...');

            await apiClient.put(`/reservations/${id}/cancel`, {});

            ui.hideLoader(loader);
            ui.success('Reservation cancelled successfully');

            // Reload list
            await loadReservations();

        } catch (error) {
            ui.handleError(error);
        }
    }

    function displayReservations(reservations) {
        const container = document.getElementById('reservationList');

        if (reservations.length === 0) {
            container.innerHTML = '<p>No reservations found</p>';
            return;
        }

        container.innerHTML = reservations.map(r => `
            <div class="reservation-card">
                <h3>Reservation #${r.id}</h3>
                <p>Check-in: ${ui.formatDate(r.checkInDate)}</p>
                <p>Check-out: ${ui.formatDate(r.checkOutDate)}</p>
                <p>Status: <span class="status-${r.status}">${r.status}</span></p>
                <p>Total: ${ui.formatCurrency(r.totalPrice)}</p>
                <button data-action="cancel" data-id="${r.id}">
                    Cancel
                </button>
            </div>
        `).join('');
    }
</script>
```

---

## ⚠️ ERROR HANDLING

### Error Types and Responses

#### 1. Network Errors
```javascript
// Automatic timeout (10 seconds)
// User-friendly message: "Request timeout. Please check..."
// Code: 'TIMEOUT'

// No internet connection
// User-friendly message: "No internet connection..."
// Code: 'NO_CONNECTION'
```

#### 2. Authentication Errors (401)
```javascript
try {
    await apiClient.get('/reservations');
} catch (error) {
    if (error.isAuthError()) {
        // Token expired or invalid
        // Automatically clears token and redirects to login
        // Code: 'SESSION_EXPIRED'
    }
}
```

#### 3. Validation Errors (400)
```javascript
// Invalid form data
// Server returns: { "message": "Email already exists", "code": "EMAIL_EXISTS" }
// User-friendly display in form

try {
    await authManager.register(userData);
} catch (error) {
    if (error.status === 400) {
        ui.error(error.message);
    }
}
```

#### 4. Authorization Errors (403)
```javascript
// User doesn't have required role
// Message: "You don't have permission to perform this action"

if (error.isAuthorizationError()) {
    ui.error('You do not have permission to perform this action');
}
```

#### 5. Not Found Errors (404)
```javascript
// Resource doesn't exist
// Message: "Reservation not found"

if (error.isNotFoundError()) {
    ui.error(error.message);
}
```

### Error Handling Best Practices

```javascript
async function safeApiCall(apiFunction, operationName = 'Operation') {
    try {
        const loader = ui.showLoader(`${operationName}...`);

        const result = await apiFunction();

        ui.hideLoader(loader);
        return result;

    } catch (error) {
        // Handle specific errors
        if (error.isNetworkError()) {
            ui.error(error.message, 0); // Persistent
        } else if (error.isAuthError()) {
            ui.error('Your session has expired. Please login again.', 0);
        } else if (error.isValidationError()) {
            ui.error(error.message);
        } else {
            ui.error(`${operationName} failed: ${error.message}`);
        }

        console.error(`${operationName} error:`, error);
        throw error;
    }
}

// Usage
try {
    await safeApiCall(
        () => apiClient.post('/reservations', formData),
        'Creating reservation'
    );
} catch (error) {
    // Already handled by safeApiCall
}
```

---

## 🔐 AUTHENTICATION FLOW

### Complete Authentication Lifecycle

```
1. User visits login.html
   ↓
2. User enters email/password, optionally checks "Remember Me"
   ↓
3. Form submitted → authManager.login()
   ↓
4. ApiClient POSTs to /api/auth/login
   ↓
5. Backend validates credentials, returns JWT token
   ↓
6. Token stored in:
   - localStorage (if Remember Me checked)
   - sessionStorage (temporary session)
   ↓
7. User object stored with token
   ↓
8. Redirect to dashboard.html
   ↓
9. Dashboard checks authManager.isAuthenticated()
   ↓
10. Loads protected data using token in Authorization header
    ↓
11. Token automatically injected in all API requests
    ↓
12. If 401 received → Token expired
    - Clear token and user data
    - Redirect to login
    ↓
13. User clicks logout
    - Clear token and user data
    - Redirect to login

Session Persistence (Remember Me):
└─ localStorage preserves token across browser restarts
└─ sessionStorage clears on browser close
```

### Token Management Details

**Token Storage Strategies**:

| Strategy | Storage | Persistence | Security | Use Case |
|----------|---------|-------------|----------|----------|
| Remember Me | localStorage | Across restarts | ⚠️ Moderate | Desktop apps |
| Session | sessionStorage | Only this session | ✅ Better | Shared computers |
| Memory | Variable | Single session | ✅ Best | Development |

**Best Practices**:
- Use localStorage with "Remember Me" checkbox
- Use sessionStorage for default (more secure)
- Clear tokens on logout
- Verify token on page load
- Refresh token before expiry (optional)

---

## ✅ INTEGRATION CHECKLIST

### Phase 1: Setup & Configuration

- [ ] Include utility scripts in all pages:
  ```html
  <script src="../js/api-client.js"></script>
  <script src="../js/auth-manager.js"></script>
  <script src="../js/ui-manager.js"></script>
  ```

- [ ] Initialize UIManager on page load:
  ```javascript
  document.addEventListener('DOMContentLoaded', () => {
      ui.init('alertContainer');
  });
  ```

- [ ] Verify API base URL matches backend:
  ```javascript
  // In api-client.js:
  this.baseURL = 'http://localhost:8080/api';
  ```

### Phase 2: Authentication Pages

- [ ] **login.html**:
  - [ ] Form submission calls authManager.login()
  - [ ] Remember Me checkbox functional
  - [ ] Error alerts display
  - [ ] Redirect to dashboard on success
  - [ ] Links to register page

- [ ] **register.html**:
  - [ ] Form submission calls authManager.register()
  - [ ] Password validation works
  - [ ] Email uniqueness checked by backend
  - [ ] Auto-login after registration
  - [ ] Links to login page

### Phase 3: Protected Pages

- [ ] **dashboard.html**:
  - [ ] Checks authManager.requireAuth()
  - [ ] Displays user name from authManager
  - [ ] Loads reservations via apiClient.get()
  - [ ] Handles logout button
  - [ ] Shows error alerts for failed requests

- [ ] **add-reservation.html**:
  - [ ] Checks authManager.requireAuth()
  - [ ] Form submission creates reservation
  - [ ] Real-time price calculation
  - [ ] Form validation before submit
  - [ ] Success redirect to view-reservation

- [ ] **view-reservation.html**:
  - [ ] Checks authManager.requireAuth()
  - [ ] Loads user's reservations
  - [ ] Filtering works
  - [ ] Cancel action shows confirmation
  - [ ] Cancellation updates API

- [ ] **bill.html**:
  - [ ] Checks authManager.requireAuth()
  - [ ] Loads billing data
  - [ ] Displays invoice details
  - [ ] Print functionality works

- [ ] **help.html**:
  - [ ] Contact form submits data
  - [ ] Success/error feedback shown
  - [ ] FAQ is expandable

### Phase 4: Testing

- [ ] **Authentication Flow**:
  - [ ] Register new user
  - [ ] Login with email/password
  - [ ] Remember Me persists token
  - [ ] Logout clears token
  - [ ] Token auto-injects in requests

- [ ] **Error Handling**:
  - [ ] 401 Unauthorized triggers redirect
  - [ ] 400 Validation errors show in form
  - [ ] 404 Not Found shows error
  - [ ] Network errors display message
  - [ ] Timeout shows appropriate message

- [ ] **Data Operations**:
  - [ ] Create reservation works
  - [ ] View reservations loads data
  - [ ] Cancel reservation works
  - [ ] Filter/sort works

### Phase 5: Optimization

- [ ] [ ] Add request debouncing for search
- [ ] [ ] Implement request caching
- [ ] [ ] Add offline indicators
- [ ] [ ] Optimize API calls (avoid N+1)

---

## 🔧 TROUBLESHOOTING

### Common Issues and Solutions

#### 1. "401 Unauthorized" on all requests

**Problem**: Token not being sent in Authorization header

**Solutions**:
```javascript
// Check token storage
console.log('Token:', apiClient.getToken());

// Verify header format
console.log('Headers:', apiClient.buildHeaders());

// Expected: { "Authorization": "Bearer eyJhbGc..." }
```

#### 2. Token not persisting after browser restart

**Problem**: Token stored in sessionStorage instead of localStorage

**Solution**:
```javascript
// For Remember Me:
await authManager.login(email, password, true); // true = remember

// For temporary session:
await authManager.login(email, password, false); // false = session only
```

#### 3. CORS errors

**Problem**: Cross-Origin Resource Sharing blocked

**Solution**:
- Verify backend CORS is enabled
- Check frontend URL is in allowed origins
- Backend already configured for localhost:8080

```java
// In SecurityConfig.java:
@CrossOrigin(origins = "http://localhost:8000", maxAge = 3600)
```

#### 4. Silent failures (no error message)

**Problem**: API error not caught or displayed

**Solution**:
```javascript
try {
    const data = await apiClient.get('/endpoint');
} catch (error) {
    console.error('Full error:', error);
    ui.handleError(error); // Always call this
}
```

#### 5. Form keeps loading after error

**Problem**: UI form not re-enabled after error

**Solution**:
```javascript
try {
    ui.setFormDisabled(form, true);
    // ... API call ...
} catch (error) {
    ui.handleError(error);
} finally {
    ui.setFormDisabled(form, false); // Always re-enable
}
```

#### 6. Localhost:8080 connection refused

**Problem**: Backend not running

**Solution**:
```bash
# Start backend
cd ocean-view-reservation-system
mvn spring-boot:run

# Backend should be running on http://localhost:8080
# Frontend should be running on http://localhost:8000
```

#### 7. localStorage blocked in private browsing

**Problem**: localStorage unavailable in private/incognito mode

**Solution**:
```javascript
// ApiClient handles this gracefully
// Falls back to sessionStorage automatically
// No code changes needed
```

---

## 📚 API ENDPOINT REFERENCE

### Authentication Endpoints

| Endpoint | Method | Auth | Request | Response | Status |
|----------|--------|------|---------|----------|--------|
| `/auth/login` | POST | ❌ | `{email, password}` | `{token, userId, email, firstName, lastName, role}` | 200 |
| `/auth/register` | POST | ❌ | `{email, password, firstName, lastName, phone}` | `{token, userId, ...}` | 201 |

### User Endpoints

| Endpoint | Method | Auth | Request | Response | Status |
|----------|--------|------|---------|----------|--------|
| `/profile` | GET | ✅ | - | `{id, email, firstName, lastName, role, ...}` | 200 |
| `/profile` | PUT | ✅ | `{firstName, lastName, phone, ...}` | `{...updated user...}` | 200 |

### Reservation Endpoints

| Endpoint | Method | Auth | Request | Response | Status |
|----------|--------|------|---------|----------|--------|
| `/reservations` | GET | ✅ | - | `[{id, checkInDate, checkOutDate, status, totalPrice, ...}]` | 200 |
| `/reservations` | POST | ✅ | `{checkInDate, checkOutDate, roomType, ...}` | `{id, number, status, totalPrice, ...}` | 201 |
| `/reservations/{id}` | GET | ✅ | - | `{id, checkInDate, ...}` | 200 |
| `/reservations/{id}` | PUT | ✅ | `{status, ...}` | `{id, ...updated...}` | 200 |
| `/reservations/{id}/cancel` | PUT | ✅ | - | `{id, status: 'CANCELLED', ...}` | 200 |
| `/reservations/{id}` | DELETE | ✅ | - | - | 204 |

---

## 🚀 NEXT STEPS

After implementing STEP 12:

1. **STEP 13** - Frontend Testing
   - Integration tests for all pages
   - Error scenario testing
   - Cross-browser testing

2. **STEP 14** - Performance Optimization
   - Request caching
   - Lazy loading
   - Pagination

3. **STEP 15** - Production Deployment
   - Environment configuration
   - Security hardening
   - Deployment documentation

---

## 📞 SUPPORT

**For Issues**:
1. Check browser console (F12)
2. Enable debug logging in ApiClient
3. Verify backend is running
4. Check network requests in DevTools Network tab
5. Review error details in alerts

**Debug Logging**:
```javascript
// In api-client.js:
apiClient.debug = true; // Enable logging

// Check console output for all API calls
```

---

**STEP 12 - API Integration Ready for Implementation** ✅
