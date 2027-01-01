package com.staysphere.service;

import com.staysphere.dto.RoomRequest;
import com.staysphere.entity.Room;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface RoomService {

    Room addRoom(Long hotelId, RoomRequest request, Long requesterId, boolean isAdmin);

    Room getRoomById(Long roomId);

    Room getRoomByHotelAndId(Long hotelId, Long roomId);

    List<Room> getRoomsByHotel(Long hotelId, Long requesterId, boolean isAdmin);

    List<Room> getAvailableRoomsByHotel(Long hotelId);

    List<Room> filterRoomsByHotel(Long hotelId, Integer minOccupancy, BigDecimal maxPrice, Boolean onlyAvailable);

    Room updateRoom(Long roomId, RoomRequest request, Long requesterId, boolean isAdmin);

    Room toggleAvailability(Long roomId, boolean available, Long requesterId, boolean isAdmin);

    void deleteRoom(Long roomId, Long requesterId, boolean isAdmin);

    boolean isRoomAvailable(Long roomId, LocalDate checkInDate, LocalDate checkOutDate);
}