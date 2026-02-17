# STEP 13 - Reporting API Reference

**Last Updated**: February 16, 2026  
**Version**: 1.0  
**API Status**: ✅ Ready for Testing  

---

## Quick Start

### Base URL
```
http://localhost:8080/api/reports
```

### Authentication
```
Authorization: Bearer <YOUR_JWT_TOKEN>
Content-Type: application/json
```

### Required Role
```
ADMIN or STAFF
```

---

## 📋 Endpoint List

| # | Method | Endpoint | Description | Query Params |
|---|--------|----------|-------------|--------------|
| 1 | GET | `/reservations/monthly` | Monthly booking metrics | `month=yyyy-MM` |
| 2 | GET | `/revenue/monthly` | Revenue analytics | `month=yyyy-MM` |
| 3 | GET | `/occupancy/monthly` | Room utilization | `month=yyyy-MM` |
| 4 | GET | `/dashboard` | Combined dashboard | `month=yyyy-MM` (opt) |
| 5 | GET | `/current` | Current month dashboard | None |

---

## 🎯 Endpoint Details

### 1. Monthly Reservation Report
```
GET /api/reports/reservations/monthly?month=2026-02
```

**Purpose**: Track reservation volume and guest statistics

**Query Parameters**:
| Name | Type | Required | Format | Example |
|------|------|----------|--------|---------|
| month | String | Yes | yyyy-MM | 2026-02 |

**Response** (200 OK):
```json
{
  "report_period": "February 2026",
  "year_month": "2026-02",
  "total_reservations": 45,
  "total_guests": 89,
  "average_reservation_duration_days": 2.8,
  "pending_count": 5,
  "confirmed_count": 25,
  "checked_in_count": 10,
  "completed_count": 4,
  "cancelled_count": 1,
  "new_guests": 18,
  "returning_guests": 15,
  "reservation_by_room_type": [
    {
      "room_type": "DOUBLE",
      "reservations_count": 22,
      "percentage": 48.89,
      "total_nights": 65
    }
  ],
  "occupancy_percentage": 72.5,
  "peak_booking_day": "2026-02-14",
  "occupancy_trend": "HIGH"
}
```

**Error Responses**:
```
400 Bad Request - Invalid month format
401 Unauthorized - Missing/invalid token
403 Forbidden - Insufficient permissions
```

**cURL Example**:
```bash
curl -X GET \
  "http://localhost:8080/api/reports/reservations/monthly?month=2026-02" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 2. Revenue Report
```
GET /api/reports/revenue/monthly?month=2026-02
```

**Purpose**: Analyze revenue generation and trends

**Query Parameters**:
| Name | Type | Required | Format | Example |
|------|------|----------|--------|---------|
| month | String | Yes | yyyy-MM | 2026-02 |

**Response** (200 OK):
```json
{
  "report_period": "February 2026",
  "year_month": "2026-02",
  "total_revenue": 12450.50,
  "confirmed_revenue": 10200.00,
  "pending_revenue": 1850.50,
  "completed_revenue": 400.00,
  "cancelled_revenue": 0.00,
  "average_revenue_per_reservation": 276.68,
  "average_revenue_per_night": 189.55,
  "total_nights_sold": 65,
  "revenue_by_room_type": [
    {
      "room_type": "SUITE",
      "revenue": 5850.00,
      "percentage_of_total": 46.98,
      "reservations_count": 15,
      "total_nights": 48,
      "average_price_per_night": 121.88
    }
  ],
  "daily_revenue_breakdown": [
    {
      "date": "2026-02-01",
      "revenue": 450.00,
      "reservations_count": 2,
      "average_reservation_value": 225.00
    }
  ],
  "revenue_growth_percentage": 15.5,
  "top_performing_room_type": "SUITE",
  "revenue_per_available_room": 1562.56
}
```

**Error Responses**:
```
400 Bad Request - Invalid month format
401 Unauthorized - Missing/invalid token
403 Forbidden - Insufficient permissions
```

**cURL Example**:
```bash
curl -X GET \
  "http://localhost:8080/api/reports/revenue/monthly?month=2026-02" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 3. Room Occupancy Report
```
GET /api/reports/occupancy/monthly?month=2026-02
```

**Purpose**: Monitor room utilization and identify optimization opportunities

**Query Parameters**:
| Name | Type | Required | Format | Example |
|------|------|----------|--------|---------|
| month | String | Yes | yyyy-MM | 2026-02 |

