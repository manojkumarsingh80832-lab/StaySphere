package com.staysphere.mapper;

import com.staysphere.dto.PaymentResponse;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Payment;
import com.staysphere.entity.User;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(Payment payment) {
        if (payment == null) {
            return null;
        }

        Booking booking = payment.getBooking();
        User customer = booking != null ? booking.getUser() : null;

        return new PaymentResponse(
                payment.getId(),
                booking != null ? booking.getId() : null,
                booking != null ? booking.getBookingReference() : null,
                customer != null ? customer.getId() : null,
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getTransactionId(),
                payment.getPaymentStatus() != null ? payment.getPaymentStatus().name() : null,
                payment.getPaymentDate(),
                payment.getCreatedAt()
        );
    }

    public List<PaymentResponse> toResponseList(List<Payment> payments) {
        if (payments == null || payments.isEmpty()) {
            return Collections.emptyList();
        }
        return payments.stream().map(this::toResponse).toList();
    }
}