package com.staysphere.controller;

import com.staysphere.dto.RoomRequest;
import com.staysphere.dto.RoomResponse;
import com.staysphere.entity.Room;
import com.staysphere.mapper.RoomMapper;
import com.staysphere.security.CustomUserDetails;
import com.staysphere.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/owner")
@PreAuthorize("hasAnyRole('HOTEL_OWNER', 'ADMIN')")
public class RoomController {

    private final RoomService roomService;
    private final RoomMapper roomMapper;

    public RoomController(RoomService roomService,
                          RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    @PostMapping("/hotels/{hotelId}/rooms")
    public ResponseEntity<RoomResponse> addRoom(@PathVariable Long hotelId,
                                                @Valid @RequestBody RoomRequest request,
                                                Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Room created = roomService.addRoom(hotelId, request, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.status(HttpStatus.CREATED).body(roomMapper.toResponse(created));
    }

    @GetMapping("/hotels/{hotelId}/rooms")
    public ResponseEntity<List<RoomResponse>> getRoomsByHotel(@PathVariable Long hotelId,
                                                              Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        List<Room> rooms = roomService.getRoomsByHotel(hotelId, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.ok(roomMapper.toResponseList(rooms));
    }

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<RoomResponse> getRoomById(@PathVariable Long roomId,
                                                    Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Room room = roomService.getRoomById(roomId);
        if (!hasRole(user, "ROLE_ADMIN")
                && (room.getHotel().getOwner() == null || !room.getHotel().getOwner().getId().equals(user.getId()))) {
            throw new com.staysphere.exception.UnauthorizedActionException("You are not authorized to view this room.");
        }
        return ResponseEntity.ok(roomMapper.toResponse(room));
    }

    @PutMapping("/rooms/{roomId}")
    public ResponseEntity<RoomResponse> updateRoom(@PathVariable Long roomId,
                                                   @Valid @RequestBody RoomRequest request,
                                                   Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Room updated = roomService.updateRoom(roomId, request, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.ok(roomMapper.toResponse(updated));
    }

    @PatchMapping("/rooms/{roomId}/availability")
    public ResponseEntity<RoomResponse> toggleAvailability(@PathVariable Long roomId,
                                                           @RequestParam boolean available,
                                                           Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Room updated = roomService.toggleAvailability(roomId, available, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.ok(roomMapper.toResponse(updated));
    }

    @DeleteMapping("/rooms/{roomId}")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long roomId,
                                           Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        roomService.deleteRoom(roomId, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.noContent().build();
    }

    private boolean hasRole(CustomUserDetails user, String role) {
        return user.getAuthorities().stream().anyMatch(auth -> role.equals(auth.getAuthority()));
    }
}