**Response** (200 OK):
```json
{
  "report_period": "February 2026",
  "year_month": "2026-02",
  "total_available_room_nights": 280,
  "total_occupied_room_nights": 203,
  "total_vacant_room_nights": 77,
  "overall_occupancy_percentage": 72.5,
  "average_occupancy_percentage": 72.5,
  "total_rooms": 10,
  "occupancy_by_room_type": [
    {
      "room_type": "DOUBLE",
      "total_rooms": 5,
      "occupied_nights": 120,
      "vacant_nights": 20,
      "occupancy_percentage": 85.71,
      "reservations_count": 22,
      "average_length_of_stay": 5.45,
      "status_distribution": {
        "available": 1,
        "occupied": 3,
        "maintenance": 1,
        "reserved": 0
      }
    }
  ],
  "daily_occupancy_breakdown": [
    {
      "date": "2026-02-01",
      "total_rooms": 10,
      "occupied_rooms": 8,
      "vacant_rooms": 2,
      "occupancy_percentage": 80.0,
      "maintenance_rooms": 0
    }
  ],
  "highest_occupancy_date": "2026-02-14",
  "highest_occupancy_percentage": 100.0,
  "lowest_occupancy_date": "2026-02-03",
  "lowest_occupancy_percentage": 40.0,
  "average_length_of_stay_days": 2.8,
  "occupancy_trend": "INCREASING"
}
```

**Error Responses**:
```
400 Bad Request - Invalid month format
401 Unauthorized - Missing/invalid token
403 Forbidden - Insufficient permissions
```

**cURL Example**:
```bash
curl -X GET \
  "http://localhost:8080/api/reports/occupancy/monthly?month=2026-02" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 4. Combined Dashboard Report
```
GET /api/reports/dashboard?month=2026-02
```

**Purpose**: Get all three reports in one request

**Query Parameters**:
| Name | Type | Required | Format | Example | Default |
|------|------|----------|--------|---------|---------|
| month | String | No | yyyy-MM | 2026-02 | Current month |

**Response** (200 OK):
```json
{
  "report_period": "2026-02",
  "reservation": { /* MonthlyReservationReportDTO */ },
  "revenue": { /* RevenueReportDTO */ },
  "occupancy": { /* RoomOccupancyReportDTO */ }
}
```

**Error Responses**:
```
400 Bad Request - Invalid month format
401 Unauthorized - Missing/invalid token
403 Forbidden - Insufficient permissions
```

**cURL Example**:
```bash
curl -X GET \
  "http://localhost:8080/api/reports/dashboard?month=2026-02" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json"
```

---

### 5. Current Month Report
```
GET /api/reports/current
```

**Purpose**: Convenience endpoint for current month dashboard

**Query Parameters**: None

**Response** (200 OK):
```json
{
  "report_period": "2026-02",
  "reservation": { /* MonthlyReservationReportDTO */ },
  "revenue": { /* RevenueReportDTO */ },
  "occupancy": { /* RoomOccupancyReportDTO */ }
}
```

**Error Responses**:
```
401 Unauthorized - Missing/invalid token
403 Forbidden - Insufficient permissions
```

**cURL Example**:
```bash
curl -X GET \
  "http://localhost:8080/api/reports/current" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json"
