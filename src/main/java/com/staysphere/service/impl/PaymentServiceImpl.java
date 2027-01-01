package com.staysphere.service.impl;

import com.staysphere.dto.PaymentRequest;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Payment;
import com.staysphere.entity.User;
import com.staysphere.enums.BookingStatus;
import com.staysphere.enums.PaymentStatus;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.exception.UnauthorizedActionException;
import com.staysphere.repository.BookingRepository;
import com.staysphere.repository.PaymentRepository;
import com.staysphere.repository.UserRepository;
import com.staysphere.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              BookingRepository bookingRepository,
                              UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Payment processPayment(PaymentRequest request, Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + request.bookingId()));

        if (booking.getUser() == null || !booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to pay for this booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED || booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalStateException("Cannot pay for booking with status: " + booking.getStatus());
        }

        if (paymentRepository.existsByBooking_Id(booking.getId())) {
            throw new IllegalStateException("Payment has already been processed for booking ID: " + booking.getId());
        }

        String txnId = (request.transactionId() != null && !request.transactionId().isBlank())
                ? request.transactionId().trim()
                : "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        if (paymentRepository.existsByTransactionId(txnId)) {
            throw new IllegalStateException("Duplicate transaction ID: " + txnId);
        }

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setPaymentMethod(request.paymentMethod().trim().toUpperCase());
        payment.setTransactionId(txnId);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);

        Payment savedPayment = paymentRepository.save(payment);

        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
        }

        return savedPayment;
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentById(Long paymentId, Long requesterId, boolean isAdmin) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));
        verifyPaymentAccess(payment, requesterId, isAdmin);
        return payment;
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentByBookingId(Long bookingId, Long requesterId, boolean isAdmin) {
        Payment payment = paymentRepository.findByBooking_Id(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking ID: " + bookingId));
        verifyPaymentAccess(payment, requesterId, isAdmin);
        return payment;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> getPaymentsByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        return paymentRepository.findByBooking_User_IdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional
    public Payment refundPayment(Long paymentId, Long requesterId, boolean isAdmin) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));
        verifyPaymentAccess(payment, requesterId, isAdmin);

        if (payment.getPaymentStatus() == PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Payment ID " + paymentId + " is already refunded");
        }

        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        Payment saved = paymentRepository.save(payment);

        Booking booking = payment.getBooking();
        if (booking != null && booking.getStatus() != BookingStatus.COMPLETED) {
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);
        }

        return saved;
    }

    private void verifyPaymentAccess(Payment payment, Long requesterId, boolean isAdmin) {
        if (isAdmin) {
            return;
        }
        User owner = payment.getBooking() != null ? payment.getBooking().getUser() : null;
        if (owner == null || !owner.getId().equals(requesterId)) {
            throw new UnauthorizedActionException("You are not authorized to access this payment");
        }
    }
}