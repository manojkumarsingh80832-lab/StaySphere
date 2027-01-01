package com.staysphere.service;

import com.staysphere.dto.AdminDashboardStatsResponse;
import com.staysphere.dto.AdminUserResponse;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Payment;
import com.staysphere.entity.User;
import com.staysphere.enums.HotelStatus;
import com.staysphere.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdminService {

    AdminDashboardStatsResponse getDashboardStats();

    List<AdminUserResponse> getAllUsers(Role role);

    AdminUserResponse updateUserStatus(Long userId, boolean enabled);

    AdminUserResponse updateUserRole(Long userId, Role role);

    List<Hotel> getHotelsByStatus(HotelStatus status);

    Hotel updateHotelStatus(Long hotelId, HotelStatus status);

    List<Booking> getAllBookings();

    List<Payment> getAllPayments();

    Page<User> getAllUsersPaged(Pageable pageable);

    Page<Booking> getAllBookingsPaged(Pageable pageable);

    Page<Payment> getAllPaymentsPaged(Pageable pageable);
}