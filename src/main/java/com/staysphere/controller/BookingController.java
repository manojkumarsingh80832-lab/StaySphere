package com.staysphere.controller;

import com.staysphere.dto.BookingResponse;
import com.staysphere.dto.PageResponse;
import com.staysphere.mapper.BookingMapper;
import com.staysphere.repository.BookingRepository;
import com.staysphere.security.CustomUserDetails;
import com.staysphere.util.PaginationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;

    public BookingController(BookingRepository bookingRepository,
                             BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.bookingMapper = bookingMapper;
    }

    @GetMapping("/my/paged")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PageResponse<BookingResponse>> getMyBookingsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication
    ) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                direction,
                Set.of("id", "checkInDate", "totalAmount", "createdAt"),
                "createdAt"
        );
        Page<BookingResponse> result = bookingRepository
                .findByUser_Id(user.getId(), pageable)
                .map(bookingMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }
}