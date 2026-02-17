/**
 * Authentication Manager - Handle User Authentication State
 * 
 * Features:
 * - User login/logout management
 * - Session persistence
 * - Token validation
 * - Role-based access control
 * - Auto-redirect based on authentication state
 * - Event system for auth state changes
 * 
 * Usage:
 * await authManager.login(email, password, rememberMe);
 * authManager.logout();
 * if (authManager.isAuthenticated()) { ... }
 * authManager.onAuthChange(newState => { ... });
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */

class AuthenticationManager {
    constructor() {
        this.userKey = 'user';
        this.tokenKey = 'authToken';
        this.listeners = [];
        this.currentUser = null;
        
        // Initialize from stored user data
        this.loadStoredUser();
    }

    /**
     * Load stored user data from localStorage/sessionStorage
     */
    loadStoredUser() {
        let user = localStorage.getItem(this.userKey);
        if (!user) {
            user = sessionStorage.getItem(this.userKey);
        }

        if (user) {
            try {
                this.currentUser = JSON.parse(user);
                console.log('User loaded from storage:', this.currentUser.email);
            } catch (e) {
                console.error('Failed to parse stored user:', e);
                this.currentUser = null;
            }
        }
    }

    /**
     * User login
     * 
     * @param {string} email - User email
     * @param {string} password - User password
     * @param {boolean} rememberMe - Persist token beyond session
     * @returns {Promise<Object>} User object on success
     * @throws {ApiError} On authentication failure
     */
    async login(email, password, rememberMe = false) {
        try {
            // Call login API
            const response = await apiClient.post('/auth/login', {
                email: email,
                password: password
            });

            // Store token
            apiClient.setToken(response.token, rememberMe);

            // Create user object (without sensitive data)
            this.currentUser = {
                id: response.userId || response.id,
                email: response.email,
                firstName: response.firstName,
                lastName: response.lastName,
                role: response.role,
                loginTime: new Date().toISOString()
            };

            // Store user data
            const storage = rememberMe ? localStorage : sessionStorage;
            storage.setItem(this.userKey, JSON.stringify(this.currentUser));

            // Notify listeners
            this.notifyListeners(this.currentUser);

            console.log('User logged in:', this.currentUser.email);
            return this.currentUser;

        } catch (error) {
            console.error('Login failed:', error);
            throw error;
        }
    }

    /**
     * User registration
     * 
     * @param {Object} userData - Registration data
     * @param {string} userData.email - User email
     * @param {string} userData.password - User password
     * @param {string} userData.firstName - First name
     * @param {string} userData.lastName - Last name
     * @param {string} userData.phone - Phone number
     * @param {boolean} autoLogin - Auto-login after registration
     * @returns {Promise<Object>} User object
     * @throws {ApiError} On registration failure
     */
    async register(userData, autoLogin = true) {
        try {
            // Call registration API
            const response = await apiClient.post('/auth/register', {
                email: userData.email,
                password: userData.password,
                firstName: userData.firstName,
                lastName: userData.lastName,
                phone: userData.phone || ''
            });

            // Auto-login if requested
            if (autoLogin && response.token) {
                apiClient.setToken(response.token);

                this.currentUser = {
                    id: response.userId || response.id,
                    email: response.email,
                    firstName: response.firstName,
                    lastName: response.lastName,
                    role: response.role,
                    loginTime: new Date().toISOString()
                };

                sessionStorage.setItem(this.userKey, JSON.stringify(this.currentUser));
                this.notifyListeners(this.currentUser);

                console.log('User registered and logged in:', this.currentUser.email);
            }

            return response;

        } catch (error) {
            console.error('Registration failed:', error);
            throw error;
        }
    }

    /**
     * User logout
     */
    logout() {
        try {
            // Clear stored data
            apiClient.clearToken();
            this.currentUser = null;
            localStorage.removeItem(this.userKey);
            sessionStorage.removeItem(this.userKey);

            // Notify listeners
            this.notifyListeners(null);

            console.log('User logged out');
        } catch (error) {
            console.error('Logout error:', error);
        }
    }

    /**
     * Check if user is authenticated
     * 
     * @returns {boolean} True if user has valid token and session
     */
    isAuthenticated() {
        return !!(this.currentUser && apiClient.getToken());
    }

    /**
     * Get current user data
     * 
     * @returns {Object|null} Current user object or null
     */
    getCurrentUser() {
        return this.currentUser;
    }

    /**
     * Get user ID
     * 
     * @returns {number|null} User ID or null
     */
    getUserId() {
        return this.currentUser?.id || null;
    }

    /**
     * Get user email
     * 
     * @returns {string|null} User email or null
     */
    getUserEmail() {
        return this.currentUser?.email || null;
    }

    /**
     * Get user full name
     * 
     * @returns {string} Full name or empty string
     */
    getUserFullName() {
        if (!this.currentUser) return '';
        return `${this.currentUser.firstName} ${this.currentUser.lastName}`.trim();
    }

    /**
     * Get user role
     * 
     * @returns {string|null} User role (ADMIN, STAFF, GUEST) or null
     */
    getUserRole() {
        return this.currentUser?.role || null;
    }

