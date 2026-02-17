/**
 * UI Utilities - Consistent User Feedback and Notifications
 * 
 * Provides:
 * - Alert/notification display functions
 * - Form validation feedback
 * - Loading indicators
 * - Confirmation dialogs
 * - Toast notifications
 * 
 * Usage:
 * showAlert('Success!', 'success');
 * showLoadingSpinner();
 * showConfirmation('Are you sure?', () => { ... });
 * 
 * @author OceanView Dev Team
 * @version 1.0
 * @since 2026-02-16
 */

class UIManager {
    constructor() {
        this.alertDuration = 5000; // 5 seconds
        this.alertContainer = null;
    }

    /**
     * Initialize UI manager with alert container
     * Call this when page loads
     * 
     * @param {HTMLElement|string} container - Container element or ID for alerts
     */
    init(container) {
        if (typeof container === 'string') {
            this.alertContainer = document.getElementById(container);
        } else {
            this.alertContainer = container;
        }

        if (!this.alertContainer) {
            console.warn('Alert container not found');
        }
    }

    /**
     * Display alert/notification message
     * 
     * @param {string} message - Alert message to display
     * @param {string} type - Alert type: 'success', 'danger', 'warning', 'info'
     * @param {number} duration - Auto-hide duration in ms (0 = no auto-hide)
     */
    showAlert(message, type = 'info', duration = this.alertDuration) {
        if (!this.alertContainer) {
            console.log(`[${type.toUpperCase()}] ${message}`);
            return;
        }

        // Create alert element
        const alertId = `alert-${Date.now()}`;
        const alertHtml = `
            <div id="${alertId}" class="alert alert-${type} alert-dismissible" role="alert">
                <div class="alert-content">
                    <span>${this.escapeHtml(message)}</span>
                </div>
                <button type="button" class="alert-close" aria-label="Close" onclick="document.getElementById('${alertId}').remove()">
                    <span aria-hidden="true">&times;</span>
                </button>
            </div>
        `;

        this.alertContainer.insertAdjacentHTML('beforeend', alertHtml);

        // Auto-hide after duration
        if (duration > 0) {
            setTimeout(() => {
                const alertElement = document.getElementById(alertId);
                if (alertElement) {
                    alertElement.remove();
                }
            }, duration);
        }

        console.log(`[${type.toUpperCase()}] ${message}`);
    }

    /**
     * Display success alert
     * 
     * @param {string} message - Success message
     * @param {number} duration - Auto-hide duration
     */
    success(message, duration = this.alertDuration) {
        this.showAlert(message, 'success', duration);
    }

    /**
     * Display error alert
     * 
     * @param {string} message - Error message
     * @param {number} duration - Auto-hide duration (0 = persistent)
     */
    error(message, duration = 0) {
        this.showAlert(message, 'danger', duration);
    }

    /**
     * Display warning alert
     * 
     * @param {string} message - Warning message
     * @param {number} duration - Auto-hide duration
     */
    warning(message, duration = this.alertDuration) {
        this.showAlert(message, 'warning', duration);
    }

    /**
     * Display info alert
     * 
     * @param {string} message - Info message
     * @param {number} duration - Auto-hide duration
     */
    info(message, duration = this.alertDuration) {
        this.showAlert(message, 'info', duration);
    }

    /**
     * Show loading spinner overlay
     * 
     * @param {string} message - Optional loading message
     * @returns {HTMLElement} Loader element for later removal
     */
    showLoader(message = 'Loading...') {
        const loaderId = `loader-${Date.now()}`;
        const loaderHtml = `
            <div id="${loaderId}" class="loader-overlay">
                <div class="loader-content">
                    <div class="spinner"></div>
                    <p>${this.escapeHtml(message)}</p>
                </div>
            </div>
        `;

        document.body.insertAdjacentHTML('beforeend', loaderHtml);
        return document.getElementById(loaderId);
    }

    /**
     * Hide/remove loading spinner
     * 
     * @param {HTMLElement|string} loader - Loader element or ID
     */
    hideLoader(loader) {
        if (typeof loader === 'string') {
            const element = document.getElementById(loader);
            if (element) element.remove();
        } else if (loader) {
            loader.remove();
        }
    }

