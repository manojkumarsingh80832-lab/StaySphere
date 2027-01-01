package com.staysphere.service.impl;

import com.staysphere.dto.RoomRequest;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Room;
import com.staysphere.enums.BookingStatus;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.exception.UnauthorizedActionException;
import com.staysphere.repository.BookingRepository;
import com.staysphere.repository.HotelRepository;
import com.staysphere.repository.RoomRepository;
import com.staysphere.service.RoomService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;

    public RoomServiceImpl(RoomRepository roomRepository,
                           HotelRepository hotelRepository,
                           BookingRepository bookingRepository) {
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public Room addRoom(Long hotelId, RoomRequest request, Long requesterId, boolean isAdmin) {
        Hotel hotel = findHotelOrThrow(hotelId);
        verifyHotelAccess(hotel, requesterId, isAdmin, "add rooms to this hotel");

        String normalizedRoomNumber = request.roomNumber().trim();
        if (roomRepository.existsByHotel_IdAndRoomNumberIgnoreCase(hotelId, normalizedRoomNumber)) {
            throw new IllegalStateException(
                    "Room number '" + normalizedRoomNumber + "' already exists in hotel ID " + hotelId
            );
        }

        Room room = new Room();
        room.setHotel(hotel);
        mapRoomFields(request, room);
        room.setAvailable(request.available() != null ? request.available() : Boolean.TRUE);

        return roomRepository.save(room);
    }

    @Override
    @Transactional(readOnly = true)
    public Room getRoomById(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
    }

    @Override
    @Transactional(readOnly = true)
    public Room getRoomByHotelAndId(Long hotelId, Long roomId) {
        return roomRepository.findByIdAndHotel_Id(roomId, hotelId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found with ID " + roomId + " in hotel ID " + hotelId
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getRoomsByHotel(Long hotelId, Long requesterId, boolean isAdmin) {
        Hotel hotel = findHotelOrThrow(hotelId);
        verifyHotelAccess(hotel, requesterId, isAdmin, "view rooms of this hotel");
        return roomRepository.findByHotel_Id(hotelId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> getAvailableRoomsByHotel(Long hotelId) {
        findHotelOrThrow(hotelId);
        return roomRepository.findByHotel_IdAndAvailableTrue(hotelId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> filterRoomsByHotel(Long hotelId,
                                         Integer minOccupancy,
                                         BigDecimal maxPrice,
                                         Boolean onlyAvailable) {
        findHotelOrThrow(hotelId);
        int occupancy = (minOccupancy != null && minOccupancy > 0) ? minOccupancy : 1;
        BigDecimal priceLimit = (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) > 0)
                ? maxPrice
                : new BigDecimal("999999999.99");

        List<Room> rooms = roomRepository
                .findByHotel_IdAndCapacityGreaterThanEqualAndPricePerNightLessThanEqual(
                        hotelId, occupancy, priceLimit
                );

        if (Boolean.TRUE.equals(onlyAvailable)) {
            return rooms.stream().filter(room -> Boolean.TRUE.equals(room.getAvailable())).toList();
        }
        return rooms;
    }

    @Override
    @Transactional
    public Room updateRoom(Long roomId, RoomRequest request, Long requesterId, boolean isAdmin) {
        Room room = getRoomById(roomId);
        verifyHotelAccess(room.getHotel(), requesterId, isAdmin, "update this room");

        Long hotelId = room.getHotel().getId();
        String normalizedRoomNumber = request.roomNumber().trim();
        if (roomRepository.existsByHotel_IdAndRoomNumberIgnoreCaseAndIdNot(hotelId, normalizedRoomNumber, roomId)) {
            throw new IllegalStateException(
                    "Room number '" + normalizedRoomNumber + "' already exists in hotel ID " + hotelId
            );
        }

        mapRoomFields(request, room);
        if (request.available() != null) {
            room.setAvailable(request.available());
        }

        return roomRepository.save(room);
    }

    @Override
    @Transactional
    public Room toggleAvailability(Long roomId, boolean available, Long requesterId, boolean isAdmin) {
        Room room = getRoomById(roomId);
        verifyHotelAccess(room.getHotel(), requesterId, isAdmin, "change availability of this room");

        room.setAvailable(available);
        return roomRepository.save(room);
    }

    @Override
    @Transactional
    public void deleteRoom(Long roomId, Long requesterId, boolean isAdmin) {
        Room room = getRoomById(roomId);
        verifyHotelAccess(room.getHotel(), requesterId, isAdmin, "delete this room");

        roomRepository.delete(room);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRoomAvailable(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        Room room = getRoomById(roomId);
        if (!Boolean.TRUE.equals(room.getAvailable())) {
            return false;
        }
        if (checkInDate == null || checkOutDate == null || !checkInDate.isBefore(checkOutDate)) {
            return false;
        }

        List<BookingStatus> blockingStatuses = List.of(
                BookingStatus.PENDING,
                BookingStatus.CONFIRMED
        );

        return !bookingRepository.existsOverlappingBooking(
                roomId,
                checkInDate,
                checkOutDate,
                blockingStatuses
        );
    }

    private Hotel findHotelOrThrow(Long hotelId) {
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));
    }

    private void verifyHotelAccess(Hotel hotel, Long requesterId, boolean isAdmin, String action) {
        if (isAdmin) {
            return;
        }
        if (hotel.getOwner() == null || !hotel.getOwner().getId().equals(requesterId)) {
            throw new UnauthorizedActionException("You are not authorized to " + action + ".");
        }
    }

    private void mapRoomFields(RoomRequest request, Room room) {
        room.setRoomNumber(request.roomNumber().trim());
        room.setRoomType(request.roomType());
        room.setDescription(request.description() != null ? request.description().trim() : null);
        room.setPricePerNight(request.pricePerNight());
        room.setCapacity(request.maxOccupancy());

        int beds = (request.maxOccupancy() != null && request.maxOccupancy() >= 1)
                ? Math.max(1, (request.maxOccupancy() + 1) / 2)
                : 1;
        room.setTotalBeds(beds);
    }
}