# 🚀 QUICK START GUIDE - Ocean View Reservation System

## Getting Started with STEP 10 + STEP 11

This guide will help you start and test the complete Ocean View Reservation System with both the backend (STEP 10) and frontend (STEP 11).

---

## 📋 PREREQUISITES

Before you start, ensure you have:

- ✅ **Java 17+** installed
- ✅ **MySQL 8.0+** running with database created
- ✅ **Maven 3.9+** installed
- ✅ **Modern web browser** (Chrome, Firefox, Safari, Edge)
- ✅ **Text editor** (optional, for modifying configuration)

---

## 🔧 SETUP INSTRUCTIONS

### Step 1: Prepare Database

```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE ocean_view_reservation;
USE ocean_view_reservation;

# Run the database schema
# Copy contents from: /database_schema.sql
# Paste into MySQL
```

### Step 2: Start the Backend (STEP 10)

```bash
# Navigate to project root
cd c:\ocean-view-reservation-system

# Build the project
mvn clean build

# Run the Spring Boot application
mvn spring-boot:run
```

Expected output:
```
Started OceanViewReservationApplication in X.XXX seconds
Server is running on http://localhost:8080
```

### Step 3: Start the Frontend (STEP 11)

**Option A: Using Python**
```bash
# Navigate to project root
cd c:\ocean-view-reservation-system

# Start local server
python -m http.server 8000
```

**Option B: Using Node.js**
```bash
# Install http-server (first time only)
npm install -g http-server

# Start server
http-server
```

**Option C: Direct File Access**
```bash
# Simply open in browser:
file:///c:/ocean-view-reservation-system/frontend/pages/login.html
```

---

## 🌐 ACCESSING THE APPLICATION

### Frontend (User Interface)
```
http://localhost:8000/frontend/pages/login.html
```

### Backend (API)
```
http://localhost:8080/api
```

---

## 📝 TESTING WORKFLOW

### 1. User Registration

**URL**: http://localhost:8000/frontend/pages/login.html

**Steps**:
1. Click "Create an Account" link
2. Fill in details:
   - First Name: John
   - Last Name: Doe
   - Email: john@example.com
   - Phone: (555) 123-4567
   - Password: TestPassword123
3. Click "Create Account"
4. You'll be redirected to login

### 2. User Login

**Steps**:
1. Enter email: john@example.com
2. Enter password: TestPassword123
3. (Optional) Check "Remember me"
4. Click "Sign In"
5. You'll be redirected to dashboard

### 3. Create Reservation

**URL**: After login, click "New Reservation" or go to:
```
http://localhost:8000/frontend/pages/add-reservation.html
```

**Steps**:
1. Select check-in date: Any future date
2. Select check-out date: 3 days after check-in
3. Choose room type: "Ocean View Suite" ($250/night)
4. Number of guests: 2
5. Guest information auto-filled from profile
6. Add special requests: "Late checkout preferred"
7. Review total price (should be $750 for 3 nights)
8. Click "Create Reservation"

### 4. View Reservations

**Steps**:
1. Click "My Reservations" in navigation
2. See your created reservation
3. Try filtering by status
4. Try different sort options
5. Click "View Details" to see full information
6. Click "Cancel" to cancel reservation

### 5. View Billing

**Steps**:
1. Click "Billing" in navigation
2. See billing summary
3. Click "View" on an invoice
4. Click "Print Invoice" to print
5. See professional invoice layout

### 6. Help & Support

**Steps**:
1. Click "Help" in navigation
2. Browse FAQ categories
3. Click on questions to expand answers
4. Try contact form
5. See support contact information

---

## 🔐 AUTHENTICATION TESTING

### Test JWT Token

1. **Login** and check browser console:
   ```javascript
   // Open DevTools (F12)
   // Console tab
   console.log(localStorage.getItem('authToken'));
   ```

2. **Check Token Format**:
   - Token should start with "eyJ" (JWT format)
   - Used as: `Bearer {token}` in API calls

3. **Token Expiration**:
   - Clear localStorage to simulate expiration
   - Page will redirect to login

---

## ✅ API TESTING

### Using Browser Console

```javascript
// Get your token
const token = localStorage.getItem('authToken');

// Test API call
fetch('http://localhost:8080/api/profile', {
    method: 'GET',
    headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
    }
})
.then(r => r.json())
.then(data => console.log(data));
```

### API Endpoints to Test

```
GET  /api/profile              # Get your profile
GET  /api/reservations         # Get all reservations
POST /api/reservations         # Create reservation
PUT  /api/reservations/{id}/cancel  # Cancel reservation
```

---

## 🧪 FORM VALIDATION TESTING

### Test Form Validation

1. **Email Validation**:
   - Try: "notanemail" → Should show error
   - Try: "valid@email.com" → Should pass

2. **Password Validation** (Registration):
   - Less than 8 chars → Error
   - No uppercase → Warning indicator
   - Matches → Valid feedback

3. **Date Validation** (Reservation):
   - Check-out before check-in → Error
   - Past dates → Not allowed
   - Minimum dates → Enforced

4. **Required Fields**:
   - Try submitting without filling → Errors shown

---

## 📱 RESPONSIVE DESIGN TESTING

### Test on Different Sizes

**Desktop (1024px+)**:
```
Open browser at full width
Navigation should be in header
Content should use multiple columns
```

