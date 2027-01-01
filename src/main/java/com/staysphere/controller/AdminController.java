package com.staysphere.controller;

import com.staysphere.dto.*;
import com.staysphere.enums.HotelStatus;
import com.staysphere.enums.Role;
import com.staysphere.mapper.BookingMapper;
import com.staysphere.mapper.HotelMapper;
import com.staysphere.mapper.PaymentMapper;
import com.staysphere.service.AdminService;
import com.staysphere.util.PaginationUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final HotelMapper hotelMapper;
    private final BookingMapper bookingMapper;
    private final PaymentMapper paymentMapper;

    public AdminController(AdminService adminService,
                           HotelMapper hotelMapper,
                           BookingMapper bookingMapper,
                           PaymentMapper paymentMapper) {
        this.adminService = adminService;
        this.hotelMapper = hotelMapper;
        this.bookingMapper = bookingMapper;
        this.paymentMapper = paymentMapper;
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminDashboardStatsResponse> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getUsers(@RequestParam(required = false) Role role) {
        return ResponseEntity.ok(adminService.getAllUsers(role));
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<AdminUserResponse> updateUserStatus(@PathVariable Long userId,
                                                              @RequestParam boolean enabled) {
        return ResponseEntity.ok(adminService.updateUserStatus(userId, enabled));
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<AdminUserResponse> updateUserRole(@PathVariable Long userId,
                                                            @RequestParam Role role) {
        return ResponseEntity.ok(adminService.updateUserRole(userId, role));
    }

    @GetMapping("/hotels")
    public ResponseEntity<List<HotelResponse>> getHotels(@RequestParam(required = false) HotelStatus status) {
        return ResponseEntity.ok(hotelMapper.toResponseList(adminService.getHotelsByStatus(status)));
    }

    @PatchMapping("/hotels/{hotelId}/status")
    public ResponseEntity<HotelResponse> updateHotelStatus(@PathVariable Long hotelId,
                                                           @RequestParam HotelStatus status) {
        return ResponseEntity.ok(hotelMapper.toResponse(adminService.updateHotelStatus(hotelId, status)));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(bookingMapper.toResponseList(adminService.getAllBookings()));
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentMapper.toResponseList(adminService.getAllPayments()));
    }

    @GetMapping("/users/paged")
    public ResponseEntity<PageResponse<AdminUserResponse>> getUsersPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                direction,
                Set.of("id", "fullName", "email", "role", "createdAt"),
                "createdAt"
        );
        Page<AdminUserResponse> result = adminService.getAllUsersPaged(pageable)
                .map(u -> new AdminUserResponse(
                        u.getId(), u.getFullName(), u.getEmail(),
                        u.getPhoneNumber(), u.getRole(), u.getEnabled(), u.getCreatedAt()
                ));
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @GetMapping("/bookings/paged")
    public ResponseEntity<PageResponse<BookingResponse>> getAllBookingsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                direction,
                Set.of("id", "checkInDate", "totalAmount", "createdAt"),
                "createdAt"
        );
        Page<BookingResponse> result = adminService.getAllBookingsPaged(pageable)
                .map(bookingMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @GetMapping("/payments/paged")
    public ResponseEntity<PageResponse<PaymentResponse>> getAllPaymentsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                direction,
                Set.of("id", "amount", "paymentDate", "createdAt"),
                "createdAt"
        );
        Page<PaymentResponse> result = adminService.getAllPaymentsPaged(pageable)
                .map(paymentMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }
}