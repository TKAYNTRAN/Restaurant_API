package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.Preorder;
import com.tkayn.restaurant.enums.PreorderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PreorderRepository extends JpaRepository<Preorder, Long> {
    Optional<Preorder> findByReservationId(Long reservationId);
    List<Preorder> findByStatus(PreorderStatus status);
}
