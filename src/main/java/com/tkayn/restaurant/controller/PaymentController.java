package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.dto.payment.PaymentRequest;
import com.tkayn.restaurant.dto.payment.PaymentResponse;
import com.tkayn.restaurant.enums.PaymentStatus;
import com.tkayn.restaurant.security.CustomUserDetails;
import com.tkayn.restaurant.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> createPayment(
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success("Thanh toán thành công",
                paymentService.createPayment(request, customerId)));
    }

    @GetMapping("/my-payments")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(paymentService.getCustomerPayments(customerId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentById(id, customerId)));
    }

    @GetMapping("/by-bill/{billId}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByBill(
            @PathVariable Long billId,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = extractUserId(userDetails);
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.getPaymentByBill(billId, customerId)));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getAllPayments() {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getAllPayments()));
    }

    @GetMapping("/admin/by-status")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByStatus(
            @RequestParam PaymentStatus status) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentsByStatus(status)));
    }

    @PutMapping("/admin/{id}/status")
    public ResponseEntity<ApiResponse<PaymentResponse>> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam PaymentStatus status) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.updatePaymentStatus(id, status)));
    }

    private Long extractUserId(UserDetails userDetails) {
        return ((CustomUserDetails) userDetails).getId();
    }
}
