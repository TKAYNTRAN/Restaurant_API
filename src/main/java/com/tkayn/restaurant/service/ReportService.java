package com.tkayn.restaurant.service;

import com.tkayn.restaurant.repository.ReservationRepository;
import com.tkayn.restaurant.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReservationRepository reservationRepository;
    private final ReviewRepository reviewRepository;

    @Transactional(readOnly = true)
    public Long getReservationCountByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        return reservationRepository.countReservationsByDate(startOfDay);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTableUsageStats(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<Object[]> results = reservationRepository.countReservationsByTable(start, end);
        Map<String, Object> stats = new HashMap<>();

        for (Object[] row : results) {
            Long tableId = (Long) row[0];
            Long count = (Long) row[1];
            stats.put("table_" + tableId, count);
        }

        return stats;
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
}
