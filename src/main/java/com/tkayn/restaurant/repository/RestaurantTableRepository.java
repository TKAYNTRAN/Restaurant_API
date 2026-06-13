package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.RestaurantTable;
import com.tkayn.restaurant.enums.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByActiveTrue();
    List<RestaurantTable> findByAreaIdAndActiveTrue(Long areaId);
    List<RestaurantTable> findByStatusAndActiveTrue(TableStatus status);
    List<RestaurantTable> findByCapacityGreaterThanEqualAndActiveTrue(Integer capacity);

    @Query("SELECT t FROM RestaurantTable t WHERE t.capacity >= :guests AND t.active = true " +
           "AND t.id NOT IN (SELECT r.table.id FROM Reservation r " +
           "WHERE r.status NOT IN ('CANCELLED', 'NO_SHOW') " +
           "AND ((r.reservationTime <= :startTime AND r.endTime > :startTime) " +
           "OR (r.reservationTime < :endTime AND r.endTime >= :endTime) " +
           "OR (r.reservationTime >= :startTime AND r.endTime <= :endTime)))")
    List<RestaurantTable> findAvailableTables(@Param("guests") Integer guests,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.status NOT IN ('CANCELLED', 'NO_SHOW') " +
            "AND ((r.reservationTime <= :startTime AND r.endTime > :startTime) " +
            "OR (r.reservationTime < :endTime AND r.endTime >= :endTime) " +
            "OR (r.reservationTime >= :startTime AND r.endTime <= :endTime))")
    Long countConflictingReservations(@Param("tableId") Long tableId,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.table.id = :tableId " +
            "AND r.id <> :excludeId " +
            "AND r.status NOT IN ('CANCELLED', 'NO_SHOW') " +
            "AND ((r.reservationTime <= :startTime AND r.endTime > :startTime) " +
            "OR (r.reservationTime < :endTime AND r.endTime >= :endTime) " +
            "OR (r.reservationTime >= :startTime AND r.endTime <= :endTime))")
    Long countConflictingReservationsExcludingId(@Param("tableId") Long tableId,
                                                 @Param("excludeId") Long excludeId,
                                                 @Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);
}
