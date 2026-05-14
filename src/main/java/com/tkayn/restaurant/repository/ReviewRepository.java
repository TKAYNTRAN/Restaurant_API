package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    Optional<Review> findByReservationId(Long reservationId);
    List<Review> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Review> findByActiveTrueOrderByCreatedAtDesc();

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.active = true")
    Double calculateAverageRating();

    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.active = true GROUP BY r.rating")
    List<Object[]> countReviewsByRating();
}
