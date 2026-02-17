package com.oceanview.reservation.controller;

import com.oceanview.reservation.dto.MonthlyReservationReportDTO;
import com.oceanview.reservation.dto.RevenueReportDTO;
import com.oceanview.reservation.dto.RoomOccupancyReportDTO;
import com.oceanview.reservation.service.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

/**
 * REST Controller for Business Analytics and Reporting.
 * 
 * Provides API endpoints for:
 * - Monthly Reservation Reports: Track reservation volume and guest metrics
 * - Revenue Reports: Analyze revenue generation and trends
 * - Room Occupancy Reports: Monitor room utilization rates
 * 
 * All endpoints require ADMIN or STAFF role authorization.
 * 
 * API Base Path: /api/reports
 * 
 * @author OceanView Dev Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportingController {

    private final ReportingService reportingService;

    /**
     * Generate monthly reservation report for a specific month.
     * 
     * Provides comprehensive reservation statistics including:
     * - Total reservations count
     * - Breakdown by status (pending, confirmed, checked-in, completed, cancelled)
     * - Guest metrics (new vs returning)
     * - Room type distribution
     * - Occupancy percentage
     * 
     * @param yearMonth The month to generate report for (format: yyyy-MM, e.g., 2026-02)
     * @return MonthlyReservationReportDTO with comprehensive metrics
     * @throws BadRequestException if yearMonth format is invalid
     * 
     * Example: GET /api/reports/reservations/monthly?month=2026-02
     */
    @GetMapping("/reservations/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<MonthlyReservationReportDTO> getMonthlyReservationReport(
            @RequestParam(name = "month")
            @DateTimeFormat(pattern = "yyyy-MM")
            YearMonth yearMonth) {
        
        MonthlyReservationReportDTO report = reportingService.generateMonthlyReservationReport(yearMonth);
        return ResponseEntity.ok(report);
    }

    /**
     * Generate revenue report for a specific month.
     * 
     * Provides detailed revenue analytics including:
     * - Total revenue by reservation status
     * - Average revenue per reservation and per night
     * - Revenue breakdown by room type
     * - Daily revenue breakdown
     * - Revenue growth percentage
     * - Top performing room types
     * 
     * @param yearMonth The month to generate report for (format: yyyy-MM, e.g., 2026-02)
     * @return RevenueReportDTO with comprehensive revenue metrics
     * @throws BadRequestException if yearMonth format is invalid
     * 
     * Example: GET /api/reports/revenue/monthly?month=2026-02
     */
    @GetMapping("/revenue/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<RevenueReportDTO> getMonthlyRevenueReport(
            @RequestParam(name = "month")
            @DateTimeFormat(pattern = "yyyy-MM")
            YearMonth yearMonth) {
        
        RevenueReportDTO report = reportingService.generateRevenueReport(yearMonth);
        return ResponseEntity.ok(report);
    }

    /**
     * Generate room occupancy report for a specific month.
     * 
     * Provides detailed occupancy analytics including:
     * - Overall occupancy percentage
     * - Occupancy breakdown by room type
     * - Daily occupancy rates
     * - Peak and lowest occupancy dates
     * - Average length of stay
     * - Occupancy trends
     * 
     * @param yearMonth The month to generate report for (format: yyyy-MM, e.g., 2026-02)
     * @return RoomOccupancyReportDTO with comprehensive occupancy metrics
     * @throws BadRequestException if yearMonth format is invalid
     * 
     * Example: GET /api/reports/occupancy/monthly?month=2026-02
     */
    @GetMapping("/occupancy/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<RoomOccupancyReportDTO> getMonthlyOccupancyReport(
            @RequestParam(name = "month")
            @DateTimeFormat(pattern = "yyyy-MM")
            YearMonth yearMonth) {
        
        RoomOccupancyReportDTO report = reportingService.generateRoomOccupancyReport(yearMonth);
        return ResponseEntity.ok(report);
    }

    /**
     * Generate comprehensive dashboard report combining all three report types.
     * 
     * Provides a unified view of:
     * - Reservation metrics
     * - Revenue metrics
     * - Occupancy metrics
     * 
     * Useful for executive dashboards and quick overview pages.
     * 
     * @param yearMonth The month to generate report for (format: yyyy-MM, e.g., 2026-02)
     * @return CompositeReportDTO containing all three report types
     * 
     * Example: GET /api/reports/dashboard?month=2026-02
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<?> getDashboardReport(
            @RequestParam(name = "month", required = false)
            @DateTimeFormat(pattern = "yyyy-MM")
            YearMonth yearMonth) {
        
        // If no month provided, use current month
        if (yearMonth == null) {
            yearMonth = YearMonth.now();
        }

        // Generate all three reports
        MonthlyReservationReportDTO reservationReport = reportingService.generateMonthlyReservationReport(yearMonth);
        RevenueReportDTO revenueReport = reportingService.generateRevenueReport(yearMonth);
        RoomOccupancyReportDTO occupancyReport = reportingService.generateRoomOccupancyReport(yearMonth);

        // Return combined response
        return ResponseEntity.ok(new Object() {
            public final MonthlyReservationReportDTO reservation = reservationReport;
            public final RevenueReportDTO revenue = revenueReport;
            public final RoomOccupancyReportDTO occupancy = occupancyReport;
            public final String reportPeriod = yearMonth.toString();
        });
    }

    /**
     * Get current month report (convenience endpoint).
     * 
     * Automatically generates reports for the current month.
     * 
     * @return CompositeReportDTO for current month
     * 
     * Example: GET /api/reports/current
     */
    @GetMapping("/current")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<?> getCurrentReport() {
        return getDashboardReport(YearMonth.now());
    }
}
