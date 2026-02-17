# STEP 12 - IMPLEMENTATION EXAMPLES

Complete code examples for integrating all frontend pages with the STEP 12 utilities.

---

## Example 1: Login Page (Complete Implementation)

**File**: `frontend/pages/login.html` - ✅ UPDATED

Key features:
- Uses ApiClient for HTTP requests
- Uses AuthManager for authentication state
- Uses UIManager for feedback
- Token persistence with Remember Me
- Auto-redirect if already authenticated
- Real-time field validation

---

## Example 2: Register Page Implementation

**File**: `frontend/pages/register.html`

```html
<!-- Add utility scripts in <head> -->
<script src="../js/api-client.js"></script>
<script src="../js/auth-manager.js"></script>
<script src="../js/ui-manager.js"></script>

<script>
    document.addEventListener('DOMContentLoaded', async () => {
        // Initialize UI
        ui.init('alertContainer');
        
        // Redirect if already authenticated
        if (authManager.isAuthenticated()) {
            window.location.href = 'dashboard.html';
            return;
        }
        
        // Get form elements
        const registerForm = document.getElementById('registerForm');
        const passwordInput = document.getElementById('password');
        const confirmPasswordInput = document.getElementById('confirmPassword');
        const registerBtn = document.getElementById('registerBtn');
        
        /**
         * Password strength validation
         */
        passwordInput.addEventListener('input', () => {
            const password = passwordInput.value;
            
            // Check requirements
            updateRequirement('req-length', password.length >= 8);
            updateRequirement('req-uppercase', /[A-Z]/.test(password));
            updateRequirement('req-lowercase', /[a-z]/.test(password));
            updateRequirement('req-number', /[0-9]/.test(password));
        });
        
        /**
         * Password match validation
         */
        confirmPasswordInput.addEventListener('input', validatePasswordMatch);
        
        function validatePasswordMatch() {
            if (passwordInput.value !== confirmPasswordInput.value) {
                confirmPasswordInput.classList.add('is-invalid');
                return false;
            } else {
                confirmPasswordInput.classList.remove('is-invalid');
                return true;
            }
        }
        
        function updateRequirement(id, met) {
            const element = document.getElementById(id);
            if (met) {
                element.classList.add('met');
                element.querySelector('.requirement-icon').textContent = '✓';
            } else {
                element.classList.remove('met');
                element.querySelector('.requirement-icon').textContent = '○';
            }
        }
        
        /**
         * Handle form submission
         */
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            // Validate HTML5 form
            if (!registerForm.checkValidity()) {
                registerForm.classList.add('was-validated');
                return;
            }
            
            // Validate password match
            if (!validatePasswordMatch()) {
                ui.error('Passwords do not match');
                return;
            }
            
            // Get form values
            const formData = {
                firstName: document.getElementById('firstName').value.trim(),
                lastName: document.getElementById('lastName').value.trim(),
                email: document.getElementById('email').value.trim(),
                phone: document.getElementById('phone').value.trim(),
                password: passwordInput.value
            };
            
            try {
                // Disable form
                ui.setFormDisabled(registerForm, true);
                registerBtn.innerHTML = '<span class="spinner-border spinner-border-sm mr-2"></span>Creating Account...';
                
                // Call registration API via AuthManager
                const user = await authManager.register(formData, true); // Auto-login
                
                // Show success
                ui.success('Account created! Redirecting to dashboard...');
                
                // Redirect after delay
                setTimeout(() => {
                    window.location.href = 'dashboard.html';
                }, 2000);
                
            } catch (error) {
                // Handle registration errors
                if (error.status === 409) {
                    // Email already exists
                    ui.error('This email is already registered. Please login or use a different email.');
                    document.getElementById('email').focus();
                    
                } else if (error.status === 400) {
                    // Validation error
                    ui.error(error.message || 'Registration failed. Please check your information.');
                    
                } else if (error.isNetworkError()) {
                    ui.error(error.message, 0);
                    
                } else {
                    ui.handleError(error);
                }
                
            } finally {
                // Re-enable form
                ui.setFormDisabled(registerForm, false);
                registerBtn.textContent = 'Create Account';
            }
        });
    });
</script>
```

---

## Example 3: Dashboard Page Implementation

**File**: `frontend/pages/dashboard.html`

