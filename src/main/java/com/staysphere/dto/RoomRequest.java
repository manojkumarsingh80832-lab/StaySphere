package com.staysphere.dto;

import com.staysphere.enums.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record RoomRequest(
        @NotBlank(message = "Room number is required")
        @Size(max = 30, message = "Room number must be at most 30 characters")
        String roomNumber,

        @NotNull(message = "Room type is required")
        RoomType roomType,

        @Size(max = 60, message = "Bed type must be at most 60 characters")
        String bedType,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @NotNull(message = "Price per night is required")
        @DecimalMin(value = "0.01", message = "Price per night must be greater than 0")
        BigDecimal pricePerNight,

        @NotNull(message = "Max occupancy is required")
        @Min(value = 1, message = "Max occupancy must be at least 1")
        Integer maxOccupancy,

        Boolean available,

        List<String> images
) {
}