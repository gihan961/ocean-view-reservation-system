package com.oceanview.reservation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * DTO for Revenue Report.
 * 
 * Provides comprehensive revenue analytics for a specific period:
 * - Total revenue generated
 * - Revenue by room type
 * - Revenue by status (completed, pending, cancelled)
 * - Average revenue per reservation
 * - Revenue growth trends
 * - Revenue by date (daily breakdown)
 * 
 * @author OceanView Dev Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueReportDTO {

    @JsonProperty("report_period")
    private String reportPeriod;

    @JsonProperty("year_month")
    private YearMonth yearMonth;

    @JsonProperty("total_revenue")
    private BigDecimal totalRevenue;

    @JsonProperty("confirmed_revenue")
    private BigDecimal confirmedRevenue;

    @JsonProperty("pending_revenue")
    private BigDecimal pendingRevenue;

    @JsonProperty("completed_revenue")
    private BigDecimal completedRevenue;

    @JsonProperty("cancelled_revenue")
    private BigDecimal cancelledRevenue;

    @JsonProperty("average_revenue_per_reservation")
    private BigDecimal averageRevenuePerReservation;

    @JsonProperty("average_revenue_per_night")
    private BigDecimal averageRevenuePerNight;

    @JsonProperty("total_nights_sold")
    private Long totalNightsSold;

    @JsonProperty("revenue_by_room_type")
    private List<RoomTypeRevenueDTO> revenueByRoomType;

    @JsonProperty("daily_revenue_breakdown")
    private List<DailyRevenueDTO> dailyRevenueBreakdown;

    @JsonProperty("revenue_growth_percentage")
    private Double revenueGrowthPercentage;

    @JsonProperty("top_performing_room_type")
    private String topPerformingRoomType;

    @JsonProperty("revenue_per_available_room")
    private BigDecimal revenuePerAvailableRoom;

    /**
     * Inner DTO for room type revenue breakdown.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RoomTypeRevenueDTO {
        @JsonProperty("room_type")
        private String roomType;

        @JsonProperty("revenue")
        private BigDecimal revenue;

        @JsonProperty("percentage_of_total")
        private Double percentageOfTotal;

        @JsonProperty("reservations_count")
        private Long reservationsCount;

        @JsonProperty("total_nights")
        private Long totalNights;

        @JsonProperty("average_price_per_night")
        private BigDecimal averagePricePerNight;
    }

    /**
     * Inner DTO for daily revenue breakdown.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyRevenueDTO {
        @JsonProperty("date")
        private String date;

        @JsonProperty("revenue")
        private BigDecimal revenue;

        @JsonProperty("reservations_count")
        private Long reservationsCount;

        @JsonProperty("average_reservation_value")
        private BigDecimal averageReservationValue;
    }
}