**Tablet (768px - 1024px)**:
```
Resize browser to 800px
Layout should adjust
Navigation should still work
Forms should be readable
```

**Mobile (< 640px)**:
```
Resize browser to 375px
Layout should be single column
Buttons should be full width
Navigation should be accessible
Forms should work on mobile keyboard
```

### Using DevTools
1. Press F12 to open DevTools
2. Click device toggle (top left)
3. Select device (iPhone, iPad, etc.)
4. Test navigation and forms

---

## 🐛 TROUBLESHOOTING

### Backend Not Starting

**Error**: Connection refused on port 8080

**Solution**:
```bash
# Check if port is in use
# Windows
netstat -ano | findstr :8080

# Kill process if needed
taskkill /PID <PID> /F

# Verify MySQL is running
# Windows Services: MySQL80 should be running
```

### Frontend Not Loading

**Error**: Page not found or blank

**Solution**:
- Check URL is correct
- Verify http-server is running
- Clear browser cache (Ctrl+Shift+Del)
- Try different browser
- Check console for errors (F12)

### API Calls Failing

**Error**: 401 Unauthorized or CORS error

**Solution**:
- Check token is valid: `localStorage.getItem('authToken')`
- Verify backend is running: `http://localhost:8080/health`
- Check CORS configuration in backend
- Login again and get new token

### Form Validation Not Working

**Error**: Can submit invalid form

**Solution**:
- Check browser supports HTML5 validation
- Check JavaScript is enabled
- Refresh page
- Try different browser

---

## 📊 VERIFICATION CHECKLIST

### Backend Verification
- [ ] Spring Boot application started
- [ ] No compilation errors
- [ ] MySQL database connected
- [ ] Health endpoint responds: http://localhost:8080/health
- [ ] All 57+ tests pass: `mvn test`

### Frontend Verification
- [ ] Login page loads: http://localhost:8000/frontend/pages/login.html
- [ ] Can register new user
- [ ] Can login successfully
- [ ] Dashboard displays correctly
- [ ] Can create reservation
- [ ] Can view reservations
- [ ] Billing page works
- [ ] Help page displays
- [ ] Navigation works between pages

### Integration Verification
- [ ] Frontend connects to backend API
- [ ] JWT token is stored and used
- [ ] User data displays correctly
- [ ] Reservations can be created
- [ ] Reservations can be cancelled
- [ ] Error messages display properly
- [ ] Forms validate input
- [ ] Responsive design works

---

## 📈 PERFORMANCE TESTING

### Page Load Time
1. Open DevTools (F12)
2. Go to Network tab
3. Reload page
4. Check total load time (should be < 2 seconds)

### API Response Time
1. Open Console (F12)
2. Create reservation
3. Check network requests in Network tab
4. Should complete in < 1 second

---

## 📝 TEST DATA

### Pre-created Users (if available)
```
Email: admin@oceanview.com
Password: AdminPassword123
Role: ADMIN

Email: staff@oceanview.com
Password: StaffPassword123
Role: STAFF

Email: guest@oceanview.com
Password: GuestPassword123
Role: GUEST
```

### Room Types
```
Standard Room: $100/night
Deluxe Room: $150/night
Suite: $200/night
Ocean View Suite: $250/night
```

---

## 🚀 COMMON TASKS

### Create Test Reservation
```javascript
const token = localStorage.getItem('authToken');

fetch('http://localhost:8080/api/reservations', {
    method: 'POST',
    headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
    },
    body: JSON.stringify({
        checkInDate: '2024-12-25',
        checkOutDate: '2024-12-28',
        roomType: 'SUITE',
        numberOfGuests: 2,
        guestFirstName: 'John',
        guestLastName: 'Doe',
        guestEmail: 'john@example.com',
        guestPhone: '5551234567'
    })
})
.then(r => r.json())
.then(data => console.log(data));
```

### Cancel Reservation
```javascript
const reservationId = 1;
const token = localStorage.getItem('authToken');

fetch(`http://localhost:8080/api/reservations/${reservationId}/cancel`, {
    method: 'PUT',
    headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
    }
})
.then(r => r.json())
.then(data => console.log(data));
```

---

## 🎯 NEXT STEPS

After successful testing:

1. **Deploy to Production**
   - Set production API URL
   - Configure HTTPS
   - Setup monitoring

2. **Gather User Feedback**
   - Test with real users
   - Collect feedback
   - Iterate on improvements

3. **Performance Optimization**
   - Minify CSS/JS
   - Optimize images
   - Setup caching

4. **Security Hardening**
   - Enable HTTPS
   - Add security headers
   - Implement rate limiting

---

## 📞 SUPPORT

For issues or questions:

- **Email**: support@oceanview.com
- **Phone**: (555) 123-4567
- **Hours**: 24/7

---

## 📚 ADDITIONAL RESOURCES

- Frontend README: `/frontend/README.md`
- Backend Documentation: `/ARCHITECTURE.md`
- Database Schema: `/database_schema.sql`
- STEP 10 Summary: `/STEP_10_COMPLETION_SUMMARY.md`
- STEP 11 Summary: `/STEP_11_COMPLETION_SUMMARY.md`

---

## ✅ YOU'RE READY!

Everything is set up and ready to go. Follow the testing workflow above and enjoy the Ocean View Reservation System!

**Good luck! 🎉**

---

**Last Updated**: 2024  
**Version**: 1.0.0  
**Status**: Ready for Testing ✅
