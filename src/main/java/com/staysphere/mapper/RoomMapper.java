package com.staysphere.mapper;

import com.staysphere.dto.RoomResponse;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Room;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class RoomMapper {

    public RoomResponse toResponse(Room room) {
        if (room == null) {
            return null;
        }

        Hotel hotel = room.getHotel();
        Long hotelId = hotel != null ? hotel.getId() : null;
        String hotelName = hotel != null ? hotel.getName() : null;

        return new RoomResponse(
                room.getId(),
                hotelId,
                hotelName,
                room.getRoomNumber(),
                room.getRoomType() != null ? room.getRoomType().name() : null,
                null,
                room.getDescription(),
                room.getPricePerNight(),
                room.getCapacity(),
                room.getAvailable(),
                Collections.emptyList(),
                room.getCreatedAt(),
                room.getUpdatedAt()
        );
    }

    public List<RoomResponse> toResponseList(List<Room> rooms) {
        if (rooms == null || rooms.isEmpty()) {
            return Collections.emptyList();
        }
        return rooms.stream().map(this::toResponse).toList();
    }
}