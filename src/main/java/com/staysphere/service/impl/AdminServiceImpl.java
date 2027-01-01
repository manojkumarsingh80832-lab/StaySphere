package com.staysphere.service.impl;

import com.staysphere.dto.AdminDashboardStatsResponse;
import com.staysphere.dto.AdminUserResponse;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Payment;
import com.staysphere.entity.User;
import com.staysphere.enums.BookingStatus;
import com.staysphere.enums.HotelStatus;
import com.staysphere.enums.PaymentStatus;
import com.staysphere.enums.Role;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.repository.BookingRepository;
import com.staysphere.repository.HotelRepository;
import com.staysphere.repository.PaymentRepository;
import com.staysphere.repository.UserRepository;
import com.staysphere.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public AdminServiceImpl(UserRepository userRepository,
                            HotelRepository hotelRepository,
                            BookingRepository bookingRepository,
                            PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardStatsResponse getDashboardStats() {
        List<User> users = userRepository.findAll();
        List<Hotel> hotels = hotelRepository.findAll();
        List<Booking> bookings = bookingRepository.findAll();
        List<Payment> payments = paymentRepository.findAll();

        long totalCustomers = users.stream().filter(u -> u.getRole() == Role.CUSTOMER).count();
        long totalOwners = users.stream().filter(u -> u.getRole() == Role.HOTEL_OWNER).count();

        long pendingHotels = hotels.stream().filter(h -> h.getStatus() == HotelStatus.PENDING).count();
        long approvedHotels = hotels.stream().filter(h -> h.getStatus() == HotelStatus.APPROVED).count();

        long confirmedBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.CONFIRMED).count();
        long completedBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.COMPLETED).count();
        long cancelledBookings = bookings.stream().filter(b -> b.getStatus() == BookingStatus.CANCELLED).count();

        long refundedPayments = payments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.REFUNDED)
                .count();

        BigDecimal grossRevenue = payments.stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.SUCCESS && p.getAmount() != null)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AdminDashboardStatsResponse(
                users.size(),
                totalCustomers,
                totalOwners,
                hotels.size(),
                pendingHotels,
                approvedHotels,
                bookings.size(),
                confirmedBookings,
                completedBookings,
                cancelledBookings,
                payments.size(),
                refundedPayments,
                grossRevenue
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers(Role role) {
        List<User> users = (role != null) ? userRepository.findByRole(role) : userRepository.findAll();
        return users.stream().map(this::toUserResponse).toList();
    }

    @Override
    @Transactional
    public AdminUserResponse updateUserStatus(Long userId, boolean enabled) {
        User user = findUserOrThrow(userId);
        user.setEnabled(enabled);
        return toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public AdminUserResponse updateUserRole(Long userId, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role must not be null");
        }
        User user = findUserOrThrow(userId);
        user.setRole(role);
        return toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> getHotelsByStatus(HotelStatus status) {
        if (status == null) {
            return hotelRepository.findAll();
        }
        return hotelRepository.findByStatus(status);
    }

    @Override
    @Transactional
    public Hotel updateHotelStatus(Long hotelId, HotelStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Hotel status must not be null");
        }
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with ID: " + hotelId));
        hotel.setStatus(status);
        return hotelRepository.save(hotel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
    }

    private AdminUserResponse toUserResponse(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getEnabled(),
                user.getCreatedAt()
        );
    }
    @Override
    @Transactional(readOnly = true)
    public Page<User> getAllUsersPaged(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Booking> getAllBookingsPaged(Pageable pageable) {
        return bookingRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Payment> getAllPaymentsPaged(Pageable pageable) {
        return paymentRepository.findAll(pageable);
    }
}