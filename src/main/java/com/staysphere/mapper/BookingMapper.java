package com.staysphere.mapper;

import com.staysphere.dto.BookingResponse;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Room;
import com.staysphere.entity.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {
        if (booking == null) {
            return null;
        }

        User user = booking.getUser();
        Room room = booking.getRoom();
        Hotel hotel = room != null ? room.getHotel() : null;

        long nights = (booking.getCheckInDate() != null && booking.getCheckOutDate() != null)
                ? Math.max(0, ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate()))
                : 0L;

        BigDecimal pricePerNight = room != null ? room.getPricePerNight() : null;

        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                user != null ? user.getId() : null,
                user != null ? user.getFullName() : null,
                hotel != null ? hotel.getId() : null,
                hotel != null ? hotel.getName() : null,
                room != null ? room.getId() : null,
                room != null ? room.getRoomNumber() : null,
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                nights,
                booking.getNumberOfGuests(),
                pricePerNight,
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }

    public List<BookingResponse> toResponseList(List<Booking> bookings) {
        if (bookings == null || bookings.isEmpty()) {
            return Collections.emptyList();
        }
        return bookings.stream().map(this::toResponse).toList();
    }
}