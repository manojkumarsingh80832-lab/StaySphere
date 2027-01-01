package com.staysphere.service.impl;

import com.staysphere.dto.BookingRequest;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Room;
import com.staysphere.entity.User;
import com.staysphere.enums.BookingStatus;
import com.staysphere.enums.HotelStatus;
import com.staysphere.enums.Role;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.exception.UnauthorizedActionException;
import com.staysphere.repository.BookingRepository;
import com.staysphere.repository.HotelRepository;
import com.staysphere.repository.RoomRepository;
import com.staysphere.repository.UserRepository;
import com.staysphere.service.BookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              UserRepository userRepository,
                              RoomRepository roomRepository,
                              HotelRepository hotelRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Booking createBooking(BookingRequest request, Long userId) {
        User customer = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new UnauthorizedActionException("Only CUSTOMER users can create bookings");
        }

        // Phase 15: Pessimistic write lock (SELECT ... FOR UPDATE) on Room row
        Room room = roomRepository.findByIdForUpdate(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + request.roomId()));

        Hotel hotel = room.getHotel();
        if (hotel == null || hotel.getStatus() != HotelStatus.APPROVED) {
            throw new IllegalStateException("Bookings are only allowed for APPROVED hotels");
        }

        LocalDate checkIn = request.checkInDate();
        LocalDate checkOut = request.checkOutDate();
        if (checkIn == null || checkOut == null || !checkIn.isBefore(checkOut)) {
            throw new IllegalArgumentException("checkInDate must be strictly before checkOutDate");
        }

        Integer guests = request.numberOfGuests();
        if (guests == null || guests < 1) {
            throw new IllegalArgumentException("Number of guests must be at least 1");
        }
        if (room.getCapacity() != null && guests > room.getCapacity()) {
            throw new IllegalArgumentException(
                    "Requested guests (" + guests + ") exceed room capacity (" + room.getCapacity() + ")"
            );
        }

        if (!Boolean.TRUE.equals(room.getAvailable())) {
            throw new IllegalStateException("Room ID " + room.getId() + " is currently marked unavailable");
        }

        List<BookingStatus> blockingStatuses = List.of(
                BookingStatus.PENDING,
                BookingStatus.CONFIRMED
        );
        if (bookingRepository.existsOverlappingBooking(room.getId(), checkIn, checkOut, blockingStatuses)) {
            throw new IllegalStateException(
                    "Room ID " + room.getId() + " is not available for dates " + checkIn + " to " + checkOut
            );
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        BigDecimal totalAmount = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking();
        booking.setUser(customer);
        booking.setRoom(room);
        booking.setBookingReference(generateUniqueReference());
        booking.setCheckInDate(checkIn);
        booking.setCheckOutDate(checkOut);
        booking.setNumberOfGuests(guests);
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.PENDING);

        return bookingRepository.saveAndFlush(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Booking getBookingById(Long bookingId, Long requesterId, boolean isAdmin) {
        Booking booking = findBookingOrThrow(bookingId);
        verifyBookingReadAccess(booking, requesterId, isAdmin);
        return booking;
    }

    @Override
    @Transactional(readOnly = true)
    public Booking getBookingByReference(String reference, Long requesterId, boolean isAdmin) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with reference: " + reference));
        verifyBookingReadAccess(booking, requesterId, isAdmin);
        return booking;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getBookingsByHotel(Long hotelId, Long requesterId, boolean isAdmin) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        if (!isAdmin && (hotel.getOwner() == null || !hotel.getOwner().getId().equals(requesterId))) {
            throw new UnauthorizedActionException("You are not authorized to view bookings for this hotel");
        }
        return bookingRepository.findByRoom_Hotel_IdOrderByCheckInDateDesc(hotelId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    @Transactional
    public Booking confirmBooking(Long bookingId, Long requesterId, boolean isAdmin) {
        Booking booking = findBookingOrThrow(bookingId);
        verifyHotelOwnerOrAdmin(booking, requesterId, isAdmin, "confirm this booking");

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING bookings can be confirmed. Current status: " + booking.getStatus()
            );
        }

        List<BookingStatus> blocking = List.of(BookingStatus.CONFIRMED);
        if (bookingRepository.existsOverlappingBooking(
                booking.getRoom().getId(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                blocking
        )) {
            throw new IllegalStateException("Another CONFIRMED booking already overlaps these dates");
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public Booking cancelBooking(Long bookingId, Long requesterId, boolean isAdmin) {
        Booking booking = findBookingOrThrow(bookingId);

        boolean isCustomerOwner = booking.getUser() != null && booking.getUser().getId().equals(requesterId);
        boolean isHotelOwner = booking.getRoom() != null
                && booking.getRoom().getHotel() != null
                && booking.getRoom().getHotel().getOwner() != null
                && booking.getRoom().getHotel().getOwner().getId().equals(requesterId);

        if (!isAdmin && !isCustomerOwner && !isHotelOwner) {
            throw new UnauthorizedActionException("You are not authorized to cancel this booking");
        }

        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot cancel booking with status: " + booking.getStatus());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public Booking completeBooking(Long bookingId, Long requesterId, boolean isAdmin) {
        Booking booking = findBookingOrThrow(bookingId);
        verifyHotelOwnerOrAdmin(booking, requesterId, isAdmin, "complete this booking");

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Only CONFIRMED bookings can be completed. Current status: " + booking.getStatus()
            );
        }

        LocalDate today = LocalDate.now();
        if (booking.getCheckOutDate().isAfter(today)) {
            throw new IllegalStateException(
                    "Cannot complete booking before check-out date (" + booking.getCheckOutDate() + ")"
            );
        }

        booking.setStatus(BookingStatus.COMPLETED);
        return bookingRepository.save(booking);
    }

    private Booking findBookingOrThrow(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
    }

    private void verifyBookingReadAccess(Booking booking, Long requesterId, boolean isAdmin) {
        if (isAdmin) {
            return;
        }
        boolean isCustomer = booking.getUser() != null && booking.getUser().getId().equals(requesterId);
        boolean isOwner = booking.getRoom() != null
                && booking.getRoom().getHotel() != null
                && booking.getRoom().getHotel().getOwner() != null
                && booking.getRoom().getHotel().getOwner().getId().equals(requesterId);
        if (!isCustomer && !isOwner) {
            throw new UnauthorizedActionException("You are not authorized to view this booking");
        }
    }

    private void verifyHotelOwnerOrAdmin(Booking booking, Long requesterId, boolean isAdmin, String action) {
        if (isAdmin) {
            return;
        }
        Long ownerId = (booking.getRoom() != null
                && booking.getRoom().getHotel() != null
                && booking.getRoom().getHotel().getOwner() != null)
                ? booking.getRoom().getHotel().getOwner().getId()
                : null;
        if (ownerId == null || !ownerId.equals(requesterId)) {
            throw new UnauthorizedActionException("You are not authorized to " + action);
        }
    }

    private String generateUniqueReference() {
        String reference;
        do {
            reference = "SS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (bookingRepository.existsByBookingReference(reference));
        return reference;
    }
}