package com.staysphere.service.impl;

import com.staysphere.dto.ReviewRequest;
import com.staysphere.entity.Booking;
import com.staysphere.entity.Hotel;
import com.staysphere.entity.Review;
import com.staysphere.entity.User;
import com.staysphere.enums.BookingStatus;
import com.staysphere.exception.ResourceNotFoundException;
import com.staysphere.exception.UnauthorizedActionException;
import com.staysphere.repository.BookingRepository;
import com.staysphere.repository.HotelRepository;
import com.staysphere.repository.ReviewRepository;
import com.staysphere.repository.UserRepository;
import com.staysphere.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             BookingRepository bookingRepository,
                             HotelRepository hotelRepository,
                             UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.hotelRepository = hotelRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public Review createReview(ReviewRequest request, Long userId) {
        validateRating(request.rating());

        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + request.bookingId()));

        if (booking.getUser() == null || !booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You can only review your own bookings");
        }

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new IllegalStateException("Reviews are allowed only after COMPLETED stays");
        }

        if (reviewRepository.existsByBooking_Id(booking.getId())) {
            throw new IllegalStateException("A review already exists for booking ID: " + booking.getId());
        }

        Hotel hotel = extractHotel(booking);
        if (hotel == null) {
            throw new ResourceNotFoundException("Hotel not found for booking ID: " + booking.getId());
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setRating(request.rating());
        review.setComment(request.comment() != null ? request.comment().trim() : null);

        Review saved = reviewRepository.save(review);
        refreshHotelRating(hotel.getId());
        return saved;
    }

    @Override
    @Transactional
    public Review updateReview(Long reviewId, ReviewRequest request, Long requesterId, boolean isAdmin) {
        validateRating(request.rating());

        Review review = getReviewById(reviewId);
        verifyReviewOwnerOrAdmin(review, requesterId, isAdmin, "update this review");

        review.setRating(request.rating());
        review.setComment(request.comment() != null ? request.comment().trim() : null);

        Review saved = reviewRepository.save(review);
        Hotel hotel = extractHotel(saved.getBooking());
        if (hotel != null) {
            refreshHotelRating(hotel.getId());
        }
        return saved;
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId, Long requesterId, boolean isAdmin) {
        Review review = getReviewById(reviewId);
        verifyReviewOwnerOrAdmin(review, requesterId, isAdmin, "delete this review");

        Hotel hotel = extractHotel(review.getBooking());
        Long hotelId = hotel != null ? hotel.getId() : null;
        reviewRepository.delete(review);
        if (hotelId != null) {
            refreshHotelRating(hotelId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Review getReviewById(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with ID: " + reviewId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviewsByHotel(Long hotelId) {
        if (!hotelRepository.existsById(hotelId)) {
            throw new ResourceNotFoundException("Hotel not found with ID: " + hotelId);
        }
        return reviewRepository.findByBooking_Room_Hotel_IdOrderByCreatedAtDesc(hotelId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Review> getReviewsByUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }
        return reviewRepository.findByBooking_User_IdOrderByCreatedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Double getHotelAverageRating(Long hotelId) {
        if (!hotelRepository.existsById(hotelId)) {
            throw new ResourceNotFoundException("Hotel not found with ID: " + hotelId);
        }
        Double avg = reviewRepository.calculateAverageRatingByHotelId(hotelId);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    private void validateRating(Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
    }

    private void verifyReviewOwnerOrAdmin(Review review, Long requesterId, boolean isAdmin, String action) {
        if (isAdmin) {
            return;
        }
        User owner = review.getBooking() != null ? review.getBooking().getUser() : null;
        if (owner == null || !owner.getId().equals(requesterId)) {
            throw new UnauthorizedActionException("You are not authorized to " + action);
        }
    }

    private Hotel extractHotel(Booking booking) {
        if (booking == null || booking.getRoom() == null) {
            return null;
        }
        return booking.getRoom().getHotel();
    }

    private void refreshHotelRating(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        if (hotel == null) {
            return;
        }
        Double avg = reviewRepository.calculateAverageRatingByHotelId(hotelId);
        double rounded = avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
        // Agar Hotel entity mein averageRating / rating setter hai toh set kar do:
        // hotel.setAverageRating(rounded);
        // hotelRepository.save(hotel);
    }
    @Override
    @Transactional(readOnly = true)
    public Page<Review> getReviewsByHotelPaged(Long hotelId, Pageable pageable) {
        if (!hotelRepository.existsById(hotelId)) {
            throw new ResourceNotFoundException("Hotel not found with ID: " + hotelId);
        }
        return reviewRepository.findPageByHotelId(hotelId, pageable);
    }
}