package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.bill.BillResponse;
import com.tkayn.restaurant.entity.Bill;
import com.tkayn.restaurant.entity.Preorder;
import com.tkayn.restaurant.entity.Reservation;
import com.tkayn.restaurant.enums.BillStatus;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.BillRepository;
import com.tkayn.restaurant.repository.PreorderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillService {

    private final BillRepository billRepository;
    private final PreorderRepository preorderRepository;

    @Transactional
    public BillResponse createBillForReservation(Reservation reservation) {
        if (billRepository.findByReservationId(reservation.getId()).isPresent()) {
            throw new BusinessException("Bill already exists for this reservation", "BILL_ALREADY_EXISTS");
        }

        Preorder preorder = preorderRepository.findByReservationId(reservation.getId())
                .orElseThrow(() -> new BusinessException("No preorder found for this reservation", "BILL_NO_PREORDER"));

        BigDecimal totalAmount = preorder.getTotalAmount();
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Invalid total amount", "BILL_INVALID_AMOUNT");
        }

        Bill bill = Bill.builder()
                .reservation(reservation)
                .customer(reservation.getCustomer())
                .totalAmount(totalAmount)
                .paidAmount(BigDecimal.ZERO)
                .remainingAmount(totalAmount)
                .status(BillStatus.UNPAID)
                .build();

        Bill saved = billRepository.save(bill);
        log.info("Created bill: {} for reservation: {}", saved.getId(), reservation.getId());

        return mapToResponse(saved);
    }

    @Transactional
    public BillResponse updateBillAfterPayment(Long billId, BigDecimal paymentAmount) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "id", billId));

        BigDecimal newPaidAmount = bill.getPaidAmount().add(paymentAmount);
        BigDecimal newRemainingAmount = bill.getTotalAmount().subtract(newPaidAmount);

        bill.setPaidAmount(newPaidAmount);
        bill.setRemainingAmount(newRemainingAmount);

        if (newRemainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            bill.setStatus(BillStatus.PAID);
        } else if (newRemainingAmount.compareTo(BigDecimal.ZERO) < 0) {
            bill.setStatus(BillStatus.OVERPAID);
        } else {
            bill.setStatus(BillStatus.PARTIALLY_PAID);
        }

        Bill updated = billRepository.save(bill);
        log.info("Updated bill: {} after payment of: {}", billId, paymentAmount);

        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public BillResponse getBillById(Long id, Long customerId) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "id", id));

        if (!bill.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        return mapToResponse(bill);
    }

    @Transactional(readOnly = true)
    public BillResponse getBillByReservation(Long reservationId, Long customerId) {
        Bill bill = billRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "reservationId", reservationId));

        if (!bill.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        return mapToResponse(bill);
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getCustomerBills(Long customerId) {
        return billRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BillResponse> getAllBills() {
        return billRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BillResponse mapToResponse(Bill bill) {
        BillResponse response = new BillResponse();
        response.setId(bill.getId());
        response.setReservationId(bill.getReservation().getId());
        response.setCustomerId(bill.getCustomer().getId());
        response.setCustomerName(bill.getCustomer().getFullName());
        response.setTotalAmount(bill.getTotalAmount());
        response.setPaidAmount(bill.getPaidAmount());
        response.setRemainingAmount(bill.getRemainingAmount());
        response.setStatus(bill.getStatus());
        response.setNotes(bill.getNotes());
        response.setCreatedAt(bill.getCreatedAt());
        response.setUpdatedAt(bill.getUpdatedAt());
        return response;
    }
}
