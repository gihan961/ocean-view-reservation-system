# Ocean View Reservation System - Frontend

A responsive, user-friendly frontend for the Ocean View Reservation System built with pure HTML5, CSS3, and vanilla JavaScript (no frameworks).

## 📋 Overview

This frontend provides a complete web interface for managing hotel reservations. It includes authentication, reservation management, billing, and support features - all built with standard web technologies.

## 🎯 Features

### Authentication
- **User Registration** - Create new accounts with password validation
- **User Login** - Secure authentication with JWT tokens
- **Token Management** - Automatic token storage and expiration handling
- **Password Reset** - Reset forgotten passwords

### Dashboard
- **User Profile** - View and manage personal information
- **Reservation Statistics** - Overview of total, confirmed, pending, and cancelled reservations
- **Recent Reservations** - Quick view of latest bookings
- **Quick Actions** - Easy access to common tasks

### Reservations
- **Create Reservations** - Book new hotel stays with date and room selection
- **View Reservations** - Browse all user reservations with filtering and sorting
- **Manage Reservations** - Cancel reservations and view detailed information
- **Smart Pricing** - Real-time price calculation based on dates and room type
- **Room Selection** - Four room types: Standard, Deluxe, Suite, Ocean View Suite

### Billing
- **Invoice Viewing** - Access to all reservation invoices
- **Billing Summary** - Total spent, active, and completed reservations
- **Invoice Details** - Complete itemization of charges
- **Print & Download** - Print invoices or download as PDF

### Support
- **Help & FAQ** - Comprehensive help section with FAQs
- **Contact Support** - Send messages to support team
- **Troubleshooting** - Common issues and solutions
- **24/7 Support** - Access to support information anytime

## 📁 Project Structure

```
frontend/
├── pages/
│   ├── login.html              # Login page with authentication
│   ├── register.html           # User registration
│   ├── dashboard.html          # Main dashboard
│   ├── add-reservation.html    # Create new reservations
│   ├── view-reservation.html   # Manage existing reservations
│   ├── bill.html               # Billing and invoices
│   └── help.html               # Help and support
├── css/
│   ├── main.css                # Global styles and layout
│   ├── form.css                # Form elements and validation
│   └── dashboard.css           # Dashboard-specific styles
└── js/
    └── (utility scripts if needed)
```

## 🎨 Design