    /**
     * Check if user has specific role
     * 
     * @param {string|Array} roles - Role(s) to check
     * @returns {boolean} True if user has role
     */
    hasRole(roles) {
        if (!this.currentUser) return false;

        if (typeof roles === 'string') {
            return this.currentUser.role === roles;
        }

        if (Array.isArray(roles)) {
            return roles.includes(this.currentUser.role);
        }

        return false;
    }

    /**
     * Check if user is admin
     * 
     * @returns {boolean} True if user is admin
     */
    isAdmin() {
        return this.hasRole('ADMIN');
    }

    /**
     * Check if user is staff
     * 
     * @returns {boolean} True if user is staff
     */
    isStaff() {
        return this.hasRole('STAFF');
    }

    /**
     * Check if user is guest
     * 
     * @returns {boolean} True if user is guest
     */
    isGuest() {
        return this.hasRole('GUEST');
    }

    /**
     * Verify authentication (check if token still valid)
     * 
     * @returns {Promise<boolean>} True if authenticated
     */
    async verifyAuth() {
        if (!this.isAuthenticated()) {
            return false;
        }

        try {
            // Try to fetch user profile
            const response = await apiClient.get('/profile');
            
            // Update current user with fresh data
            if (response) {
                this.currentUser = {
                    ...this.currentUser,
                    ...response
                };
            }

            return true;
        } catch (error) {
            if (error.isAuthError()) {
                // Token expired or invalid
                this.logout();
                return false;
            }
            throw error;
        }
    }

    /**
     * Require authentication (redirect if not authenticated)
     * Call this at the start of protected pages
     * 
     * @param {string} redirectTo - Page to redirect to if not authenticated
     * @returns {boolean} True if authenticated
     */
    requireAuth(redirectTo = 'login.html') {
        if (!this.isAuthenticated()) {
            console.log('Authentication required, redirecting to:', redirectTo);
            window.location.href = redirectTo;
            return false;
        }
        return true;
    }

    /**
     * Require specific role (redirect if user doesn't have role)
     * 
     * @param {string|Array} requiredRoles - Required role(s)
     * @param {string} redirectTo - Page to redirect to
     * @returns {boolean} True if user has required role
     */
    requireRole(requiredRoles, redirectTo = 'login.html') {
        if (!this.isAuthenticated()) {
            window.location.href = redirectTo;
            return false;
        }

        if (!this.hasRole(requiredRoles)) {
            console.warn('User does not have required role:', requiredRoles);
            window.location.href = 'dashboard.html'; // Redirect to dashboard
            return false;
        }

        return true;
    }

    /**
     * Register authentication state change listener
     * 
     * @param {Function} callback - Function called when auth state changes
     *                               Receives user object or null as parameter
     * @returns {Function} Function to unregister listener
     */
    onAuthChange(callback) {
        this.listeners.push(callback);

        // Return unregister function
        return () => {
            this.listeners = this.listeners.filter(l => l !== callback);
        };
    }

    /**
     * Notify all listeners of auth state change
     * 
     * @param {Object|null} user - New user object or null
     */
    notifyListeners(user) {
        this.listeners.forEach(callback => {
            try {
                callback(user);
            } catch (error) {
                console.error('Error in auth change listener:', error);
            }
        });
    }

    /**
     * Update user profile
     * 
     * @param {Object} updates - Fields to update
     * @returns {Promise<Object>} Updated user object
     */
    async updateProfile(updates) {
        try {
            const response = await apiClient.put('/profile', updates);

            // Update current user
            this.currentUser = {
                ...this.currentUser,
                ...response
            };

            // Store updated user
            const storage = this.isRemembered() ? localStorage : sessionStorage;
            storage.setItem(this.userKey, JSON.stringify(this.currentUser));

            this.notifyListeners(this.currentUser);

            return this.currentUser;
        } catch (error) {
            console.error('Failed to update profile:', error);
            throw error;
        }
    }

    /**
     * Check if user is "remembered" (persistent login)
     * 
     * @returns {boolean} True if user is remembered in localStorage
     */
    isRemembered() {
        return !!localStorage.getItem(this.userKey);
    }

    /**
     * Format user display name for UI
     * 
     * @returns {string} User display name (first name or email)
     */
    getDisplayName() {
        if (!this.currentUser) return '';
        return this.currentUser.firstName || this.currentUser.email || 'User';
    }

    /**
     * Get user avatar initials
     * 
     * @returns {string} User initials (first letter of first and last name)
     */
    getAvatarInitials() {
        if (!this.currentUser) return '';

        const first = (this.currentUser.firstName || '')[0] || '';
        const last = (this.currentUser.lastName || '')[0] || '';

        return (first + last).toUpperCase();
    }
}

// Create global instance
const authManager = new AuthenticationManager();

// Freeze to prevent accidental modifications
Object.freeze(AuthenticationManager.prototype);

// Monitor online/offline events
window.addEventListener('online', () => {
    console.log('Back online');
});

window.addEventListener('offline', () => {
    console.log('Network offline');
});