```html
<!-- Add utility scripts -->
<script src="../js/api-client.js"></script>
<script src="../js/auth-manager.js"></script>
<script src="../js/ui-manager.js"></script>

<script>
    // Dashboard data cache
    let dashboardData = {
        user: null,
        reservations: [],
        statistics: {}
    };
    
    document.addEventListener('DOMContentLoaded', async () => {
        try {
            // Initialize UI
            ui.init('alertContainer');
            
            // Require authentication
            if (!authManager.requireAuth('login.html')) {
                return; // Will redirect
            }
            
            // Get current user
            const user = authManager.getCurrentUser();
            
            // Update user display
            document.getElementById('userName').textContent = user.firstName || user.email;
            
            // Handle logout
            document.getElementById('logoutBtn').addEventListener('click', () => {
                authManager.logout();
                window.location.href = 'login.html';
            });
            
            // Load dashboard data
            await loadDashboardData();
            
            // Auto-refresh every 5 minutes
            setInterval(loadDashboardData, 5 * 60 * 1000);
            
        } catch (error) {
            console.error('Dashboard initialization error:', error);
            ui.handleError(error);
        }
    });
    
    /**
     * Load dashboard data from API
     */
    async function loadDashboardData() {
        try {
            // Show loader
            const loader = ui.showLoader('Loading dashboard...');
            
            // Fetch data in parallel
            const [profile, reservations] = await Promise.all([
                apiClient.get('/profile'),
                apiClient.get('/reservations')
            ]);
            
            // Hide loader
            ui.hideLoader(loader);
            
            // Store data
            dashboardData.user = profile;
            dashboardData.reservations = reservations;
            
            // Calculate statistics
            calculateStatistics();
            
            // Display data
            displayStatistics();
            displayRecentReservations();
            
            console.log('Dashboard data loaded');
            
        } catch (error) {
            console.error('Failed to load dashboard:', error);
            
            if (error.isAuthError()) {
                ui.error('Your session has expired. Please login again.', 0);
                setTimeout(() => {
                    authManager.logout();
                    window.location.href = 'login.html';
                }, 2000);
            } else {
                ui.handleError(error);
            }
        }
    }
    
    /**
     * Calculate statistics from reservations
     */
    function calculateStatistics() {
        const stats = {
            total: dashboardData.reservations.length,
            confirmed: 0,
            pending: 0,
            cancelled: 0
        };
        
        dashboardData.reservations.forEach(r => {
            if (r.status === 'CONFIRMED') stats.confirmed++;
            else if (r.status === 'PENDING') stats.pending++;
            else if (r.status === 'CANCELLED') stats.cancelled++;
        });
        
        dashboardData.statistics = stats;
    }
    
    /**
     * Display statistics on page
     */
    function displayStatistics() {
        const stats = dashboardData.statistics;
        
        document.getElementById('totalReservations').textContent = stats.total;
        document.getElementById('confirmedReservations').textContent = stats.confirmed;
        document.getElementById('pendingReservations').textContent = stats.pending;
        document.getElementById('cancelledReservations').textContent = stats.cancelled;
    }
    
    /**
     * Display recent reservations
     */
    function displayRecentReservations() {
        const container = document.getElementById('recentReservations');
        const recent = dashboardData.reservations.slice(0, 5);
        
        if (recent.length === 0) {
            container.innerHTML = '<p>No reservations yet. <a href="add-reservation.html">Create one</a></p>';
            return;
        }
        
        container.innerHTML = recent.map(r => `
            <div class="reservation-card">
                <div class="reservation-header">
                    <h4>#${r.id}</h4>
                    <span class="status-badge status-${r.status}">${r.status}</span>
                </div>
                <div class="reservation-details">
                    <p><strong>Check-in:</strong> ${ui.formatDate(r.checkInDate)}</p>
                    <p><strong>Check-out:</strong> ${ui.formatDate(r.checkOutDate)}</p>
                    <p><strong>Total:</strong> ${ui.formatCurrency(r.totalPrice)}</p>
                </div>
                <div class="reservation-actions">
                    <a href="view-reservation.html?id=${r.id}" class="btn btn-sm btn-primary">View</a>
                </div>
            </div>
        `).join('');
    }
</script>
```

---

## Example 4: Create Reservation Page

**File**: `frontend/pages/add-reservation.html`

