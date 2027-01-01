package com.staysphere.controller;

import com.staysphere.dto.HotelResponse;
import com.staysphere.dto.HotelSearchCriteria;
import com.staysphere.dto.PageResponse;
import com.staysphere.dto.RoomAvailabilityResponse;
import com.staysphere.enums.RoomType;
import com.staysphere.service.HotelSearchService;
import com.staysphere.util.PaginationUtils;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/hotels")
public class PublicHotelSearchController {

    private final HotelSearchService hotelSearchService;

    public PublicHotelSearchController(HotelSearchService hotelSearchService) {
        this.hotelSearchService = hotelSearchService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<HotelResponse>> searchHotels(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) RoomType roomType,
            @RequestParam(required = false) BigDecimal maxPricePerNight
    ) {
        HotelSearchCriteria criteria = new HotelSearchCriteria(
                city,
                keyword,
                checkInDate,
                checkOutDate,
                guests,
                roomType,
                maxPricePerNight,
                Boolean.TRUE
        );
        return ResponseEntity.ok(hotelSearchService.searchHotels(criteria));
    }

    @GetMapping("/{hotelId}/availability")
    public ResponseEntity<RoomAvailabilityResponse> checkAvailability(
            @PathVariable Long hotelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkInDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOutDate,
            @RequestParam(required = false) Integer guests,
            @RequestParam(required = false) RoomType roomType,
            @RequestParam(required = false) BigDecimal maxPricePerNight
    ) {
        return ResponseEntity.ok(
                hotelSearchService.checkHotelAvailability(
                        hotelId, checkInDate, checkOutDate, guests, roomType, maxPricePerNight
                )
        );
    }

    @GetMapping
    public ResponseEntity<PageResponse<HotelResponse>> getApprovedHotels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                direction,
                Set.of("id", "name", "city", "createdAt"),
                "createdAt"
        );
        return ResponseEntity.ok(hotelSearchService.getApprovedHotels(pageable));
    }
}