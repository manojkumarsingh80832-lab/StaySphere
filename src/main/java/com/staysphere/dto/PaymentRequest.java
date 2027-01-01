package com.staysphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
        @NotNull(message = "Booking ID is required")
        Long bookingId,

        @NotBlank(message = "Payment method is required")
        @Size(max = 40, message = "Payment method must be at most 40 characters")
        String paymentMethod,

        @Size(max = 100, message = "Transaction ID must be at most 100 characters")
        String transactionId
) {
}