```html
<!-- Add utility scripts -->
<script src="../js/api-client.js"></script>
<script src="../js/auth-manager.js"></script>
<script src="../js/ui-manager.js"></script>

<script>
    // Room pricing
    const ROOM_PRICES = {
        STANDARD: 100,
        DELUXE: 150,
        SUITE: 200,
        OCEAN_VIEW: 250
    };
    
    document.addEventListener('DOMContentLoaded', () => {
        ui.init('alertContainer');
        
        // Require authentication
        authManager.requireAuth('login.html');
        
        // Get form elements
        const form = document.getElementById('reservationForm');
        const checkInInput = document.getElementById('checkIn');
        const checkOutInput = document.getElementById('checkOut');
        const roomTypeSelect = document.getElementById('roomType');
        const priceDisplay = document.getElementById('totalPrice');
        
        /**
         * Update price calculation on date or room change
         */
        function updatePrice() {
            const checkIn = new Date(checkInInput.value);
            const checkOut = new Date(checkOutInput.value);
            const roomType = roomTypeSelect.value;
            
            if (!checkInInput.value || !checkOutInput.value || !roomType) {
                priceDisplay.textContent = '$0.00';
                return;
            }
            
            // Calculate days
            const days = Math.ceil((checkOut - checkIn) / (1000 * 60 * 60 * 24));
            const price = ROOM_PRICES[roomType] * Math.max(days, 1);
            
            priceDisplay.textContent = ui.formatCurrency(price);
        }
        
        // Listen for changes
        checkInInput.addEventListener('change', updatePrice);
        checkOutInput.addEventListener('change', updatePrice);
        roomTypeSelect.addEventListener('change', updatePrice);
        
        /**
         * Validate form before submission
         */
        function validateForm() {
            const checkIn = new Date(checkInInput.value);
            const checkOut = new Date(checkOutInput.value);
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            
            // Check check-in is today or future
            if (checkIn < today) {
                ui.error('Check-in date cannot be in the past');
                return false;
            }
            
            // Check check-out is after check-in
            if (checkOut <= checkIn) {
                ui.error('Check-out date must be after check-in date');
                return false;
            }
            
            return true;
        }
        
        /**
         * Handle form submission
         */
        form.addEventListener('submit', async (e) => {
            e.preventDefault();
            
            if (!validateForm()) {
                return;
            }
            
            try {
                // Disable form
                ui.setFormDisabled(form, true);
                
                // Prepare data
                const reservationData = {
                    checkInDate: checkInInput.value,
                    checkOutDate: checkOutInput.value,
                    roomType: roomTypeSelect.value,
                    specialRequests: document.getElementById('specialRequests').value,
                    guestName: authManager.getUserFullName(),
                    guestEmail: authManager.getUserEmail()
                };
                
                // Show loader
                const loader = ui.showLoader('Creating reservation...');
                
                // Call API
                const response = await apiClient.post('/reservations', reservationData);
                
                ui.hideLoader(loader);
                
                // Show success
                ui.success(`Reservation #${response.id} created successfully!`);
                
                // Redirect
                setTimeout(() => {
                    window.location.href = 'view-reservation.html';
                }, 2000);
                
            } catch (error) {
                if (error.status === 409) {
                    // Room not available
                    ui.error('This room is not available for the selected dates. Please choose different dates or room type.');
                    
                } else if (error.status === 400) {
                    ui.error(error.message || 'Invalid reservation data');
                    
                } else {
                    ui.handleError(error);
                }
                
            } finally {
                ui.setFormDisabled(form, false);
            }
        });
    });
</script>
```

---

## Example 5: View Reservations Page

**File**: `frontend/pages/view-reservation.html`

```html
<!-- Add utility scripts -->
<script src="../js/api-client.js"></script>
<script src="../js/auth-manager.js"></script>
<script src="../js/ui-manager.js"></script>

