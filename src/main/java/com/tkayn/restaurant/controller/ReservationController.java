package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.dto.reservation.ReservationRequest;
import com.tkayn.restaurant.dto.reservation.ReservationResponse;
import com.tkayn.restaurant.enums.ReservationStatus;
import com.tkayn.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(
            @Valid @RequestBody ReservationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Đặt bàn thành công",
                reservationService.createReservation(request, customerId)));
    }

    @GetMapping("/my-reservations")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getMyReservations(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(reservationService.getCustomerReservations(customerId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReservationResponse>> getReservationById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(reservationService.getReservationById(id, customerId)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<String>> cancelReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        reservationService.cancelReservation(id, customerId);
        return ResponseEntity.ok(ApiResponse.success("Hủy đặt bàn thành công", null));
    }

    // Admin endpoints
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> getAllReservations() {
        return ResponseEntity.ok(ApiResponse.success(reservationService.getAllReservations()));
    }

    @GetMapping("/admin/by-status")
    public ResponseEntity<ApiResponse<Page<ReservationResponse>>> getReservationsByStatus(
            @RequestParam ReservationStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reservationService.getReservationsByStatus(status, pageable)));
    }

    @PutMapping("/admin/{id}/status")
    public ResponseEntity<ApiResponse<ReservationResponse>> updateReservationStatus(
            @PathVariable Long id,
            @RequestParam ReservationStatus status) {
        return ResponseEntity.ok(ApiResponse.success(reservationService.updateReservationStatus(id, status)));
    }

    private Long extractUserId(UserDetails userDetails) {
        // Implementation depends on how user ID is stored in UserDetails
        return Long.valueOf(userDetails.getUsername());
    }
}
