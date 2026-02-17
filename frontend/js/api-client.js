/**
 * API Client - Centralized API Communication Handler
 * 
 * Features:
 * - Centralized API base URL configuration
 * - Automatic JWT token injection into request headers
 * - Consistent error handling and user feedback
 * - Request/response logging
 * - Token refresh and expiration handling
 * - Network error recovery
 * 
 * Usage:
 * const response = await apiClient.post('/auth/login', { email, password });
 * const data = await apiClient.get('/profile');
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */

class ApiClient {
    /**
     * Constructor - Initialize API client
     */
    constructor() {
        // API Configuration
        this.baseURL = 'http://localhost:8080/api';
        this.timeout = 10000; // 10 seconds
        this.tokenKey = 'authToken';
        this.userKey = 'user';
        
        // Enable debug logging in development
        this.debug = true;
    }

    /**
     * Get stored authentication token
     * Checks both localStorage (Remember Me) and sessionStorage
     * 
     * @returns {string|null} JWT token or null if not found
     */
    getToken() {
        // Try localStorage first (Remember Me)
        let token = localStorage.getItem(this.tokenKey);
        if (token) {
            this.log('Token found in localStorage');
            return token;
        }
        
        // Try sessionStorage (temporary session)
        token = sessionStorage.getItem(this.tokenKey);
        if (token) {
            this.log('Token found in sessionStorage');
            return token;
        }
        
        this.log('No token found in storage');
        return null;
    }

    /**
     * Store authentication token
     * 
     * @param {string} token - JWT token to store
     * @param {boolean} rememberMe - If true, use localStorage (persist), else sessionStorage
     */
    setToken(token, rememberMe = false) {
        if (rememberMe) {
            localStorage.setItem(this.tokenKey, token);
            this.log('Token stored in localStorage (Remember Me enabled)');
        } else {
            sessionStorage.setItem(this.tokenKey, token);
            this.log('Token stored in sessionStorage');
        }
    }

    /**
     * Clear stored authentication token and user data
     * Called on logout
     */
    clearToken() {
        localStorage.removeItem(this.tokenKey);
        sessionStorage.removeItem(this.tokenKey);
        localStorage.removeItem(this.userKey);
        sessionStorage.removeItem(this.userKey);
        this.log('Tokens and user data cleared');
    }

    /**
     * Build request headers with authentication
     * 
     * @param {Object} customHeaders - Additional headers to merge
     * @returns {Object} Complete headers object
     */
    buildHeaders(customHeaders = {}) {
        const headers = {
            'Content-Type': 'application/json',
            ...customHeaders
        };

        // Add JWT token to Authorization header if available
        const token = this.getToken();
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
            this.log('JWT token added to Authorization header');
        }

