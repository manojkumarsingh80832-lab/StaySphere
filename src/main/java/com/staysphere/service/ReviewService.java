package com.staysphere.service;

import com.staysphere.dto.ReviewRequest;
import com.staysphere.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ReviewService {

    Review createReview(ReviewRequest request, Long userId);

    Review updateReview(Long reviewId, ReviewRequest request, Long requesterId, boolean isAdmin);

    void deleteReview(Long reviewId, Long requesterId, boolean isAdmin);

    Review getReviewById(Long reviewId);

    List<Review> getReviewsByHotel(Long hotelId);

    List<Review> getReviewsByUser(Long userId);

    Double getHotelAverageRating(Long hotelId);
    Page<Review> getReviewsByHotelPaged(Long hotelId, Pageable pageable);
}