```

---

## 📊 Data Type Reference

### MonthlyReservationReportDTO
```java
{
  "report_period": "February 2026",        // String - Human readable
  "year_month": "2026-02",                  // String - ISO format
  "total_reservations": 45,                 // Long
  "total_guests": 89,                       // Long
  "average_reservation_duration_days": 2.8, // Double
  "pending_count": 5,                       // Long
  "confirmed_count": 25,                    // Long
  "checked_in_count": 10,                   // Long
  "completed_count": 4,                     // Long
  "cancelled_count": 1,                     // Long
  "new_guests": 18,                         // Long
  "returning_guests": 15,                   // Long
  "reservation_by_room_type": [
    {
      "room_type": "DOUBLE",               // String
      "reservations_count": 22,            // Long
      "percentage": 48.89,                 // Double (0-100)
      "total_nights": 65                   // Long
    }
  ],
  "occupancy_percentage": 72.5,            // Double (0-100)
  "peak_booking_day": "2026-02-14",        // String (YYYY-MM-DD)
  "occupancy_trend": "HIGH"                // String (VERY_HIGH, HIGH, MEDIUM, LOW)
}
```

### RevenueReportDTO
```java
{
  "report_period": "February 2026",
  "year_month": "2026-02",
  "total_revenue": 12450.50,               // BigDecimal
  "confirmed_revenue": 10200.00,           // BigDecimal
  "pending_revenue": 1850.50,              // BigDecimal
  "completed_revenue": 400.00,             // BigDecimal
  "cancelled_revenue": 0.00,               // BigDecimal
  "average_revenue_per_reservation": 276.68, // BigDecimal
  "average_revenue_per_night": 189.55,    // BigDecimal
  "total_nights_sold": 65,                 // Long
  "revenue_by_room_type": [
    {
      "room_type": "SUITE",
      "revenue": 5850.00,                  // BigDecimal
      "percentage_of_total": 46.98,        // Double (0-100)
      "reservations_count": 15,            // Long
      "total_nights": 48,                  // Long
      "average_price_per_night": 121.88    // BigDecimal
    }
  ],
  "daily_revenue_breakdown": [
    {
      "date": "2026-02-01",
      "revenue": 450.00,                   // BigDecimal
      "reservations_count": 2,             // Long
      "average_reservation_value": 225.00  // BigDecimal
    }
  ],
  "revenue_growth_percentage": 15.5,       // Double (percent)
  "top_performing_room_type": "SUITE",     // String
  "revenue_per_available_room": 1562.56    // BigDecimal (RevPAR)
}
```

### RoomOccupancyReportDTO
```java
{
  "report_period": "February 2026",
  "year_month": "2026-02",
  "total_available_room_nights": 280,     // Long
  "total_occupied_room_nights": 203,      // Long
  "total_vacant_room_nights": 77,         // Long
  "overall_occupancy_percentage": 72.5,   // Double (0-100)
  "average_occupancy_percentage": 72.5,   // Double (0-100)
  "total_rooms": 10,                      // Long
  "occupancy_by_room_type": [
    {
      "room_type": "DOUBLE",
      "total_rooms": 5,                   // Long
      "occupied_nights": 120,             // Long
      "vacant_nights": 20,                // Long
      "occupancy_percentage": 85.71,      // Double (0-100)
      "reservations_count": 22,           // Long
      "average_length_of_stay": 5.45,     // Double
      "status_distribution": {
        "available": 1,                   // Long
        "occupied": 3,                    // Long
        "maintenance": 1,                 // Long
        "reserved": 0                     // Long
      }
    }
  ],
  "daily_occupancy_breakdown": [
    {
      "date": "2026-02-01",
      "total_rooms": 10,                  // Long
      "occupied_rooms": 8,                // Long
      "vacant_rooms": 2,                  // Long
      "occupancy_percentage": 80.0,       // Double (0-100)
      "maintenance_rooms": 0              // Long
    }
  ],
  "highest_occupancy_date": "2026-02-14",
  "highest_occupancy_percentage": 100.0,  // Double (0-100)
  "lowest_occupancy_date": "2026-02-03",
  "lowest_occupancy_percentage": 40.0,    // Double (0-100)
  "average_length_of_stay_days": 2.8,     // Double
  "occupancy_trend": "INCREASING"         // String (INCREASING, STABLE, DECREASING)
}
```

---

## 🔒 HTTP Status Codes

| Code | Meaning | Cause |
|------|---------|-------|
| 200 | OK | Report generated successfully |
| 400 | Bad Request | Invalid month format (not yyyy-MM) |
| 401 | Unauthorized | Missing or invalid JWT token |
| 403 | Forbidden | User lacks ADMIN/STAFF role |
| 500 | Server Error | Database connection or calculation error |

---

## 🧪 Testing with Tools

### Using cURL
```bash
# Set variables
TOKEN="your_jwt_token_here"
MONTH="2026-02"

# Test all endpoints
curl -X GET "http://localhost:8080/api/reports/reservations/monthly?month=$MONTH" \
  -H "Authorization: Bearer $TOKEN"

curl -X GET "http://localhost:8080/api/reports/revenue/monthly?month=$MONTH" \
  -H "Authorization: Bearer $TOKEN"

curl -X GET "http://localhost:8080/api/reports/occupancy/monthly?month=$MONTH" \
  -H "Authorization: Bearer $TOKEN"

curl -X GET "http://localhost:8080/api/reports/dashboard?month=$MONTH" \
  -H "Authorization: Bearer $TOKEN"

curl -X GET "http://localhost:8080/api/reports/current" \
  -H "Authorization: Bearer $TOKEN"
```

### Using Postman
1. Create collection "Ocean View Reports"
2. Add 5 requests (one for each endpoint)
3. Set Authorization:
   - Type: Bearer Token
   - Token: `{{jwt_token}}`
4. Set Headers:
   - Content-Type: application/json
5. Add month parameter to query string
6. Send requests

### Using JavaScript/Fetch
```javascript
// Get JWT token first (from login)
const token = localStorage.getItem('authToken');

// Fetch monthly reservation report
async function getReservationReport(month) {
  try {
    const response = await fetch(
      `http://localhost:8080/api/reports/reservations/monthly?month=${month}`,
      {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      }
    );
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    
    const report = await response.json();
    console.log('Reservation Report:', report);
    return report;
  } catch (error) {
    console.error('Error fetching report:', error);
  }
}

