package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.dto.review.ReviewRequest;
import com.tkayn.restaurant.dto.review.ReviewResponse;
import com.tkayn.restaurant.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.tkayn.restaurant.security.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Tạo đánh giá thành công",
                reviewService.createReview(request, customerId)));
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getMyReviews(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(reviewService.getCustomerReviews(customerId)));
    }

    // Public endpoints
    @GetMapping
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getAllActiveReviews() {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getAllActiveReviews()));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReviewStats() {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewStats()));
    }

    private Long extractUserId(UserDetails userDetails) {
        return ((CustomUserDetails) userDetails).getId();
    }
}
