package com.staysphere.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long hotelId,
        String hotelName,
        Long bookingId,
        Long userId,
        String reviewerName,
        Integer rating,
        String comment,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}