package com.staysphere.dto;

import java.math.BigDecimal;

public record AdminDashboardStatsResponse(
        long totalUsers,
        long totalCustomers,
        long totalHotelOwners,
        long totalHotels,
        long pendingHotels,
        long approvedHotels,
        long totalBookings,
        long confirmedBookings,
        long completedBookings,
        long cancelledBookings,
        long totalPayments,
        long refundedPayments,
        BigDecimal grossRevenue
) {
}