package com.staysphere.repository;

import com.staysphere.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("""
            SELECT r
            FROM Review r
            WHERE r.booking.room.hotel.id = :hotelId
            ORDER BY r.createdAt DESC
            """)
    List<Review> findByBooking_Room_Hotel_IdOrderByCreatedAtDesc(@Param("hotelId") Long hotelId);

    @Query("""
            SELECT r
            FROM Review r
            WHERE r.booking.user.id = :userId
            ORDER BY r.createdAt DESC
            """)
    List<Review> findByBooking_User_IdOrderByCreatedAtDesc(@Param("userId") Long userId);

    Optional<Review> findByBooking_Id(Long bookingId);

    boolean existsByBooking_Id(Long bookingId);

    @Query("""
            SELECT COALESCE(AVG(r.rating), 0.0)
            FROM Review r
            WHERE r.booking.room.hotel.id = :hotelId
            """)
    Double calculateAverageRatingByHotelId(@Param("hotelId") Long hotelId);

    @Query("""
            SELECT COUNT(r)
            FROM Review r
            WHERE r.booking.room.hotel.id = :hotelId
            """)
    long countByHotel_Id(@Param("hotelId") Long hotelId);
    @Query("""
            SELECT r
            FROM Review r
            WHERE r.booking.room.hotel.id = :hotelId
            """)
    Page<Review> findPageByHotelId(@Param("hotelId") Long hotelId, Pageable pageable);
}