        return headers;
    }

    /**
     * Make HTTP request with timeout and error handling
     * 
     * @param {string} method - HTTP method (GET, POST, PUT, DELETE, etc.)
     * @param {string} endpoint - API endpoint (without base URL)
     * @param {Object} body - Request body for POST/PUT/PATCH
     * @param {Object} options - Additional options (headers, timeout, etc.)
     * @returns {Promise<Object>} Parsed JSON response
     * @throws {Error} Formatted error with status code and message
     */
    async request(method, endpoint, body = null, options = {}) {
        const url = `${this.baseURL}${endpoint}`;
        const headers = this.buildHeaders(options.headers);
        const timeout = options.timeout || this.timeout;

        try {
            // Create fetch request
            const fetchOptions = {
                method: method,
                headers: headers,
                signal: AbortSignal.timeout(timeout)
            };

            // Add body for non-GET requests
            if (body && method !== 'GET') {
                fetchOptions.body = JSON.stringify(body);
            }

            this.log(`${method} ${url}`, { body, headers });

            // Execute fetch request
            const response = await fetch(url, fetchOptions);

            // Parse response body
            let data = null;
            const contentType = response.headers.get('content-type');
            if (contentType && contentType.includes('application/json')) {
                data = await response.json();
            } else {
                data = await response.text();
            }

            // Handle HTTP error responses
            if (!response.ok) {
                // Special handling for 401 Unauthorized
                if (response.status === 401) {
                    this.log('401 Unauthorized - Token may be expired');
                    this.clearToken();
                    this.redirectToLogin();
                    throw new ApiError(
                        'Session expired. Please login again.',
                        response.status,
                        'SESSION_EXPIRED'
                    );
                }

                // Handle other error status codes
                const errorMessage = data?.message || data?.error || `API Error: ${response.statusText}`;
                throw new ApiError(errorMessage, response.status, data?.code);
            }

            this.log(`Response (${response.status})`, data);
            return data;

        } catch (error) {
            // Handle timeout errors
            if (error.name === 'AbortError') {
                const timeoutError = new ApiError(
                    'Request timeout. Please check your connection and try again.',
                    0,
                    'TIMEOUT'
                );
                this.log('Request timeout', error);
                throw timeoutError;
            }

            // Handle network errors
            if (!navigator.onLine) {
                const networkError = new ApiError(
                    'No internet connection. Please check your network and try again.',
                    0,
                    'NO_CONNECTION'
                );
                this.log('Network error - no internet', error);
                throw networkError;
            }

            // Re-throw API errors
            if (error instanceof ApiError) {
                throw error;
            }

            // Handle unknown errors
            this.log('Unexpected error', error);
            throw new ApiError(
                'An unexpected error occurred. Please try again.',
                0,
                'UNKNOWN_ERROR'
            );
        }
    }

    /**
     * GET request
     * 
     * @param {string} endpoint - API endpoint
     * @param {Object} options - Request options
     * @returns {Promise<Object>} Response data
     */
    async get(endpoint, options = {}) {
        return this.request('GET', endpoint, null, options);
    }

    /**
     * POST request
     * 
     * @param {string} endpoint - API endpoint
     * @param {Object} body - Request body
     * @param {Object} options - Request options
     * @returns {Promise<Object>} Response data
     */
    async post(endpoint, body = {}, options = {}) {
        return this.request('POST', endpoint, body, options);
    }

    /**
     * PUT request
     * 
     * @param {string} endpoint - API endpoint
     * @param {Object} body - Request body
     * @param {Object} options - Request options
     * @returns {Promise<Object>} Response data
     */
    async put(endpoint, body = {}, options = {}) {
        return this.request('PUT', endpoint, body, options);
    }

    /**
     * PATCH request
     * 
     * @param {string} endpoint - API endpoint
     * @param {Object} body - Request body
     * @param {Object} options - Request options
     * @returns {Promise<Object>} Response data
     */
    async patch(endpoint, body = {}, options = {}) {
        return this.request('PATCH', endpoint, body, options);
    }

    /**
     * DELETE request
     * 
     * @param {string} endpoint - API endpoint
     * @param {Object} options - Request options
     * @returns {Promise<Object>} Response data
     */
    async delete(endpoint, options = {}) {
        return this.request('DELETE', endpoint, null, options);
    }

    /**
     * Redirect to login page
     * Used when token is expired or authentication fails
     */
    redirectToLogin() {
        this.log('Redirecting to login page');
        // Check if we're already on login/register page to avoid redirect loop
        const currentPage = window.location.pathname.split('/').pop();
        if (currentPage !== 'login.html' && currentPage !== 'register.html') {
            window.location.href = 'login.html';
        }
    }

    /**
     * Debug logging utility
     * Only logs if debug mode is enabled
     * 
     * @param {string} message - Log message
     * @param {any} data - Optional data to log
     */
    log(message, data = null) {
        if (this.debug) {
            const timestamp = new Date().toLocaleTimeString();
            if (data) {
                console.log(`[${timestamp}] [ApiClient] ${message}`, data);
            } else {
                console.log(`[${timestamp}] [ApiClient] ${message}`);
            }
        }
    }
}

/**
 * Custom Error Class for API Errors
 * Provides structured error information
 */
class ApiError extends Error {
    constructor(message, status = 0, code = 'UNKNOWN') {
        super(message);
        this.name = 'ApiError';
        this.status = status;
        this.code = code;
    }

    /**
     * Check if error is due to network issue
     */
    isNetworkError() {
        return this.code === 'NO_CONNECTION' || this.code === 'TIMEOUT';
    }

    /**
     * Check if error is authentication-related
     */
    isAuthError() {
        return this.status === 401 || this.code === 'SESSION_EXPIRED';
    }

    /**
     * Check if error is validation-related
     */
    isValidationError() {
        return this.status === 400 || this.code === 'VALIDATION_ERROR';
    }

    /**
     * Check if error is authorization-related
     */
    isAuthorizationError() {
        return this.status === 403;
    }

    /**
     * Check if error is not found
     */
    isNotFoundError() {
        return this.status === 404;
    }
}

// Create global instance
const apiClient = new ApiClient();

// Freeze to prevent accidental modifications
Object.freeze(ApiClient.prototype);
Object.freeze(ApiError.prototype);
