package com.staysphere.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long bookingId,
        String bookingReference,
        Long customerId,
        BigDecimal amount,
        String paymentMethod,
        String transactionId,
        String status,
        LocalDateTime paymentDate,
        LocalDateTime createdAt
) {
}