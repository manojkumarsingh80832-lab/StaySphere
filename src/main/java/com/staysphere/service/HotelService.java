package com.staysphere.service;

import com.staysphere.dto.HotelRequest;
import com.staysphere.entity.Hotel;

import java.util.List;

public interface HotelService {

    Hotel createHotel(HotelRequest request, Long ownerId);

    Hotel getHotelById(Long id);

    List<Hotel> getAllHotels();

    List<Hotel> getHotelsByCity(String city);

    //Hotel updateHotel(Long id, HotelRequest request);
    Hotel updateHotel(Long id, HotelRequest request, Long ownerId);
  //  void deleteHotel(Long id);
  void deleteHotel(Long id, Long ownerId);
    Hotel approveHotel(Long hotelId);

    Hotel rejectHotel(Long hotelId);
}