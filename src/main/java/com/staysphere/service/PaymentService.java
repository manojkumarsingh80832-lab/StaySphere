package com.staysphere.service;

import com.staysphere.dto.PaymentRequest;
import com.staysphere.entity.Payment;

import java.util.List;

public interface PaymentService {

    Payment processPayment(PaymentRequest request, Long userId);

    Payment getPaymentById(Long paymentId, Long requesterId, boolean isAdmin);

    Payment getPaymentByBookingId(Long bookingId, Long requesterId, boolean isAdmin);

    List<Payment> getPaymentsByUser(Long userId);

    Payment refundPayment(Long paymentId, Long requesterId, boolean isAdmin);
}