// Usage
getReservationReport('2026-02');
```

---

## 📋 Field Reference by Report Type

### Reservation Report Fields
| Field | Type | Description |
|-------|------|-------------|
| total_reservations | Long | Count of all reservations |
| pending_count | Long | Reservations awaiting confirmation |
| confirmed_count | Long | Confirmed reservations |
| checked_in_count | Long | Guests currently checked in |
| completed_count | Long | Finished reservations |
| cancelled_count | Long | Cancelled reservations |
| occupancy_trend | String | VERY_HIGH \| HIGH \| MEDIUM \| LOW |

### Revenue Report Fields
| Field | Type | Description |
|-------|------|-------------|
| total_revenue | BigDecimal | Total USD earned |
| confirmed_revenue | BigDecimal | Revenue from confirmed reservations |
| average_revenue_per_reservation | BigDecimal | Mean reservation value |
| average_revenue_per_night | BigDecimal | Mean nightly rate |
| revenue_growth_percentage | Double | Month-over-month change (%) |
| revenue_per_available_room | BigDecimal | RevPAR - Strategic metric |

### Occupancy Report Fields
| Field | Type | Description |
|-------|------|-------------|
| overall_occupancy_percentage | Double | Room utilization % |
| total_occupied_room_nights | Long | Room nights used |
| total_vacant_room_nights | Long | Room nights unused |
| average_length_of_stay_days | Double | Mean stay duration |
| occupancy_trend | String | INCREASING \| STABLE \| DECREASING |

---

## 📈 Common Analysis Patterns

### Track Revenue Trend
```bash
# Get reports for multiple months
for month in "2026-01" "2026-02" "2026-03"; do
  curl -X GET "http://localhost:8080/api/reports/revenue/monthly?month=$month" \
    -H "Authorization: Bearer TOKEN"
done
# Compare revenue_growth_percentage field
```

### Identify Underperforming Room Types
```bash
# Get occupancy report
curl -X GET "http://localhost:8080/api/reports/occupancy/monthly?month=2026-02" \
  -H "Authorization: Bearer TOKEN"
# Check occupancy_by_room_type -> occupancy_percentage
# Rooms below 50% occupancy need pricing/marketing adjustment
```

### Plan Maintenance
```bash
# Get occupancy report
curl -X GET "http://localhost:8080/api/reports/occupancy/monthly?month=2026-02" \
  -H "Authorization: Bearer TOKEN"
# Look at lowest_occupancy_percentage and lowest_occupancy_date
# Schedule maintenance during low occupancy periods
```

### Forecast Capacity
```bash
# Get daily breakdown from occupancy report
curl -X GET "http://localhost:8080/api/reports/occupancy/monthly?month=2026-02" \
  -H "Authorization: Bearer TOKEN"
# Check daily_occupancy_breakdown for peak periods
# Plan staffing and resources accordingly
```

---

## 🔗 Integration Example

```javascript
// Complete example: Display reports on dashboard

class ReportsAPI {
  constructor(baseUrl, token) {
    this.baseUrl = baseUrl;
    this.token = token;
  }

  async getMonthlyReports(month) {
    const headers = {
      'Authorization': `Bearer ${this.token}`,
      'Content-Type': 'application/json'
    };

    try {
      const [reservationRes, revenueRes, occupancyRes] = await Promise.all([
        fetch(`${this.baseUrl}/reservations/monthly?month=${month}`, { headers }),
        fetch(`${this.baseUrl}/revenue/monthly?month=${month}`, { headers }),
        fetch(`${this.baseUrl}/occupancy/monthly?month=${month}`, { headers })
      ]);

      return {
        reservation: await reservationRes.json(),
        revenue: await revenueRes.json(),
        occupancy: await occupancyRes.json()
      };
    } catch (error) {
      console.error('Failed to fetch reports:', error);
      throw error;
    }
  }
}

// Usage
const reportsAPI = new ReportsAPI(
  'http://localhost:8080/api/reports',
  localStorage.getItem('authToken')
);

const reports = await reportsAPI.getMonthlyReports('2026-02');
displayDashboard(reports);
```

---

## 📞 Support

For API documentation questions:
- See STEP_13_REPORTING_GUIDE.md for detailed implementation guide
- See STEP_13_IMPLEMENTATION_SUMMARY.md for technical details
- Check troubleshooting section for common issues

---

**API Reference Version**: 1.0  
**Last Updated**: February 16, 2026  
**Status**: ✅ READY FOR INTEGRATION
