package com.staysphere.controller;

import com.staysphere.dto.RoomResponse;
import com.staysphere.mapper.RoomMapper;
import com.staysphere.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/hotels/{hotelId}/rooms")
public class PublicRoomController {

    private final RoomService roomService;
    private final RoomMapper roomMapper;

    public PublicRoomController(RoomService roomService,
                                RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getRooms(
            @PathVariable Long hotelId,
            @RequestParam(required = false) Integer minOccupancy,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "true") Boolean onlyAvailable
    ) {
        if (minOccupancy == null && maxPrice == null && Boolean.TRUE.equals(onlyAvailable)) {
            return ResponseEntity.ok(roomMapper.toResponseList(roomService.getAvailableRoomsByHotel(hotelId)));
        }
        return ResponseEntity.ok(
                roomMapper.toResponseList(roomService.filterRoomsByHotel(hotelId, minOccupancy, maxPrice, onlyAvailable))
        );
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<RoomResponse> getRoom(@PathVariable Long hotelId,
                                                @PathVariable Long roomId) {
        return ResponseEntity.ok(roomMapper.toResponse(roomService.getRoomByHotelAndId(hotelId, roomId)));
    }
}