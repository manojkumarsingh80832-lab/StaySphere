package com.staysphere.dto;

import com.staysphere.enums.RoomType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HotelSearchCriteria(
        String city,
        String keyword,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        Integer guests,
        RoomType roomType,
        BigDecimal maxPricePerNight,
        Boolean onlyApproved
) {
}