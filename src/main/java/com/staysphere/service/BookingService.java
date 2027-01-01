package com.staysphere.service;

import com.staysphere.dto.BookingRequest;
import com.staysphere.entity.Booking;

import java.util.List;

public interface BookingService {

    Booking createBooking(BookingRequest request, Long userId);

    Booking getBookingById(Long bookingId, Long requesterId, boolean isAdmin);

    Booking getBookingByReference(String reference, Long requesterId, boolean isAdmin);

    List<Booking> getBookingsByUser(Long userId);

    List<Booking> getBookingsByHotel(Long hotelId, Long requesterId, boolean isAdmin);

    List<Booking> getAllBookings();

    Booking confirmBooking(Long bookingId, Long requesterId, boolean isAdmin);

    Booking cancelBooking(Long bookingId, Long requesterId, boolean isAdmin);

    Booking completeBooking(Long bookingId, Long requesterId, boolean isAdmin);
}