### Color Scheme
- **Primary** (#2c3e50): Dark blue-gray - headers and main actions
- **Secondary** (#3498db): Bright blue - links and accents
- **Success** (#27ae60): Green - confirmations and success
- **Danger** (#e74c3c): Red - errors and warnings
- **Light** (#ecf0f1): Light gray - backgrounds

### Responsive Design
- **Mobile** (< 640px): Single column layouts, touch-friendly buttons
- **Tablet** (640px - 1024px): Two column grids
- **Desktop** (> 1024px): Multi-column layouts with sidebar

### Accessibility
- Semantic HTML5 structure
- ARIA labels where appropriate
- Color contrast compliance
- Keyboard navigation support
- Form validation feedback

## 🔒 Security Features

### Authentication
- JWT token-based authentication
- Bearer token in Authorization header
- Token storage in localStorage (with "Remember Me") or sessionStorage
- Automatic redirect to login if token expired

### Data Protection
- HTTPS recommended for production
- Secure API communication
- Form input validation
- Password field masking

### Privacy
- No sensitive data in URLs
- Secure token handling
- User data encrypted in transit
- Compliance with data protection standards

## 📱 API Integration

### Base URL
```
http://localhost:8080/api
```

### Authentication Endpoints
```
POST   /api/auth/login           # User login
POST   /api/auth/register        # User registration
GET    /api/profile              # Get user profile
```

### Reservation Endpoints
```
GET    /api/reservations         # Get all user reservations
POST   /api/reservations         # Create new reservation
GET    /api/reservations/{id}    # Get reservation details
PUT    /api/reservations/{id}    # Update reservation
PUT    /api/reservations/{id}/cancel  # Cancel reservation
```

### Request/Response Format
All requests and responses use JSON format with Content-Type: application/json

### Error Handling
- HTTP status codes (200, 400, 401, 403, 404, 500)
- Error messages in JSON response
- User-friendly error alerts
- Automatic retry logic for network errors

## 🚀 Getting Started

### Prerequisites
- Modern web browser (Chrome, Firefox, Safari, Edge)
- Backend server running at `http://localhost:8080`
- CORS enabled on backend

### Installation

1. **Copy frontend files to web server**
   - Place the `frontend` folder in your web server's root directory
   - Or use a local development server

2. **Start a local server** (if testing locally)
   ```bash
   # Using Python 3
   python -m http.server 8000
   
   # Using Node.js with http-server
   npx http-server
   ```

3. **Access the application**
   ```
   http://localhost:8000/frontend/pages/login.html
   ```

### Configuration

Update API endpoints if backend is running on a different URL:
- Edit `const API_BASE_URL = 'http://localhost:8080/api'` in each page's script section

## 📖 Usage Guide

### Creating an Account
1. Click "Create an Account" on the login page
2. Fill in your details (first name, last name, email, phone)
3. Create a password (minimum 8 characters with uppercase, lowercase, and numbers)
4. Accept the terms and click "Create Account"
5. You'll be redirected to login

### Making a Reservation
1. Log in to your account
2. Click "New Reservation" or "Create Reservation"
3. Select check-in and check-out dates
4. Choose a room type (price updates automatically)
5. Enter number of guests
6. Provide guest information
7. Add special requests (optional)
8. Review total price and click "Create Reservation"

### Managing Reservations
1. Go to "My Reservations"
2. View all your reservations with filtering and sorting
3. Click "View Details" to see full reservation information
4. Click "Cancel" to cancel a confirmed reservation

### Viewing Billing
1. Go to "Billing & Invoices"
2. View billing summary and recent invoices
3. Click "View" on an invoice to see details
4. Click "Print Invoice" to print
5. Click "Download PDF" to save invoice

### Getting Help
1. Go to "Help & Support"
2. Browse FAQ by category
3. Contact support team using the contact form
4. Call support at (555) 123-4567

## 🔧 Customization

### Changing Colors
Edit CSS variables in `css/main.css`:
```css
:root {
  --color-primary: #2c3e50;
  --color-secondary: #3498db;
  /* ... other colors ... */
}
```

### Adding New Pages
1. Create new HTML file in `frontend/pages/`
2. Copy header and footer from existing page
3. Import CSS files
4. Add authentication check at page load
5. Implement page-specific functionality

### Modifying Room Types
Edit the ROOM_PRICES and ROOM_DESCRIPTIONS objects in `add-reservation.html`:
```javascript
const ROOM_PRICES = {
  'STANDARD': 100,
  'DELUXE': 150,
  // Add new room types here
};
```

## 📚 File Guide

### login.html
- User authentication
- Form validation
- Token storage
- Redirect to dashboard

### register.html
- New account creation
- Password strength validation
- Form validation
- Redirect to login

### dashboard.html
- Main user interface
- Statistics display
- Recent reservations
- Quick actions
- Data refresh every 5 minutes

### add-reservation.html
- Reservation form
- Date picker with validation
- Room selection with descriptions
- Real-time price calculation
- Guest information capture

### view-reservation.html
- List of all reservations
- Filtering by status
- Sorting options
- Detailed reservation view
- Cancel functionality

### bill.html
- Billing summary statistics
- Invoice list with table
- Invoice detail modal
- Print and download options
- Payment information

### help.html
- FAQ organized by category
- Expandable Q&A items
- Contact information
- Support contact form
- Topics quick links

### css/main.css
- Global styling
- Layout and grids
- Typography
- Colors and spacing
- Responsive design
- Print styles

### css/form.css
- Form element styling
- Input field styles
- Button styles
- Validation feedback
- Disabled states

### css/dashboard.css
- Dashboard layout
- Cards and components
- Status indicators
- Statistics widgets
- Pagination

## 🐛 Troubleshooting

### Login Issues
- Check internet connection
- Verify backend is running
- Clear browser cache and cookies
- Check email and password are correct

### Reservation Creation Issues
- Ensure check-out date is after check-in date
- Verify all required fields are filled
- Check room availability
- Try again if network error occurs

### Page Not Loading
- Refresh the page
- Clear browser cache
- Try different browser
- Check console for errors (F12)

### API Connection Issues
- Verify backend server is running
- Check API URL is correct
- Ensure CORS is enabled
- Check firewall/proxy settings

## 📞 Support

For technical support:
- Email: support@oceanview.com
- Phone: (555) 123-4567
- Hours: 24/7 Support Available

## 📄 License

This project is part of the Ocean View Reservation System and follows the same license.

## 🙏 Acknowledgments

Built with:
- Pure HTML5
- CSS3 with modern features
- Vanilla JavaScript (ES6+)
- Fetch API for backend communication
- Web Storage API for local data persistence

---

**Version**: 1.0.0  
**Last Updated**: 2024  
**Status**: Production Ready
