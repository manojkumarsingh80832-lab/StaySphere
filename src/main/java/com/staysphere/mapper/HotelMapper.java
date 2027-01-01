package com.staysphere.mapper;

import com.staysphere.dto.HotelResponse;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.User;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class HotelMapper {

    public HotelResponse toResponse(Hotel hotel) {
        if (hotel == null) {
            return null;
        }

        User owner = hotel.getOwner();
        Long ownerId = owner != null ? owner.getId() : null;
        String ownerName = owner != null ? owner.getFullName() : null;

        return new HotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getAddress(),
                hotel.getCity(),
                hotel.getState(),
                hotel.getCountry(),
                hotel.getPincode(),
                hotel.getStatus(),
                ownerId,
                ownerName,
                hotel.getCreatedAt(),
                hotel.getUpdatedAt()
        );
    }

    public List<HotelResponse> toResponseList(List<Hotel> hotels) {
        if (hotels == null || hotels.isEmpty()) {
            return Collections.emptyList();
        }
        return hotels.stream().map(this::toResponse).toList();
    }
}