    /**
     * Show confirmation dialog
     * 
     * @param {string} message - Confirmation message
     * @param {string} title - Dialog title
     * @param {Function} onConfirm - Callback on confirm
     * @param {Function} onCancel - Callback on cancel
     * @returns {Promise<boolean>} Resolves with true (confirm) or false (cancel)
     */
    async showConfirmation(message, title = 'Confirm', onConfirm = null, onCancel = null) {
        return new Promise((resolve) => {
            const dialogId = `dialog-${Date.now()}`;
            const dialogHtml = `
                <div id="${dialogId}" class="modal-overlay" style="display: flex; align-items: center; justify-content: center; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0, 0, 0, 0.5); z-index: 9999;">
                    <div class="modal-content" style="background: white; border-radius: 0.5rem; padding: 2rem; max-width: 400px; box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);">
                        <h2 style="margin: 0 0 1rem 0; color: #2c3e50;">${this.escapeHtml(title)}</h2>
                        <p style="margin: 0 0 1.5rem 0; color: #555;">${this.escapeHtml(message)}</p>
                        <div style="display: flex; gap: 1rem; justify-content: flex-end;">
                            <button type="button" class="btn btn-secondary" id="${dialogId}-cancel">
                                Cancel
                            </button>
                            <button type="button" class="btn btn-primary" id="${dialogId}-confirm">
                                Confirm
                            </button>
                        </div>
                    </div>
                </div>
            `;

            document.body.insertAdjacentHTML('beforeend', dialogHtml);

            const dialog = document.getElementById(dialogId);
            const confirmBtn = document.getElementById(`${dialogId}-confirm`);
            const cancelBtn = document.getElementById(`${dialogId}-cancel`);

            // Handle confirm
            confirmBtn.addEventListener('click', () => {
                dialog.remove();
                if (onConfirm) onConfirm();
                resolve(true);
            });

            // Handle cancel
            cancelBtn.addEventListener('click', () => {
                dialog.remove();
                if (onCancel) onCancel();
                resolve(false);
            });

            // Close on outside click
            dialog.addEventListener('click', (e) => {
                if (e.target === dialog) {
                    dialog.remove();
                    if (onCancel) onCancel();
                    resolve(false);
                }
            });
        });
    }

    /**
     * Enable/disable form elements (for loading state)
     * 
     * @param {HTMLElement} form - Form element
     * @param {boolean} disabled - True to disable, false to enable
     */
    setFormDisabled(form, disabled = true) {
        const elements = form.querySelectorAll('button, input, textarea, select');
        elements.forEach(element => {
            element.disabled = disabled;
            if (disabled) {
                element.classList.add('disabled');
            } else {
                element.classList.remove('disabled');
            }
        });
    }

    /**
     * Show form validation error
     * 
     * @param {HTMLElement|string} element - Input element or ID
     * @param {string} message - Error message
     */
    showFieldError(element, message) {
        if (typeof element === 'string') {
            element = document.getElementById(element);
        }

        if (!element) return;

        element.classList.add('is-invalid');
        
        // Find or create error message element
        let errorElement = element.nextElementSibling;
        if (!errorElement || !errorElement.classList.contains('invalid-feedback')) {
            errorElement = document.createElement('div');
            errorElement.className = 'invalid-feedback';
            element.parentNode.insertBefore(errorElement, element.nextSibling);
        }

        errorElement.textContent = message;
        errorElement.style.display = 'block';
    }

    /**
     * Clear form validation error
     * 
     * @param {HTMLElement|string} element - Input element or ID
     */
    clearFieldError(element) {
        if (typeof element === 'string') {
            element = document.getElementById(element);
        }

        if (!element) return;

        element.classList.remove('is-invalid');
        
        const errorElement = element.nextElementSibling;
        if (errorElement && errorElement.classList.contains('invalid-feedback')) {
            errorElement.style.display = 'none';
        }
    }

    /**
     * Format and display API error
     * Handles different error types appropriately
     * 
     * @param {Error|ApiError} error - Error object
     */
    handleError(error) {
        let message = 'An error occurred';

        if (error instanceof ApiError) {
            message = error.message;

            // Add additional context for different error types
            if (error.isNetworkError()) {
                this.error(message, 0); // Persistent
            } else if (error.isAuthError()) {
                this.error(message, 0); // Persistent
            } else {
                this.error(message);
            }
        } else {
            this.error(message);
        }

        console.error('Error:', error);
    }

    /**
     * Escape HTML special characters
     * Prevents XSS attacks
     * 
     * @param {string} text - Text to escape
     * @returns {string} Escaped text
     */
    escapeHtml(text) {
        const map = {
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#039;'
        };
        return text.replace(/[&<>"']/g, m => map[m]);
    }

    /**
     * Format currency value
     * 
     * @param {number} amount - Amount in dollars
     * @returns {string} Formatted currency string
     */
    formatCurrency(amount) {
        return new Intl.NumberFormat('en-US', {
            style: 'currency',
            currency: 'USD'
        }).format(amount);
    }

    /**
     * Format date value
     * 
     * @param {string|Date} date - Date string or Date object
     * @returns {string} Formatted date string
     */
    formatDate(date) {
        if (typeof date === 'string') {
            date = new Date(date);
        }
        return new Intl.DateTimeFormat('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric'
        }).format(date);
    }

    /**
     * Format datetime value
     * 
     * @param {string|Date} datetime - Datetime string or Date object
     * @returns {string} Formatted datetime string
     */
    formatDateTime(datetime) {
        if (typeof datetime === 'string') {
            datetime = new Date(datetime);
        }
        return new Intl.DateTimeFormat('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        }).format(datetime);
    }
}

// Create global instance
const ui = new UIManager();

// Freeze to prevent accidental modifications
Object.freeze(UIManager.prototype);
