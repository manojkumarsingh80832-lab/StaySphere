package com.staysphere.controller;

import com.staysphere.dto.PaymentRequest;
import com.staysphere.dto.PaymentResponse;
import com.staysphere.entity.Payment;
import com.staysphere.mapper.PaymentMapper;
import com.staysphere.security.CustomUserDetails;
import com.staysphere.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentMapper paymentMapper;

    public PaymentController(PaymentService paymentService,
                             PaymentMapper paymentMapper) {
        this.paymentService = paymentService;
        this.paymentMapper = paymentMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request,
                                                          Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Payment payment = paymentService.processPayment(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentMapper.toResponse(payment));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(paymentMapper.toResponseList(paymentService.getPaymentsByUser(user.getId())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long id,
                                                          Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Payment payment = paymentService.getPaymentById(id, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.ok(paymentMapper.toResponse(payment));
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'HOTEL_OWNER', 'ADMIN')")
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(@PathVariable Long bookingId,
                                                                 Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Payment payment = paymentService.getPaymentByBookingId(bookingId, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.ok(paymentMapper.toResponse(payment));
    }

    @PatchMapping("/{id}/refund")
    @PreAuthorize("hasAnyRole('HOTEL_OWNER', 'ADMIN')")
    public ResponseEntity<PaymentResponse> refundPayment(@PathVariable Long id,
                                                         Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Payment payment = paymentService.refundPayment(id, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.ok(paymentMapper.toResponse(payment));
    }

    private boolean hasRole(CustomUserDetails user, String role) {
        return user.getAuthorities().stream().anyMatch(auth -> role.equals(auth.getAuthority()));
    }
}