package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.dto.preorder.PreorderRequest;
import com.tkayn.restaurant.dto.preorder.PreorderResponse;
import com.tkayn.restaurant.enums.PreorderStatus;
import com.tkayn.restaurant.service.PreorderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.tkayn.restaurant.security.CustomUserDetails;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/preorders")
@RequiredArgsConstructor
public class PreorderController {

    private final PreorderService preorderService;

    @PostMapping
    public ResponseEntity<ApiResponse<PreorderResponse>> createPreorder(
            @Valid @RequestBody PreorderRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Tạo preorder thành công",
                preorderService.createPreorder(request, customerId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PreorderResponse>> getPreorderById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(preorderService.getPreorderById(id)));
    }

    @GetMapping("/by-reservation/{reservationId}")
    public ResponseEntity<ApiResponse<PreorderResponse>> getPreorderByReservation(@PathVariable Long reservationId) {
        return ResponseEntity.ok(ApiResponse.success(preorderService.getPreorderByReservation(reservationId)));
    }

    // Admin endpoints
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<PreorderResponse>>> getAllPreorders() {
        return ResponseEntity.ok(ApiResponse.success(preorderService.getAllPreorders()));
    }

    @GetMapping("/admin/by-status")
    public ResponseEntity<ApiResponse<List<PreorderResponse>>> getPreordersByStatus(
            @RequestParam PreorderStatus status) {
        return ResponseEntity.ok(ApiResponse.success(preorderService.getPreordersByStatus(status)));
    }

    @PutMapping("/admin/{id}/status")
    public ResponseEntity<ApiResponse<PreorderResponse>> updatePreorderStatus(
            @PathVariable Long id,
            @RequestParam PreorderStatus status) {
        return ResponseEntity.ok(ApiResponse.success(preorderService.updatePreorderStatus(id, status)));
    }

    private Long extractUserId(UserDetails userDetails) {
        return ((CustomUserDetails) userDetails).getId();
    }
}
