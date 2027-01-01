package com.staysphere.repository;

import com.staysphere.entity.Hotel;
import com.staysphere.enums.HotelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByCityIgnoreCase(String city);

    List<Hotel> findByStatus(HotelStatus status);
    Page<Hotel> findByStatus(HotelStatus status, Pageable pageable);
    @Query("""
            SELECT DISTINCT h
            FROM Hotel h
            LEFT JOIN h.rooms r
            WHERE (:status IS NULL OR h.status = :status)
              AND (:city IS NULL OR :city = '' OR LOWER(h.city) = LOWER(:city))
              AND (
                    :keyword IS NULL OR :keyword = '' OR
                    LOWER(h.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(h.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(COALESCE(h.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  )
              AND (:minCapacity IS NULL OR r.capacity >= :minCapacity)
            """)
    List<Hotel> searchHotels(
            @Param("status") HotelStatus status,
            @Param("city") String city,
            @Param("keyword") String keyword,
            @Param("minCapacity") Integer minCapacity
    );
}