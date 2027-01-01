package com.staysphere.dto;

import com.staysphere.enums.RoomType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RoomAvailabilityResponse(
        Long hotelId,
        String hotelName,
        String city,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        long nights,
        int totalRoomsMatched,
        List<AvailableRoomItem> availableRooms
) {
    public record AvailableRoomItem(
            Long roomId,
            String roomNumber,
            RoomType roomType,
            Integer capacity,
            Integer totalBeds,
            BigDecimal pricePerNight,
            BigDecimal estimatedTotalPrice,
            String description
    ) {
    }
}