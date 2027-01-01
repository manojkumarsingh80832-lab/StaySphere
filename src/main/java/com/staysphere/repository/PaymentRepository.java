package com.staysphere.repository;

import com.staysphere.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBooking_Id(Long bookingId);

    boolean existsByBooking_Id(Long bookingId);

    Optional<Payment> findByTransactionId(String transactionId);

    boolean existsByTransactionId(String transactionId);

    List<Payment> findByBooking_User_IdOrderByCreatedAtDesc(Long userId);
    Page<Payment> findByBooking_User_Id(Long userId, Pageable pageable);
}