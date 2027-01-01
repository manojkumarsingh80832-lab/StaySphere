package com.staysphere.dto;

import com.staysphere.enums.HotelStatus;

import java.time.LocalDateTime;

public record HotelResponse(
        Long id,
        String name,
        String description,
        String address,
        String city,
        String state,
        String country,
        String pincode,
        HotelStatus status,
        Long ownerId,
        String ownerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}