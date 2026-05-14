package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.reservation.ReservationRequest;
import com.tkayn.restaurant.dto.reservation.ReservationResponse;
import com.tkayn.restaurant.entity.Reservation;
import com.tkayn.restaurant.entity.RestaurantTable;
import com.tkayn.restaurant.entity.User;
import com.tkayn.restaurant.enums.ReservationStatus;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.ReservationRepository;
import com.tkayn.restaurant.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;

    @Transactional
    public ReservationResponse createReservation(ReservationRequest request, Long customerId) {
        RestaurantTable table = tableRepository.findById(request.getTableId())
                .orElseThrow(() -> new ResourceNotFoundException("Table", "id", request.getTableId()));

        // Validate capacity
        if (request.getNumberOfGuests() > table.getCapacity()) {
            throw new BusinessException("Số lượng khách vượt quá sức chứa của bàn", "TABLE_CAPACITY_EXCEEDED");
        }

        // Validate time conflict
        Long conflicts = tableRepository.countConflictingReservations(
                table.getId(), request.getReservationTime(), request.getEndTime());
        if (conflicts > 0) {
            throw new BusinessException("Bàn đã được đặt trong khoảng thời gian này", "RESERVATION_TIME_CONFLICT");
        }

        // Create reservation
        Reservation reservation = Reservation.builder()
                .customer(User.builder().id(customerId).build())
                .table(table)
                .reservationTime(request.getReservationTime())
                .endTime(request.getEndTime())
                .numberOfGuests(request.getNumberOfGuests())
                .specialRequests(request.getSpecialRequests())
                .status(ReservationStatus.PENDING)
                .confirmationCode(UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .build();

        Reservation saved = reservationRepository.save(reservation);
        log.info("Created reservation: {} for customer: {}", saved.getId(), customerId);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));

        // Check ownership or admin
        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access to reservation", "ACCESS_DENIED");
        }

        return mapToResponse(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getCustomerReservations(Long customerId) {
        return reservationRepository.findByCustomerIdOrderByReservationTimeDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ReservationResponse> getReservationsByStatus(ReservationStatus status, Pageable pageable) {
        return reservationRepository.findByStatusOrderByReservationTimeDesc(status, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public ReservationResponse updateReservationStatus(Long id, ReservationStatus status) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));

        reservation.setStatus(status);
        Reservation updated = reservationRepository.save(reservation);
        log.info("Updated reservation {} status to: {}", id, status);

        return mapToResponse(updated);
    }

    @Transactional
    public void cancelReservation(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));

        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access to reservation", "ACCESS_DENIED");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED ||
            reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel this reservation", "INVALID_STATUS");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
        log.info("Cancelled reservation: {}", id);
    }

    @Transactional(readOnly = true)
    public boolean isTableAvailable(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        Long conflicts = tableRepository.countConflictingReservations(tableId, startTime, endTime);
        return conflicts == 0;
    }

    @Transactional(readOnly = true)
    public List<RestaurantTable> findAvailableTables(Integer guests, LocalDateTime startTime, LocalDateTime endTime) {
        return tableRepository.findAvailableTables(guests, startTime, endTime);
    }

    private ReservationResponse mapToResponse(Reservation reservation) {
        ReservationResponse response = new ReservationResponse();
        response.setId(reservation.getId());
        response.setCustomerId(reservation.getCustomer().getId());
        response.setCustomerName(reservation.getCustomer().getFullName());
        response.setTableId(reservation.getTable().getId());
        response.setTableNumber(reservation.getTable().getTableNumber());
        response.setReservationTime(reservation.getReservationTime());
        response.setEndTime(reservation.getEndTime());
        response.setNumberOfGuests(reservation.getNumberOfGuests());
        response.setSpecialRequests(reservation.getSpecialRequests());
        response.setStatus(reservation.getStatus());
        response.setConfirmationCode(reservation.getConfirmationCode());
        response.setCreatedAt(reservation.getCreatedAt());
        response.setHasPreorder(reservation.getPreorders() != null && !reservation.getPreorders().isEmpty());
        response.setHasReview(reservation.getReview() != null);
        return response;
    }
}
