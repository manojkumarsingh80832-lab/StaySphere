package com.staysphere.controller;

import com.staysphere.dto.HotelRequest;
import com.staysphere.dto.HotelResponse;
import com.staysphere.entity.Hotel;
import com.staysphere.exception.UnauthorizedActionException;
import com.staysphere.mapper.HotelMapper;
import com.staysphere.security.CustomUserDetails;
import com.staysphere.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/owner/hotels")
public class HotelController {

    private final HotelService hotelService;
    private final HotelMapper hotelMapper;

    public HotelController(HotelService hotelService,
                           HotelMapper hotelMapper) {
        this.hotelService = hotelService;
        this.hotelMapper = hotelMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('HOTEL_OWNER')")
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody HotelRequest request,
                                                     Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long ownerId = userDetails.getId();

        Hotel createdHotel = hotelService.createHotel(request, ownerId);
        HotelResponse response = hotelMapper.toResponse(createdHotel);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('HOTEL_OWNER', 'ADMIN')")
    public ResponseEntity<HotelResponse> getHotelById(@PathVariable Long id,
                                                      Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Hotel hotel = hotelService.getHotelById(id);

        boolean isAdmin = hasRole(userDetails, "ROLE_ADMIN");
        if (!isAdmin && !isOwner(hotel, userDetails.getId())) {
            throw new UnauthorizedActionException("You are not authorized to view this hotel.");
        }

        HotelResponse response = hotelMapper.toResponse(hotel);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HOTEL_OWNER', 'ADMIN')")
    public ResponseEntity<List<HotelResponse>> getAllHotels(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        boolean isAdmin = hasRole(userDetails, "ROLE_ADMIN");

        List<Hotel> hotels = hotelService.getAllHotels();

        List<HotelResponse> response = hotels.stream()
                .filter(hotel -> isAdmin || isOwner(hotel, userDetails.getId()))
                .map(hotelMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/city/{city}")
    @PreAuthorize("hasAnyRole('HOTEL_OWNER', 'ADMIN')")
    public ResponseEntity<List<HotelResponse>> getHotelsByCity(@PathVariable String city,
                                                               Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        boolean isAdmin = hasRole(userDetails, "ROLE_ADMIN");

        String normalizedCity = city == null ? "" : city.trim();
        List<Hotel> hotels = hotelService.getHotelsByCity(normalizedCity);

        List<HotelResponse> response = hotels.stream()
                .filter(hotel -> isAdmin || isOwner(hotel, userDetails.getId()))
                .map(hotelMapper::toResponse)
                .toList();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HOTEL_OWNER', 'ADMIN')")
    public ResponseEntity<HotelResponse> updateHotel(@PathVariable Long id,
                                                     @Valid @RequestBody HotelRequest request,
                                                     Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long ownerId = userDetails.getId();

        Hotel updatedHotel = hotelService.updateHotel(id, request, ownerId);
        HotelResponse response = hotelMapper.toResponse(updatedHotel);
        return ResponseEntity.ok(response);
    }

    private boolean hasRole(CustomUserDetails userDetails, String role) {
        return userDetails.getAuthorities().stream()
                .anyMatch(auth -> role.equals(auth.getAuthority()));
    }

    private boolean isOwner(Hotel hotel, Long userId) {
        return hotel.getOwner() != null && userId.equals(hotel.getOwner().getId());
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('HOTEL_OWNER')")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id,
                                            Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Long ownerId = userDetails.getId();

        hotelService.deleteHotel(id, ownerId);
        return ResponseEntity.noContent().build();
    }
}