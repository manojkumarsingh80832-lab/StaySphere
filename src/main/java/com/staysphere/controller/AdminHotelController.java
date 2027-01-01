package com.staysphere.controller;

import com.staysphere.dto.HotelResponse;
import com.staysphere.entity.Hotel;
import com.staysphere.mapper.HotelMapper;
import com.staysphere.service.HotelService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/hotels")
@PreAuthorize("hasRole('ADMIN')")
public class AdminHotelController {

    private final HotelService hotelService;
    private final HotelMapper hotelMapper;

    public AdminHotelController(HotelService hotelService,
                                HotelMapper hotelMapper) {
        this.hotelService = hotelService;
        this.hotelMapper = hotelMapper;
    }

    @PatchMapping("/{id}/approve")
    public ResponseEntity<HotelResponse> approveHotel(@PathVariable Long id) {
        Hotel approvedHotel = hotelService.approveHotel(id);
        return ResponseEntity.ok(hotelMapper.toResponse(approvedHotel));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<HotelResponse> rejectHotel(@PathVariable Long id) {
        Hotel rejectedHotel = hotelService.rejectHotel(id);
        return ResponseEntity.ok(hotelMapper.toResponse(rejectedHotel));
    }
}