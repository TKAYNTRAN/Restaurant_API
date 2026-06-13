package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.Bill;
import com.tkayn.restaurant.enums.BillStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByReservationId(Long reservationId);
    List<Bill> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Bill> findByStatus(BillStatus status);
}
