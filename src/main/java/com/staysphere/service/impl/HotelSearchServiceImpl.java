package com.staysphere.service.impl;

import com.staysphere.dto.HotelResponse;
import com.staysphere.dto.HotelSearchCriteria;
import com.staysphere.dto.PageResponse;
import com.staysphere.dto.RoomAvailabilityResponse;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Room;
import com.staysphere.enums.BookingStatus;
import com.staysphere.enums.HotelStatus;
import com.staysphere.enums.RoomType;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.mapper.HotelMapper;
import com.staysphere.repository.BookingRepository;
import com.staysphere.repository.HotelRepository;
import com.staysphere.repository.RoomRepository;
import com.staysphere.service.HotelSearchService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class HotelSearchServiceImpl implements HotelSearchService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final HotelMapper hotelMapper;

    public HotelSearchServiceImpl(HotelRepository hotelRepository,
                                  RoomRepository roomRepository,
                                  BookingRepository bookingRepository,
                                  HotelMapper hotelMapper) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.hotelMapper = hotelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelResponse> searchHotels(HotelSearchCriteria criteria) {
        HotelStatus targetStatus = (criteria.onlyApproved() == null || Boolean.TRUE.equals(criteria.onlyApproved()))
                ? HotelStatus.APPROVED
                : null;

        String city = normalize(criteria.city());
        String keyword = normalize(criteria.keyword());
        Integer guests = (criteria.guests() != null && criteria.guests() > 0) ? criteria.guests() : null;

        List<Hotel> candidates = hotelRepository.searchHotels(targetStatus, city, keyword, guests);

        boolean hasDateRange = criteria.checkInDate() != null || criteria.checkOutDate() != null;
        if (hasDateRange) {
            validateDates(criteria.checkInDate(), criteria.checkOutDate());
        }

        List<Hotel> filtered = candidates.stream()
                .filter(hotel -> matchesRooms(hotel, criteria, hasDateRange))
                .toList();

        return filtered.stream().map(hotelMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomAvailabilityResponse checkHotelAvailability(Long hotelId,
                                                           LocalDate checkInDate,
                                                           LocalDate checkOutDate,
                                                           Integer guests,
                                                           RoomType roomType,
                                                           BigDecimal maxPricePerNight) {
        validateDates(checkInDate, checkOutDate);

        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        if (hotel.getStatus() != HotelStatus.APPROVED) {
            throw new IllegalStateException("Hotel is not currently open for public bookings.");
        }

        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        int requiredCapacity = (guests != null && guests > 0) ? guests : 1;

        List<BookingStatus> blockingStatuses = List.of(
                BookingStatus.PENDING,
                BookingStatus.CONFIRMED
        );
        Set<Long> bookedRoomIds = new HashSet<>(
                bookingRepository.findBookedRoomIdsForHotelInRange(hotelId, checkInDate, checkOutDate, blockingStatuses)
        );

        List<Room> rooms = roomRepository.findByHotel_IdAndAvailableTrue(hotelId);

        List<RoomAvailabilityResponse.AvailableRoomItem> availableItems = rooms.stream()
                .filter(room -> !bookedRoomIds.contains(room.getId()))
                .filter(room -> room.getCapacity() != null && room.getCapacity() >= requiredCapacity)
                .filter(room -> roomType == null || room.getRoomType() == roomType)
                .filter(room -> maxPricePerNight == null || room.getPricePerNight().compareTo(maxPricePerNight) <= 0)
                .map(room -> new RoomAvailabilityResponse.AvailableRoomItem(
                        room.getId(),
                        room.getRoomNumber(),
                        room.getRoomType(),
                        room.getCapacity(),
                        room.getTotalBeds(),
                        room.getPricePerNight(),
                        room.getPricePerNight().multiply(BigDecimal.valueOf(nights)),
                        room.getDescription()
                ))
                .toList();

        return new RoomAvailabilityResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getCity(),
                checkInDate,
                checkOutDate,
                nights,
                availableItems.size(),
                availableItems
        );
    }


    @Transactional(readOnly = true)
    public boolean isRoomAvailableForDates(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null || !checkInDate.isBefore(checkOutDate)) {
            return false;
        }
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));

        if (!Boolean.TRUE.equals(room.getAvailable())) {
            return false;
        }

        List<BookingStatus> blockingStatuses = List.of(
                BookingStatus.PENDING,
                BookingStatus.CONFIRMED
        );
        return !bookingRepository.existsOverlappingBooking(roomId, checkInDate, checkOutDate, blockingStatuses);
    }

    private boolean matchesRooms(Hotel hotel, HotelSearchCriteria criteria, boolean hasDateRange) {
        List<Room> rooms = roomRepository.findByHotel_IdAndAvailableTrue(hotel.getId());
        if (rooms.isEmpty()) {
            return false;
        }

        Set<Long> bookedRoomIds = Set.of();
        if (hasDateRange) {
            List<BookingStatus> blockingStatuses = List.of(
                    BookingStatus.PENDING,
                    BookingStatus.CONFIRMED
            );
            bookedRoomIds = new HashSet<>(
                    bookingRepository.findBookedRoomIdsForHotelInRange(
                            hotel.getId(), criteria.checkInDate(), criteria.checkOutDate(), blockingStatuses
                    )
            );
        }

        final Set<Long> finalBookedIds = bookedRoomIds;
        return rooms.stream()
                .filter(room -> !hasDateRange || !finalBookedIds.contains(room.getId()))
                .filter(room -> criteria.guests() == null
                        || (room.getCapacity() != null && room.getCapacity() >= criteria.guests()))
                .filter(room -> criteria.roomType() == null || room.getRoomType() == criteria.roomType())
                .anyMatch(room -> criteria.maxPricePerNight() == null
                        || room.getPricePerNight().compareTo(criteria.maxPricePerNight()) <= 0);
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Both checkInDate and checkOutDate are required for availability search.");
        }
        if (!checkIn.isBefore(checkOut)) {
            throw new IllegalArgumentException("checkInDate must be strictly before checkOutDate.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("checkInDate cannot be in the past.");
        }
    }

    private String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
    @Override
    @Transactional(readOnly = true)
    public PageResponse<HotelResponse> getApprovedHotels(Pageable pageable) {
        Page<HotelResponse> result = hotelRepository
                .findByStatus(HotelStatus.APPROVED, pageable)
                .map(hotelMapper::toResponse);
        return PageResponse.from(result);
    }
}