<script>
    let allReservations = [];
    
    document.addEventListener('DOMContentLoaded', async () => {
        ui.init('alertContainer');
        authManager.requireAuth('login.html');
        
        // Load reservations
        await loadReservations();
        
        // Setup event listeners
        document.getElementById('statusFilter').addEventListener('change', filterReservations);
        document.getElementById('sortBy').addEventListener('change', sortReservations);
        
        // Handle dynamic clicks
        document.addEventListener('click', handleActions);
    });
    
    /**
     * Load reservations from API
     */
    async function loadReservations() {
        try {
            const loader = ui.showLoader('Loading reservations...');
            
            allReservations = await apiClient.get('/reservations');
            
            ui.hideLoader(loader);
            
            // Display initial list
            filterReservations();
            
        } catch (error) {
            ui.handleError(error);
        }
    }
    
    /**
     * Filter reservations by status
     */
    function filterReservations() {
        const status = document.getElementById('statusFilter').value;
        
        let filtered = allReservations;
        if (status) {
            filtered = filtered.filter(r => r.status === status);
        }
        
        sortReservations(filtered);
    }
    
    /**
     * Sort reservations
     */
    function sortReservations(reservations = null) {
        if (!reservations) {
            reservations = allReservations;
            const status = document.getElementById('statusFilter').value;
            if (status) {
                reservations = reservations.filter(r => r.status === status);
            }
        }
        
        const sortBy = document.getElementById('sortBy').value;
        
        reservations.sort((a, b) => {
            switch (sortBy) {
                case 'newest':
                    return new Date(b.createdAt) - new Date(a.createdAt);
                case 'oldest':
                    return new Date(a.createdAt) - new Date(b.createdAt);
                case 'checkIn':
                    return new Date(a.checkInDate) - new Date(b.checkInDate);
                case 'price-high':
                    return b.totalPrice - a.totalPrice;
                case 'price-low':
                    return a.totalPrice - b.totalPrice;
                default:
                    return 0;
            }
        });
        
        displayReservations(reservations);
    }
    
    /**
     * Display reservations
     */
    function displayReservations(reservations) {
        const container = document.getElementById('reservationList');
        
        if (reservations.length === 0) {
            container.innerHTML = '<p>No reservations found. <a href="add-reservation.html">Create one</a></p>';
            return;
        }
        
        container.innerHTML = reservations.map(r => `
            <div class="reservation-card">
                <div class="card-header">
                    <h4>Reservation #${r.id}</h4>
                    <span class="status-badge status-${r.status}">${r.status}</span>
                </div>
                <div class="card-body">
                    <p><strong>Check-in:</strong> ${ui.formatDate(r.checkInDate)}</p>
                    <p><strong>Check-out:</strong> ${ui.formatDate(r.checkOutDate)}</p>
                    <p><strong>Room:</strong> ${r.roomType}</p>
                    <p><strong>Total:</strong> ${ui.formatCurrency(r.totalPrice)}</p>
                </div>
                <div class="card-footer">
                    ${r.status !== 'CANCELLED' ? `
                        <button class="btn btn-danger btn-sm" data-action="cancel" data-id="${r.id}">
                            Cancel
                        </button>
                    ` : ''}
                    <button class="btn btn-primary btn-sm" data-action="view" data-id="${r.id}">
                        View Details
                    </button>
                </div>
            </div>
        `).join('');
    }
    
    /**
     * Handle action buttons
     */
    async function handleActions(e) {
        const action = e.target.dataset.action;
        const id = e.target.dataset.id;
        
        if (action === 'cancel') {
            await cancelReservation(id);
        } else if (action === 'view') {
            showReservationDetails(id);
        }
    }
    
    /**
     * Cancel reservation
     */
    async function cancelReservation(id) {
        const confirmed = await ui.showConfirmation(
            'Are you sure you want to cancel this reservation? This action cannot be undone.',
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
    
    /**
     * Show reservation details
     */
    function showReservationDetails(id) {
        const reservation = allReservations.find(r => r.id == id);
        if (!reservation) return;
        
        const days = Math.ceil(
            (new Date(reservation.checkOutDate) - new Date(reservation.checkInDate)) / (1000 * 60 * 60 * 24)
        );
        
        // Show modal or navigate
        alert(`
            Reservation #${reservation.id}
            Room: ${reservation.roomType}
            Check-in: ${ui.formatDate(reservation.checkInDate)}
            Check-out: ${ui.formatDate(reservation.checkOutDate)}
            Duration: ${days} night(s)
            Total: ${ui.formatCurrency(reservation.totalPrice)}
        `);
    }
</script>
```

---

## Integration Checklist

- [ ] Add all 3 utility scripts to each page
- [ ] Initialize UIManager with alert container
- [ ] Call authManager.requireAuth() on protected pages
- [ ] Use apiClient for all HTTP requests
- [ ] Implement error handling with ui.handleError()
- [ ] Show loading spinners for API calls
- [ ] Display user feedback with ui.success/error/warning/info
- [ ] Implement form validation
- [ ] Test token persistence and session management
- [ ] Test auto-logout on 401 errors
- [ ] Verify CORS works with localhost:8080

---

**STEP 12 Examples Complete** ✅
