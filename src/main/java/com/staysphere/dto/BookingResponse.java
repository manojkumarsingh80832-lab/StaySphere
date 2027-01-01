package com.staysphere.dto;

import com.staysphere.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponse(
        Long id,
        String bookingReference,
        Long userId,
        String customerName,
        Long hotelId,
        String hotelName,
        Long roomId,
        String roomNumber,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        long nights,
        Integer numberOfGuests,
        BigDecimal pricePerNight,
        BigDecimal totalAmount,
        BookingStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}