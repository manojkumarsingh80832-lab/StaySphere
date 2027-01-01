package com.staysphere.controller;

import com.staysphere.dto.PageResponse;
import com.staysphere.dto.ReviewRequest;
import com.staysphere.dto.ReviewResponse;
import com.staysphere.entity.Review;
import com.staysphere.mapper.ReviewMapper;
import com.staysphere.security.CustomUserDetails;
import com.staysphere.service.ReviewService;
import com.staysphere.util.PaginationUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    public ReviewController(ReviewService reviewService,
                            ReviewMapper reviewMapper) {
        this.reviewService = reviewService;
        this.reviewMapper = reviewMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody ReviewRequest request,
                                                       Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Review created = reviewService.createReview(request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewMapper.toResponse(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getReviewById(@PathVariable Long id) {
        return ResponseEntity.ok(reviewMapper.toResponse(reviewService.getReviewById(id)));
    }

    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<List<ReviewResponse>> getHotelReviews(@PathVariable Long hotelId) {
        return ResponseEntity.ok(reviewMapper.toResponseList(reviewService.getReviewsByHotel(hotelId)));
    }

    @GetMapping("/hotel/{hotelId}/paged")
    public ResponseEntity<PageResponse<ReviewResponse>> getHotelReviewsPaged(
            @PathVariable Long hotelId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                direction,
                Set.of("id", "rating", "createdAt"),
                "createdAt"
        );
        Page<ReviewResponse> result = reviewService
                .getReviewsByHotelPaged(hotelId, pageable)
                .map(reviewMapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @GetMapping("/hotel/{hotelId}/average")
    public ResponseEntity getHotelAverageRating(@PathVariable Long hotelId) {
        Double avg = reviewService.getHotelAverageRating(hotelId);
        return ResponseEntity.ok(Map.of("hotelId", hotelId, "averageRating", avg));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<ReviewResponse>> getMyReviews(Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(reviewMapper.toResponseList(reviewService.getReviewsByUser(user.getId())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<ReviewResponse> updateReview(@PathVariable Long id,
                                                       @Valid @RequestBody ReviewRequest request,
                                                       Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Review updated = reviewService.updateReview(id, request, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.ok(reviewMapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id,
                                             Authentication authentication) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        reviewService.deleteReview(id, user.getId(), hasRole(user, "ROLE_ADMIN"));
        return ResponseEntity.noContent().build();
    }

    private boolean hasRole(CustomUserDetails user, String role) {
        return user.getAuthorities().stream().anyMatch(auth -> role.equals(auth.getAuthority()));
    }
}