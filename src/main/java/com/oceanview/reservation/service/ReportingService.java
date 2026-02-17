package com.oceanview.reservation.service;

import com.oceanview.reservation.dto.MonthlyReservationReportDTO;
import com.oceanview.reservation.dto.RevenueReportDTO;
import com.oceanview.reservation.dto.RoomOccupancyReportDTO;
import com.oceanview.reservation.model.Reservation;
import com.oceanview.reservation.model.Room;
import com.oceanview.reservation.repository.ReservationRepository;
import com.oceanview.reservation.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Reporting Service for generating comprehensive business analytics reports.
 * 
 * Provides:
 * - Monthly Reservation Reports: Tracks reservations volume, guest metrics, room type distribution
 * - Revenue Reports: Calculates total revenue, breakdown by room type and status
 * - Room Occupancy Reports: Analyzes occupancy rates, room utilization, length of stay
 * 
 * @author OceanView Dev Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportingService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    /**
     * Generates comprehensive monthly reservation report for a specific month.
     * 
     * @param yearMonth The year and month for the report
     * @return MonthlyReservationReportDTO with comprehensive reservation metrics
     */
    public MonthlyReservationReportDTO generateMonthlyReservationReport(YearMonth yearMonth) {
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // Fetch all reservations in the month
        List<Reservation> reservations = reservationRepository.findAll().stream()
                .filter(r -> {
                    LocalDate checkIn = r.getCheckInDate();
                    LocalDate checkOut = r.getCheckOutDate();
                    return !(checkIn.isAfter(endDate) || checkOut.isBefore(startDate));
                })
                .collect(Collectors.toList());

        // Calculate basic metrics
        long totalReservations = reservations.size();
        long totalGuests = reservations.stream()
                .mapToLong(Reservation::getNumberOfGuests)
                .sum();

        // Calculate average reservation duration
        double avgDuration = reservations.isEmpty() ? 0 :
                reservations.stream()
                        .mapToLong(r -> ChronoUnit.DAYS.between(r.getCheckInDate(), r.getCheckOutDate()))
                        .average()
                        .orElse(0);

        // Count by status
        long pendingCount = countByStatus(reservations, "PENDING");
        long confirmedCount = countByStatus(reservations, "CONFIRMED");
        long checkedInCount = countByStatus(reservations, "CHECKED_IN");
        long completedCount = countByStatus(reservations, "COMPLETED");
        long cancelledCount = countByStatus(reservations, "CANCELLED");

        // Calculate new vs returning guests
        Set<String> uniqueGuests = reservations.stream()
                .map(Reservation::getGuestEmail)
                .collect(Collectors.toSet());
        long newGuestsCount = uniqueGuests.size(); // Simplified - full implementation would check history

        long returningGuestsCount = calculateReturningGuests(reservations);

        // Room type breakdown
        List<MonthlyReservationReportDTO.RoomTypeBreakdownDTO> roomTypeBreakdown =
                calculateRoomTypeBreakdown(reservations, totalReservations);

        // Calculate occupancy percentage
        List<Room> allRooms = roomRepository.findAll();
        double totalRoomNights = allRooms.size() * ChronoUnit.DAYS.between(startDate, endDate);
        double occupiedRoomNights = reservations.stream()
                .mapToDouble(r -> ChronoUnit.DAYS.between(
                        r.getCheckInDate().isBefore(startDate) ? startDate : r.getCheckInDate(),
                        r.getCheckOutDate().isAfter(endDate) ? endDate : r.getCheckOutDate()
                ))
                .sum();
        double occupancyPercentage = totalRoomNights > 0 ? (occupiedRoomNights / totalRoomNights) * 100 : 0;

        return MonthlyReservationReportDTO.builder()
                .reportPeriod(yearMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")))
                .yearMonth(yearMonth)
                .totalReservations(totalReservations)
                .totalGuests(totalGuests)
                .averageReservationDurationDays(avgDuration)
                .pendingCount(pendingCount)
                .confirmedCount(confirmedCount)
                .checkedInCount(checkedInCount)
                .completedCount(completedCount)
                .cancelledCount(cancelledCount)
                .newGuestsCount(newGuestsCount)
                .returningGuestsCount(returningGuestsCount)
                .reservationByRoomType(roomTypeBreakdown)
                .occupancyPercentage(Math.round(occupancyPercentage * 100.0) / 100.0)
                .peakBookingDay(calculatePeakBookingDay(reservations))
                .occupancyTrend(calculateTrend(occupancyPercentage))
                .build();
    }

    /**
     * Generates comprehensive revenue report for a specific month.
     * 
     * @param yearMonth The year and month for the report
     * @return RevenueReportDTO with detailed revenue metrics
     */
    public RevenueReportDTO generateRevenueReport(YearMonth yearMonth) {
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();

        // Fetch all reservations in the month
        List<Reservation> reservations = reservationRepository.findAll().stream()
                .filter(r -> {
                    LocalDate checkIn = r.getCheckInDate();
                    LocalDate checkOut = r.getCheckOutDate();
                    return !(checkIn.isAfter(endDate) || checkOut.isBefore(startDate));
                })
                .collect(Collectors.toList());

        // Calculate revenue by status
        BigDecimal totalRevenue = reservations.stream()
                .map(Reservation::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal confirmedRevenue = filterByStatus(reservations, "CONFIRMED").stream()
                .map(Reservation::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingRevenue = filterByStatus(reservations, "PENDING").stream()
                .map(Reservation::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal completedRevenue = filterByStatus(reservations, "COMPLETED").stream()
                .map(Reservation::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal cancelledRevenue = filterByStatus(reservations, "CANCELLED").stream()
                .map(Reservation::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate averages
        BigDecimal avgRevenuePerReservation = reservations.isEmpty() ? BigDecimal.ZERO :
                totalRevenue.divide(BigDecimal.valueOf(reservations.size()), 2, RoundingMode.HALF_UP);

        // Calculate total nights sold
        long totalNightsSold = reservations.stream()
                .mapToLong(r -> ChronoUnit.DAYS.between(r.getCheckInDate(), r.getCheckOutDate()))
                .sum();

        BigDecimal avgRevenuePerNight = totalNightsSold > 0 ?
                totalRevenue.divide(BigDecimal.valueOf(totalNightsSold), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;

        // Revenue by room type
        List<RevenueReportDTO.RoomTypeRevenueDTO> roomTypeRevenue =
                calculateRoomTypeRevenue(reservations, totalRevenue);

        // Daily revenue breakdown
        List<RevenueReportDTO.DailyRevenueDTO> dailyRevenue =
                calculateDailyRevenue(reservations, startDate, endDate);

        // Calculate revenue growth (simplified - compares to previous month)
        double revenueGrowth = 0;
        YearMonth previousMonth = yearMonth.minusMonths(1);
        RevenueReportDTO previousMonthReport = generateRevenueReport(previousMonth);
        if (previousMonthReport.getTotalRevenue().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal growth = totalRevenue.subtract(previousMonthReport.getTotalRevenue());
            revenueGrowth = growth.doubleValue() / previousMonthReport.getTotalRevenue().doubleValue() * 100;
        }

        // Find top performing room type
        String topRoomType = roomTypeRevenue.isEmpty() ? "N/A" :
                roomTypeRevenue.stream()
                        .max(Comparator.comparing(RevenueReportDTO.RoomTypeRevenueDTO::getRevenue))
                        .map(RevenueReportDTO.RoomTypeRevenueDTO::getRoomType)
                        .orElse("N/A");

        // Revenue per available room (simple calculation)
        List<Room> allRooms = roomRepository.findAll();
        BigDecimal revenuePerAvailableRoom = allRooms.isEmpty() ? BigDecimal.ZERO :
                totalRevenue.divide(BigDecimal.valueOf(allRooms.size()), 2, RoundingMode.HALF_UP);

        return RevenueReportDTO.builder()
                .reportPeriod(yearMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")))
                .yearMonth(yearMonth)
                .totalRevenue(totalRevenue)
                .confirmedRevenue(confirmedRevenue)
                .pendingRevenue(pendingRevenue)
                .completedRevenue(completedRevenue)
                .cancelledRevenue(cancelledRevenue)
                .averageRevenuePerReservation(avgRevenuePerReservation)
                .averageRevenuePerNight(avgRevenuePerNight)
                .totalNightsSold(totalNightsSold)
                .revenueByRoomType(roomTypeRevenue)
                .dailyRevenueBreakdown(dailyRevenue)
                .revenueGrowthPercentage(Math.round(revenueGrowth * 100.0) / 100.0)
                .topPerformingRoomType(topRoomType)
                .revenuePerAvailableRoom(revenuePerAvailableRoom)
                .build();
    }

    /**
     * Generates comprehensive room occupancy report for a specific month.
     * 
     * @param yearMonth The year and month for the report
     * @return RoomOccupancyReportDTO with detailed occupancy metrics
     */
    public RoomOccupancyReportDTO generateRoomOccupancyReport(YearMonth yearMonth) {
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        long daysInMonth = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        // Fetch all reservations and rooms
        List<Reservation> reservations = reservationRepository.findAll();
        List<Room> allRooms = roomRepository.findAll();

        // Calculate total available room nights
        long totalAvailableRoomNights = allRooms.size() * daysInMonth;

        // Calculate occupied room nights
        long occupiedRoomNights = reservations.stream()
                .filter(r -> {
                    LocalDate checkIn = r.getCheckInDate();
                    LocalDate checkOut = r.getCheckOutDate();
                    return !(checkIn.isAfter(endDate) || checkOut.isBefore(startDate));
                })
                .mapToLong(r -> {
                    LocalDate adjustedCheckIn = r.getCheckInDate().isBefore(startDate) ? startDate : r.getCheckInDate();
                    LocalDate adjustedCheckOut = r.getCheckOutDate().isAfter(endDate) ? endDate : r.getCheckOutDate();
                    return ChronoUnit.DAYS.between(adjustedCheckIn, adjustedCheckOut);
                })
                .sum();

        long vacantRoomNights = totalAvailableRoomNights - occupiedRoomNights;
        double overallOccupancyPercentage = totalAvailableRoomNights > 0 ?
                (occupiedRoomNights * 100.0) / totalAvailableRoomNights : 0;

        // Occupancy by room type
        List<RoomOccupancyReportDTO.RoomTypeOccupancyDTO> occupancyByRoomType =
                calculateOccupancyByRoomType(allRooms, reservations, startDate, endDate, daysInMonth);

        // Daily occupancy breakdown
        List<RoomOccupancyReportDTO.DailyOccupancyDTO> dailyOccupancy =
                calculateDailyOccupancy(allRooms, reservations, startDate, endDate);

        // Find highest and lowest occupancy dates
        Optional<RoomOccupancyReportDTO.DailyOccupancyDTO> highestDay =
                dailyOccupancy.stream()
                        .max(Comparator.comparing(RoomOccupancyReportDTO.DailyOccupancyDTO::getOccupancyPercentage));

        Optional<RoomOccupancyReportDTO.DailyOccupancyDTO> lowestDay =
                dailyOccupancy.stream()
                        .min(Comparator.comparing(RoomOccupancyReportDTO.DailyOccupancyDTO::getOccupancyPercentage));

        // Calculate average length of stay
        double avgLengthOfStay = reservations.isEmpty() ? 0 :
                reservations.stream()
                        .mapToLong(r -> ChronoUnit.DAYS.between(r.getCheckInDate(), r.getCheckOutDate()))
                        .average()
                        .orElse(0);

        return RoomOccupancyReportDTO.builder()
                .reportPeriod(yearMonth.format(java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy")))
                .yearMonth(yearMonth)
                .totalAvailableRoomNights(totalAvailableRoomNights)
                .totalOccupiedRoomNights(occupiedRoomNights)
                .totalVacantRoomNights(vacantRoomNights)
                .overallOccupancyPercentage(Math.round(overallOccupancyPercentage * 100.0) / 100.0)
                .averageOccupancyPercentage(Math.round(overallOccupancyPercentage * 100.0) / 100.0)
                .totalRooms((long) allRooms.size())
                .occupancyByRoomType(occupancyByRoomType)
                .dailyOccupancyBreakdown(dailyOccupancy)
                .highestOccupancyDate(highestDay.map(RoomOccupancyReportDTO.DailyOccupancyDTO::getDate).orElse("N/A"))
                .highestOccupancyPercentage(highestDay.map(RoomOccupancyReportDTO.DailyOccupancyDTO::getOccupancyPercentage).orElse(0.0))
                .lowestOccupancyDate(lowestDay.map(RoomOccupancyReportDTO.DailyOccupancyDTO::getDate).orElse("N/A"))
                .lowestOccupancyPercentage(lowestDay.map(RoomOccupancyReportDTO.DailyOccupancyDTO::getOccupancyPercentage).orElse(0.0))
                .averageLengthOfStayDays(Math.round(avgLengthOfStay * 100.0) / 100.0)
                .occupancyTrend(calculateOccupancyTrend(dailyOccupancy))
                .build();
    }

    // ==================== Helper Methods ====================

    private long countByStatus(List<Reservation> reservations, String status) {
        return reservations.stream()
                .filter(r -> r.getStatus().name().equals(status))
                .count();
    }

    private List<Reservation> filterByStatus(List<Reservation> reservations, String status) {
        return reservations.stream()
                .filter(r -> r.getStatus().name().equals(status))
                .collect(Collectors.toList());
    }

    private long calculateReturningGuests(List<Reservation> reservations) {
        Map<String, Long> guestCounts = reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getGuestEmail, Collectors.counting()));
        return guestCounts.values().stream()
                .filter(count -> count > 1)
                .count();
    }

    private List<MonthlyReservationReportDTO.RoomTypeBreakdownDTO> calculateRoomTypeBreakdown(
            List<Reservation> reservations, long totalReservations) {
        return reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getRoom().getRoomType()))
                .entrySet().stream()
                .map(entry -> {
                    List<Reservation> roomTypeReservations = entry.getValue();
                    long count = roomTypeReservations.size();
                    long totalNights = roomTypeReservations.stream()
                            .mapToLong(r -> ChronoUnit.DAYS.between(r.getCheckInDate(), r.getCheckOutDate()))
                            .sum();
                    return MonthlyReservationReportDTO.RoomTypeBreakdownDTO.builder()
                            .roomType(entry.getKey())
                            .reservationsCount(count)
                            .percentage(totalReservations > 0 ? (count * 100.0) / totalReservations : 0)
                            .totalNights(totalNights)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private String calculatePeakBookingDay(List<Reservation> reservations) {
        return reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getCheckInDate, Collectors.counting()))
                .entrySet().stream()
                .max(Comparator.comparing(Map.Entry::getValue))
                .map(entry -> entry.getKey().toString())
                .orElse("N/A");
    }

    private String calculateTrend(double percentage) {
        if (percentage >= 80) return "VERY_HIGH";
        if (percentage >= 60) return "HIGH";
        if (percentage >= 40) return "MEDIUM";
        return "LOW";
    }

    private List<RevenueReportDTO.RoomTypeRevenueDTO> calculateRoomTypeRevenue(
            List<Reservation> reservations, BigDecimal totalRevenue) {
        return reservations.stream()
                .collect(Collectors.groupingBy(r -> r.getRoom().getRoomType()))
                .entrySet().stream()
                .map(entry -> {
                    List<Reservation> roomTypeReservations = entry.getValue();
                    BigDecimal revenue = roomTypeReservations.stream()
                            .map(Reservation::getTotalPrice)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    long count = roomTypeReservations.size();
                    long totalNights = roomTypeReservations.stream()
                            .mapToLong(r -> ChronoUnit.DAYS.between(r.getCheckInDate(), r.getCheckOutDate()))
                            .sum();
                    BigDecimal avgPrice = totalNights > 0 ?
                            revenue.divide(BigDecimal.valueOf(totalNights), 2, RoundingMode.HALF_UP) :
                            BigDecimal.ZERO;
                    return RevenueReportDTO.RoomTypeRevenueDTO.builder()
                            .roomType(entry.getKey())
                            .revenue(revenue)
                            .percentageOfTotal(totalRevenue.compareTo(BigDecimal.ZERO) > 0 ?
                                    (revenue.doubleValue() / totalRevenue.doubleValue()) * 100 : 0)
                            .reservationsCount(count)
                            .totalNights(totalNights)
                            .averagePricePerNight(avgPrice)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<RevenueReportDTO.DailyRevenueDTO> calculateDailyRevenue(
            List<Reservation> reservations, LocalDate startDate, LocalDate endDate) {
        List<RevenueReportDTO.DailyRevenueDTO> dailyRevenue = new ArrayList<>();
        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {
            final LocalDate date = currentDate;
            List<Reservation> dayReservations = reservations.stream()
                    .filter(r -> {
                        LocalDate checkIn = r.getCheckInDate();
                        LocalDate checkOut = r.getCheckOutDate();
                        return !checkIn.isAfter(date) && !checkOut.isBefore(date);
                    })
                    .collect(Collectors.toList());

            BigDecimal dailyTotal = dayReservations.stream()
                    .map(Reservation::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            long count = dayReservations.size();
            BigDecimal avgValue = count > 0 ?
                    dailyTotal.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;

            dailyRevenue.add(RevenueReportDTO.DailyRevenueDTO.builder()
                    .date(date.toString())
                    .revenue(dailyTotal)
                    .reservationsCount(count)
                    .averageReservationValue(avgValue)
                    .build());

            currentDate = currentDate.plusDays(1);
        }

        return dailyRevenue;
    }

    private List<RoomOccupancyReportDTO.RoomTypeOccupancyDTO> calculateOccupancyByRoomType(
            List<Room> allRooms, List<Reservation> reservations, LocalDate startDate, LocalDate endDate, long daysInMonth) {
        return allRooms.stream()
                .collect(Collectors.groupingBy(Room::getRoomType))
                .entrySet().stream()
                .map(entry -> {
                    List<Room> roomTypeRooms = entry.getValue();
                    long totalRoomNights = roomTypeRooms.size() * daysInMonth;

                    long occupiedNights = reservations.stream()
                            .filter(r -> r.getRoom().getRoomType().equals(entry.getKey()))
                            .filter(r -> {
                                LocalDate checkIn = r.getCheckInDate();
                                LocalDate checkOut = r.getCheckOutDate();
                                return !(checkIn.isAfter(endDate) || checkOut.isBefore(startDate));
                            })
                            .mapToLong(r -> {
                                LocalDate adjustedCheckIn = r.getCheckInDate().isBefore(startDate) ? startDate : r.getCheckInDate();
                                LocalDate adjustedCheckOut = r.getCheckOutDate().isAfter(endDate) ? endDate : r.getCheckOutDate();
                                return ChronoUnit.DAYS.between(adjustedCheckIn, adjustedCheckOut);
                            })
                            .sum();

                    long vacantNights = totalRoomNights - occupiedNights;
                    double occupancyPercentage = totalRoomNights > 0 ? (occupiedNights * 100.0) / totalRoomNights : 0;

                    long reservationCount = reservations.stream()
                            .filter(r -> r.getRoom().getRoomType().equals(entry.getKey()))
                            .count();

                    double avgLengthOfStay = reservationCount > 0 ?
                            occupiedNights / (double) reservationCount : 0;

                    return RoomOccupancyReportDTO.RoomTypeOccupancyDTO.builder()
                            .roomType(entry.getKey())
                            .totalRooms((long) roomTypeRooms.size())
                            .occupiedNights(occupiedNights)
                            .vacantNights(vacantNights)
                            .occupancyPercentage(Math.round(occupancyPercentage * 100.0) / 100.0)
                            .reservationsCount(reservationCount)
                            .averageLengthOfStay(Math.round(avgLengthOfStay * 100.0) / 100.0)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private List<RoomOccupancyReportDTO.DailyOccupancyDTO> calculateDailyOccupancy(
            List<Room> allRooms, List<Reservation> reservations, LocalDate startDate, LocalDate endDate) {
        List<RoomOccupancyReportDTO.DailyOccupancyDTO> dailyOccupancy = new ArrayList<>();
        LocalDate currentDate = startDate;
        long totalRooms = allRooms.size();

        while (!currentDate.isAfter(endDate)) {
            final LocalDate date = currentDate;
            Set<Long> occupiedRoomIds = reservations.stream()
                    .filter(r -> {
                        LocalDate checkIn = r.getCheckInDate();
                        LocalDate checkOut = r.getCheckOutDate();
                        return !checkIn.isAfter(date) && !checkOut.isBefore(date);
                    })
                    .map(r -> r.getRoom().getId())
                    .collect(Collectors.toSet());

            long occupiedRooms = occupiedRoomIds.size();
            long vacantRooms = totalRooms - occupiedRooms;
            double occupancyPercentage = totalRooms > 0 ? (occupiedRooms * 100.0) / totalRooms : 0;

            dailyOccupancy.add(RoomOccupancyReportDTO.DailyOccupancyDTO.builder()
                    .date(date.toString())
                    .totalRooms(totalRooms)
                    .occupiedRooms(occupiedRooms)
                    .vacantRooms(vacantRooms)
                    .occupancyPercentage(Math.round(occupancyPercentage * 100.0) / 100.0)
                    .maintenanceRooms(0L)
                    .build());

            currentDate = currentDate.plusDays(1);
        }

        return dailyOccupancy;
    }

    private String calculateOccupancyTrend(List<RoomOccupancyReportDTO.DailyOccupancyDTO> dailyOccupancy) {
        if (dailyOccupancy.isEmpty()) return "STABLE";

        int midpoint = dailyOccupancy.size() / 2;
        double firstHalfAvg = dailyOccupancy.stream()
                .limit(midpoint)
                .mapToDouble(RoomOccupancyReportDTO.DailyOccupancyDTO::getOccupancyPercentage)
                .average()
                .orElse(0);

        double secondHalfAvg = dailyOccupancy.stream()
                .skip(midpoint)
                .mapToDouble(RoomOccupancyReportDTO.DailyOccupancyDTO::getOccupancyPercentage)
                .average()
                .orElse(0);

        double difference = secondHalfAvg - firstHalfAvg;
        if (Math.abs(difference) < 5) return "STABLE";
        return difference > 0 ? "INCREASING" : "DECREASING";
    }
}
