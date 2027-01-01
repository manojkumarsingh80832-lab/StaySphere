package com.staysphere.repository;

import com.staysphere.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotel_Id(Long hotelId);

    List<Room> findByHotel_IdAndAvailableTrue(Long hotelId);

    List<Room> findByHotel_IdAndCapacityGreaterThanEqualAndPricePerNightLessThanEqual(
            Long hotelId,
            Integer capacity,
            BigDecimal maxPrice
    );

    boolean existsByHotel_IdAndRoomNumberIgnoreCase(Long hotelId, String roomNumber);

    boolean existsByHotel_IdAndRoomNumberIgnoreCaseAndIdNot(Long hotelId, String roomNumber, Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
    Optional<Room> findByIdAndHotel_Id(Long roomId, Long hotelId);

}