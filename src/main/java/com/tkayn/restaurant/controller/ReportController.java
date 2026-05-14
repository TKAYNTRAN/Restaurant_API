package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/reservations/count")
    public ResponseEntity<ApiResponse<Long>> getReservationCountByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getReservationCountByDate(date)));
    }

    @GetMapping("/tables/usage")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTableUsageStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getTableUsageStats(startDate, endDate)));
    }

    @GetMapping("/reviews/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReviewStats() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getReviewStats()));
    }
}
