package com.staysphere.repository;

import com.staysphere.entity.Booking;
import com.staysphere.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUser_Id(Long userId);

    Optional<Booking> findByBookingReference(String bookingReference);

    boolean existsByRoom_Id(Long roomId);

    boolean existsByBookingReference(String bookingReference);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByRoomIdOrderByCheckInDateAsc(Long roomId);

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByRoomIdAndStatusIn(Long roomId, Collection<BookingStatus> statuses);
    List<Booking> findByRoom_Hotel_IdOrderByCheckInDateDesc(Long hotelId);
    Page<Booking> findByUser_Id(Long userId, Pageable pageable);

    Page<Booking> findByRoom_Hotel_Id(Long hotelId, Pageable pageable);
    @Query("""
            SELECT COUNT(b) > 0
            FROM Booking b
            WHERE b.room.id = :roomId
              AND b.status IN :activeStatuses
              AND b.checkInDate < :checkOutDate
              AND b.checkOutDate > :checkInDate
            """)
    boolean existsOverlappingBooking(
            @Param("roomId") Long roomId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("activeStatuses") Collection<BookingStatus> activeStatuses
    );

    @Query("""
            SELECT b
            FROM Booking b
            WHERE b.room.id = :roomId
              AND b.status IN :activeStatuses
              AND b.checkInDate < :checkOutDate
              AND b.checkOutDate > :checkInDate
            ORDER BY b.checkInDate ASC
            """)
    List<Booking> findOverlappingBookings(
            @Param("roomId") Long roomId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("activeStatuses") Collection<BookingStatus> activeStatuses
    );

    @Query("""
            SELECT DISTINCT b.room.id
            FROM Booking b
            WHERE b.room.hotel.id = :hotelId
              AND b.status IN :activeStatuses
              AND b.checkInDate < :checkOutDate
              AND b.checkOutDate > :checkInDate
            """)
    List<Long> findBookedRoomIdsForHotelInRange(
            @Param("hotelId") Long hotelId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("activeStatuses") Collection<BookingStatus> activeStatuses
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);
}