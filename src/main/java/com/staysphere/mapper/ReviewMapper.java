package com.staysphere.mapper;

import com.staysphere.dto.ReviewResponse;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Review;
import com.staysphere.entity.User;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        if (review == null) {
            return null;
        }

        Booking booking = review.getBooking();
        Hotel hotel = (booking != null && booking.getRoom() != null) ? booking.getRoom().getHotel() : null;
        User user = booking != null ? booking.getUser() : null;

        return new ReviewResponse(
                review.getId(),
                hotel != null ? hotel.getId() : null,
                hotel != null ? hotel.getName() : null,
                booking != null ? booking.getId() : null,
                user != null ? user.getId() : null,
                user != null ? user.getFullName() : null,
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }

    public List<ReviewResponse> toResponseList(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return Collections.emptyList();
        }
        return reviews.stream().map(this::toResponse).toList();
    }
}