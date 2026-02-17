package com.oceanview.reservation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;
import java.util.List;

/**
 * DTO for Room Occupancy Report.
 * 
 * Provides comprehensive occupancy analytics:
 * - Overall occupancy percentage
 * - Occupancy by room type
 * - Daily occupancy rates
 * - Occupancy trends
 * - Vacant vs occupied rooms
 * - Average length of stay per room type
 * 
 * @author OceanView Dev Team
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomOccupancyReportDTO {

    @JsonProperty("report_period")
    private String reportPeriod;

    @JsonProperty("year_month")
    private YearMonth yearMonth;

    @JsonProperty("total_available_room_nights")
    private Long totalAvailableRoomNights;

    @JsonProperty("total_occupied_room_nights")
    private Long totalOccupiedRoomNights;

    @JsonProperty("total_vacant_room_nights")
    private Long totalVacantRoomNights;

    @JsonProperty("overall_occupancy_percentage")
    private Double overallOccupancyPercentage;

    @JsonProperty("average_occupancy_percentage")
    private Double averageOccupancyPercentage;

    @JsonProperty("total_rooms")
    private Long totalRooms;

    @JsonProperty("occupancy_by_room_type")
    private List<RoomTypeOccupancyDTO> occupancyByRoomType;

    @JsonProperty("daily_occupancy_breakdown")
    private List<DailyOccupancyDTO> dailyOccupancyBreakdown;

    @JsonProperty("highest_occupancy_date")
    private String highestOccupancyDate;

    @JsonProperty("highest_occupancy_percentage")
    private Double highestOccupancyPercentage;

    @JsonProperty("lowest_occupancy_date")
    private String lowestOccupancyDate;

    @JsonProperty("lowest_occupancy_percentage")
    private Double lowestOccupancyPercentage;

    @JsonProperty("average_length_of_stay_days")
    private Double averageLengthOfStayDays;

    @JsonProperty("occupancy_trend")
    private String occupancyTrend;

    /**
     * Inner DTO for room type occupancy breakdown.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RoomTypeOccupancyDTO {
        @JsonProperty("room_type")
        private String roomType;

        @JsonProperty("total_rooms")
        private Long totalRooms;

        @JsonProperty("occupied_nights")
        private Long occupiedNights;

        @JsonProperty("vacant_nights")
        private Long vacantNights;

        @JsonProperty("occupancy_percentage")
        private Double occupancyPercentage;

        @JsonProperty("reservations_count")
        private Long reservationsCount;

        @JsonProperty("average_length_of_stay")
        private Double averageLengthOfStay;

        @JsonProperty("status_distribution")
        private StatusDistributionDTO statusDistribution;
    }

    /**
     * Inner DTO for daily occupancy breakdown.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyOccupancyDTO {
        @JsonProperty("date")
        private String date;

        @JsonProperty("total_rooms")
        private Long totalRooms;

        @JsonProperty("occupied_rooms")
        private Long occupiedRooms;

        @JsonProperty("vacant_rooms")
        private Long vacantRooms;

        @JsonProperty("occupancy_percentage")
        private Double occupancyPercentage;

        @JsonProperty("maintenance_rooms")
        private Long maintenanceRooms;
    }

    /**
     * Inner DTO for status distribution.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StatusDistributionDTO {
        @JsonProperty("available")
        private Long available;

        @JsonProperty("occupied")
        private Long occupied;

        @JsonProperty("maintenance")
        private Long maintenance;

        @JsonProperty("reserved")
        private Long reserved;
    }
}
