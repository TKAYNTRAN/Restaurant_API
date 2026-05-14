package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.Reservation;
import com.tkayn.restaurant.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByCustomerIdOrderByReservationTimeDesc(Long customerId);
    Page<Reservation> findByStatusOrderByReservationTimeDesc(ReservationStatus status, Pageable pageable);
    Page<Reservation> findByTableIdOrderByReservationTimeDesc(Long tableId, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.reservationTime BETWEEN :start AND :end ORDER BY r.reservationTime")
    List<Reservation> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.status NOT IN ('CANCELLED', 'NO_SHOW') " +
           "AND DATE(r.reservationTime) = DATE(:date)")
    Long countReservationsByDate(@Param("date") LocalDateTime date);

    @Query("SELECT r.table.id, COUNT(r) as count FROM Reservation r " +
           "WHERE r.status NOT IN ('CANCELLED', 'NO_SHOW') " +
           "AND r.reservationTime BETWEEN :start AND :end " +
           "GROUP BY r.table.id ORDER BY count DESC")
    List<Object[]> countReservationsByTable(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
