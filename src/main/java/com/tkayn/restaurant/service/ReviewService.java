package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.review.ReviewRequest;
import com.tkayn.restaurant.dto.review.ReviewResponse;
import com.tkayn.restaurant.entity.Reservation;
import com.tkayn.restaurant.entity.Review;
import com.tkayn.restaurant.entity.User;
import com.tkayn.restaurant.enums.ReservationStatus;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.ReservationRepository;
import com.tkayn.restaurant.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public ReviewResponse createReview(ReviewRequest request, Long customerId) {
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", request.getReservationId()));

        // Check ownership
        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        // Check if reservation is completed
        if (reservation.getStatus() != ReservationStatus.COMPLETED) {
            throw new BusinessException("Can only review completed reservations", "REVIEW_NOT_ALLOWED");
        }

        // Check if review already exists
        if (reviewRepository.findByReservationId(request.getReservationId()).isPresent()) {
            throw new BusinessException("Review already exists for this reservation", "REVIEW_ALREADY_EXISTS");
        }

        Review review = Review.builder()
                .reservation(reservation)
                .customer(User.builder().id(customerId).build())
                .rating(request.getRating())
                .comment(request.getComment())
                .active(true)
                .build();

        Review saved = reviewRepository.save(review);
        log.info("Created review: {} for reservation: {}", saved.getId(), request.getReservationId());

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));
        return mapToResponse(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getCustomerReviews(Long customerId) {
        return reviewRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllActiveReviews() {
        return reviewRepository.findByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Double getAverageRating() {
        return reviewRepository.calculateAverageRating();
    }

    @Transactional
    public void deleteReview(Long id, Long customerId) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));

        if (!review.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        review.setActive(false);
        reviewRepository.save(review);
        log.info("Deleted review: {}", id);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getReviewStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("averageRating", reviewRepository.calculateAverageRating());

        List<Object[]> ratingCounts = reviewRepository.countReviewsByRating();
        Map<Integer, Long> distribution = new HashMap<>();
        for (Object[] row : ratingCounts) {
            Integer rating = (Integer) row[0];
            Long count = (Long) row[1];
            distribution.put(rating, count);
        }
        stats.put("ratingDistribution", distribution);

        return stats;
    }

    private ReviewResponse mapToResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setReservationId(review.getReservation().getId());
        response.setCustomerId(review.getCustomer().getId());
        response.setCustomerName(review.getCustomer().getFullName());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());
        return response;
    }
}
