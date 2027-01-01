package com.staysphere.service.impl;

import com.staysphere.dto.HotelRequest;
import com.staysphere.dto.HotelResponse;
import com.staysphere.dto.PageResponse;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.User;
import com.staysphere.enums.HotelStatus;
import com.staysphere.enums.Role;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.exception.UnauthorizedActionException;
import com.staysphere.mapper.HotelMapper;
import com.staysphere.repository.HotelRepository;
import com.staysphere.repository.RoomRepository;
import com.staysphere.repository.UserRepository;
import com.staysphere.service.HotelService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final HotelMapper hotelMapper;

    public HotelServiceImpl(
            HotelRepository hotelRepository,
            UserRepository userRepository,
            RoomRepository roomRepository,
            HotelMapper hotelMapper
    ) {
        this.hotelRepository = hotelRepository;
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.hotelMapper = hotelMapper;
    }

    @Override
    @Transactional
    public Hotel createHotel(HotelRequest request, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + ownerId));

        if (owner.getRole() != Role.HOTEL_OWNER) {
            throw new UnauthorizedActionException("Only HOTEL_OWNER users can register a hotel");
        }

        Hotel hotel = new Hotel();
        mapHotelDetails(request, hotel);
        hotel.setOwner(owner);
        hotel.setStatus(HotelStatus.PENDING);

        return hotelRepository.save(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public Hotel getHotelById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> getHotelsByCity(String city) {
        if (city == null || city.isBlank()) {
            return Collections.emptyList();
        }
        return hotelRepository.findByCityIgnoreCase(city.trim());
    }

    @Override
    @Transactional
    public Hotel updateHotel(Long id, HotelRequest request, Long ownerId) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + id));

        if (hotel.getOwner() == null || !hotel.getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedActionException("You are not authorized to update this hotel.");
        }

        // Owner aur approval status (PENDING / APPROVED / REJECTED) intentionally unchanged rakhe hain
        mapHotelDetails(request, hotel);

        return hotelRepository.save(hotel);
    }

    @Override
    @Transactional
    public void deleteHotel(Long id, Long ownerId) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + id));

        if (hotel.getOwner() == null || !hotel.getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedActionException("You are not authorized to delete this hotel.");
        }

        if (!roomRepository.findByHotel_Id(id).isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete hotel with ID " + id + " because rooms are associated with it"
            );
        }

        hotelRepository.delete(hotel);
    }

    @Override
    @Transactional
    public Hotel approveHotel(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        if (hotel.getStatus() != HotelStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING hotels can be approved. Current status: " + hotel.getStatus()
            );
        }

        hotel.setStatus(HotelStatus.APPROVED);
        return hotelRepository.save(hotel);
    }

    @Override
    @Transactional
    public Hotel rejectHotel(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));

        if (hotel.getStatus() != HotelStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING hotels can be rejected. Current status: " + hotel.getStatus()
            );
        }

        hotel.setStatus(HotelStatus.REJECTED);
        return hotelRepository.save(hotel);
    }


    @Transactional(readOnly = true)
    public PageResponse<HotelResponse> getApprovedHotels(Pageable pageable) {
        Page<HotelResponse> result = hotelRepository
                .findByStatus(HotelStatus.APPROVED, pageable)
                .map(hotelMapper::toResponse);
        return PageResponse.from(result);
    }

    private void mapHotelDetails(HotelRequest request, Hotel hotel) {
        hotel.setName(request.name().trim());
        hotel.setDescription(request.description() != null ? request.description().trim() : null);
        hotel.setAddress(request.address().trim());
        hotel.setCity(request.city().trim());
        hotel.setState(request.state().trim());
        hotel.setCountry(request.country().trim());
        hotel.setPincode(request.pincode().trim());
    }
}