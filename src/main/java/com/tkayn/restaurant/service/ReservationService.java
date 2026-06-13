package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.reservation.ReservationRequest;
import com.tkayn.restaurant.dto.reservation.ReservationResponse;
import com.tkayn.restaurant.entity.*;
import com.tkayn.restaurant.enums.PaymentMethod;
import com.tkayn.restaurant.enums.PaymentStatus;
import com.tkayn.restaurant.enums.ReservationStatus;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.ReservationRepository;
import com.tkayn.restaurant.repository.RestaurantTableRepository;
import com.tkayn.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
    private final UserRepository userRepository;
    private final BillService billService;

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

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", customerId));

        // Create reservation
        Reservation reservation = Reservation.builder()
                .customer(customer)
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
    public ReservationResponse getReservationById(Long id, Long customerId, boolean isAdmin) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));

        if (!isAdmin && !reservation.getCustomer().getId().equals(customerId)) {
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

        // Create bill when reservation is completed
        if (status == ReservationStatus.COMPLETED) {
            try {
                billService.createBillForReservation(updated);
                log.info("Created bill for completed reservation: {}", id);
            } catch (BusinessException e) {
                log.warn("Failed to create bill for reservation {}: {}", id, e.getMessage());
            }
        }

        return mapToResponse(updated);
    }

    @Transactional
    public void cancelReservation(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));

        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access to reservation", "ACCESS_DENIED");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation đã bị hủy rồi", "ALREADY_CANCELLED");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Reservation đã hoàn thành, không thể hủy", "ALREADY_COMPLETED");
        }

        // Check if reservation has preorder
        boolean hasPreorder = reservation.getPreorders() != null && !reservation.getPreorders().isEmpty();

        // Calculate cancellation fee based on time
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationTime = reservation.getReservationTime();
        long hoursUntilReservation = java.time.Duration.between(now, reservationTime).toHours();

        log.info("Cancellation fee calculation - Hours until reservation: {}, Has preorder: {}", hoursUntilReservation, hasPreorder);

        // If less than 24 hours until reservation, apply fees
        if (hoursUntilReservation < 24) {
            // Calculate table price
            BigDecimal tablePrice = reservation.getTable().getPrice();
            log.info("Table price: {}", tablePrice);

            if (tablePrice == null) {
                log.warn("Table price is null, skipping cancellation fee");
            } else {
                // Calculate 20% of table price
                BigDecimal tableFee = tablePrice.multiply(BigDecimal.valueOf(0.20));

                // If has preorder, also calculate 40% of food cost
                if (hasPreorder) {
                    BigDecimal foodCost = calculateFoodCost(reservation.getPreorders());
                    BigDecimal foodFee = foodCost.multiply(BigDecimal.valueOf(0.40));

                    // Create payment for total fee (table + food)
                    BigDecimal totalFee = tableFee.add(foodFee);
                    log.info("Creating cancellation payment - Table fee: {}, Food fee: {}, Total: {}", tableFee, foodFee, totalFee);
                    createCancellationBillAndPayment(reservation, totalFee, "Phí hủy đặt bàn trước 24h: 20% tiền bàn + 40% tiền món ăn");
                } else {
                    // Create payment for table fee only (20%)
                    log.info("Creating cancellation payment - Table fee only: {}", tableFee);
                    createCancellationBillAndPayment(reservation, tableFee, "Phí hủy đặt bàn trước 24h: 20% tiền bàn");
                }
            }
        } else {
            log.info("No cancellation fee - reservation is more than 24 hours away");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
        log.info("Cancelled reservation: {}", id);
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, ReservationRequest request, Long customerId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));

        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access to reservation", "ACCESS_DENIED");
        }

        // Check if reservation can be updated (within 24 hours of creation)
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime createdAtPlus24h = reservation.getCreatedAt().plusHours(24);
        if (now.isAfter(createdAtPlus24h)) {
            throw new BusinessException("Cannot update reservation after 24 hours from creation", "UPDATE_NOT_ALLOWED");
        }

        // Validate time conflict if table or time is being changed
        if (!request.getTableId().equals(reservation.getTable().getId()) ||
                !request.getReservationTime().equals(reservation.getReservationTime()) ||
                !request.getEndTime().equals(reservation.getEndTime())) {
            
            RestaurantTable table = tableRepository.findById(request.getTableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Table", "id", request.getTableId()));

            // Validate capacity
            if (request.getNumberOfGuests() > table.getCapacity()) {
                throw new BusinessException("Số lượng khách vượt quá sức chứa của bàn", "TABLE_CAPACITY_EXCEEDED");
            }

            // Validate time conflict (excluding current reservation)
            Long conflicts = tableRepository.countConflictingReservationsExcludingId(
                    table.getId(), id, request.getReservationTime(), request.getEndTime());
            if (conflicts > 0) {
                throw new BusinessException("Bàn đã được đặt trong khoảng thời gian này", "RESERVATION_TIME_CONFLICT");
            }

            // Update table
            reservation.setTable(table);
        }

        // Update other fields
        reservation.setReservationTime(request.getReservationTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setNumberOfGuests(request.getNumberOfGuests());
        reservation.setSpecialRequests(request.getSpecialRequests());

        Reservation updated = reservationRepository.save(reservation);
        log.info("Updated reservation: {}", id);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteReservation(Long id, Long customerId) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", id));

        if (!reservation.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access to reservation", "ACCESS_DENIED");
        }

        reservationRepository.delete(reservation);
        log.info("Deleted reservation: {}", id);
    }

    private BigDecimal calculateFoodCost(List<Preorder> preorders) {
        return preorders.stream()
                .map(Preorder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void createCancellationBillAndPayment(Reservation reservation, BigDecimal amount, String notes) {
        // Create bill for cancellation fee
        try {
            var billResponse = billService.createBillForReservation(reservation);
            log.info("Created bill for cancellation fee: {}", billResponse.getId());
        } catch (BusinessException e) {
            log.warn("Bill already exists for reservation, using existing bill: {}", e.getMessage());
        }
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
