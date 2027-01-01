package com.staysphere.service;

import com.staysphere.dto.HotelResponse;
import com.staysphere.dto.HotelSearchCriteria;
import com.staysphere.dto.PageResponse;
import com.staysphere.dto.RoomAvailabilityResponse;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface HotelSearchService {

    List<HotelResponse> searchHotels(HotelSearchCriteria criteria);

    RoomAvailabilityResponse checkHotelAvailability(
            Long hotelId,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            Integer guests,
            com.staysphere.enums.RoomType roomType,
            BigDecimal maxPricePerNight
    );

    PageResponse<HotelResponse> getApprovedHotels(Pageable pageable);
}