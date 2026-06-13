package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.dto.bill.BillResponse;
import com.tkayn.restaurant.security.CustomUserDetails;
import com.tkayn.restaurant.service.BillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BillResponse>> getBillById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = ((CustomUserDetails) userDetails).getId();
        return ResponseEntity.ok(ApiResponse.success(billService.getBillById(id, customerId)));
    }

    @GetMapping("/by-reservation/{reservationId}")
    public ResponseEntity<ApiResponse<BillResponse>> getBillByReservation(
            @PathVariable Long reservationId,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = ((CustomUserDetails) userDetails).getId();
        return ResponseEntity.ok(ApiResponse.success(billService.getBillByReservation(reservationId, customerId)));
    }

    @GetMapping("/my-bills")
    public ResponseEntity<ApiResponse<List<BillResponse>>> getMyBills(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long customerId = ((CustomUserDetails) userDetails).getId();
        return ResponseEntity.ok(ApiResponse.success(billService.getCustomerBills(customerId)));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<BillResponse>>> getAllBills() {
        return ResponseEntity.ok(ApiResponse.success(billService.getAllBills()));
    }
}
