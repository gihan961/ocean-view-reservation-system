package com.oceanview.reservation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;
import java.util.List;

/**
 * DTO for Monthly Reservations Report.
 * 
 * Provides comprehensive statistics about reservations for a specific month:
 * - Total reservations count
 * - Breakdown by status (pending, confirmed, checked-in, completed, cancelled)
 * - Total guests accommodated
 * - Reservation distribution by room type
 * - New vs returning guests
 * 
 * @author OceanView Dev Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyReservationReportDTO {

    @JsonProperty("report_period")
    private String reportPeriod;

    @JsonProperty("year_month")
    private YearMonth yearMonth;

    @JsonProperty("total_reservations")
    private Long totalReservations;

    @JsonProperty("total_guests")
    private Long totalGuests;

    @JsonProperty("average_reservation_duration_days")
    private Double averageReservationDurationDays;

    @JsonProperty("pending_count")
    private Long pendingCount;

    @JsonProperty("confirmed_count")
    private Long confirmedCount;

    @JsonProperty("checked_in_count")
    private Long checkedInCount;

    @JsonProperty("completed_count")
    private Long completedCount;

    @JsonProperty("cancelled_count")
    private Long cancelledCount;

    @JsonProperty("new_guests")
    private Long newGuestsCount;

    @JsonProperty("returning_guests")
    private Long returningGuestsCount;

    @JsonProperty("reservation_by_room_type")
    private List<RoomTypeBreakdownDTO> reservationByRoomType;

    @JsonProperty("occupancy_percentage")
    private Double occupancyPercentage;

    @JsonProperty("peak_booking_day")
    private String peakBookingDay;

    @JsonProperty("occupancy_trend")
    private String occupancyTrend;

    /**
     * Inner DTO for room type breakdown.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RoomTypeBreakdownDTO {
        @JsonProperty("room_type")
        private String roomType;

        @JsonProperty("reservations_count")
        private Long reservationsCount;

        @JsonProperty("percentage")
        private Double percentage;

        @JsonProperty("total_nights")
        private Long totalNights;
    }
}
