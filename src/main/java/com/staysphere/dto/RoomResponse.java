package com.staysphere.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record RoomResponse(
        Long id,
        Long hotelId,
        String hotelName,
        String roomNumber,
        String roomType,
        String bedType,
        String description,
        BigDecimal pricePerNight,
        Integer maxOccupancy,
        Boolean available,
        List<String> images,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}