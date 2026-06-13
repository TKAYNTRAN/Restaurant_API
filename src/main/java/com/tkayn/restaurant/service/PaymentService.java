package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.payment.PaymentRequest;
import com.tkayn.restaurant.dto.payment.PaymentResponse;
import com.tkayn.restaurant.entity.Bill;
import com.tkayn.restaurant.entity.Payment;
import com.tkayn.restaurant.enums.PaymentStatus;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.BillRepository;
import com.tkayn.restaurant.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;

    @Transactional
    public PaymentResponse createPayment(PaymentRequest request, Long customerId) {
        Bill bill = billRepository.findById(request.getBillId())
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "id", request.getBillId()));

        if (!bill.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        BigDecimal paidAmount = request.getAmount();
        if (paidAmount == null || paidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Invalid paid amount", "PAYMENT_INVALID_PAID_AMOUNT");
        }

        Payment payment = Payment.builder()
                .bill(bill)
                .customer(bill.getCustomer())
                .amount(paidAmount)
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.COMPLETED)
                .notes(request.getNotes())
                .paidAt(LocalDateTime.now())
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Created payment: {} for bill: {}", saved.getId(), request.getBillId());

        return mapToResponse(saved, bill);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id, Long customerId) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));

        if (!payment.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        return mapToResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBill(Long billId, Long customerId) {
        List<Payment> payments = paymentRepository.findByBillId(billId);
        if (payments.isEmpty()) {
            throw new ResourceNotFoundException("Payment", "billId", billId);
        }

        Payment payment = payments.get(0);
        if (!payment.getCustomer().getId().equals(customerId)) {
            throw new BusinessException("Unauthorized access", "ACCESS_DENIED");
        }

        return mapToResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerPayments(Long customerId) {
        return paymentRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PaymentResponse updatePaymentStatus(Long id, PaymentStatus status) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));

        payment.setStatus(status);
        if (status == PaymentStatus.COMPLETED && payment.getPaidAt() == null) {
            payment.setPaidAt(LocalDateTime.now());
        }
        if (status == PaymentStatus.REFUNDED || status == PaymentStatus.FAILED) {
            payment.setPaidAt(null);
        }

        Payment updated = paymentRepository.save(payment);
        log.info("Updated payment {} status to: {}", id, status);

        return mapToResponse(updated);
    }

    private PaymentResponse mapToResponse(Payment payment, Bill bill) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setBillId(bill.getId());
        response.setReservationId(bill.getReservation().getId());
        response.setCustomerId(payment.getCustomer().getId());
        response.setCustomerName(payment.getCustomer().getFullName());
        response.setAmount(payment.getAmount());
        response.setTotalAmount(bill.getTotalAmount());

        BigDecimal paidAmount = payment.getAmount();
        BigDecimal billRemaining = bill.getRemainingAmount();

        // Calculate change amount (tiền thừa trả lại)
        if (paidAmount.compareTo(billRemaining) > 0) {
            response.setChangeAmount(paidAmount.subtract(billRemaining));
        } else {
            response.setChangeAmount(BigDecimal.ZERO);
        }

        // Calculate remaining amount after this payment
        if (paidAmount.compareTo(billRemaining) >= 0) {
            response.setRemainingAmount(BigDecimal.ZERO);
        } else {
            response.setRemainingAmount(billRemaining.subtract(paidAmount));
        }

        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        response.setNotes(payment.getNotes());
        response.setPaidAt(payment.getPaidAt());
        response.setCreatedAt(payment.getCreatedAt());
        return response;
    }

    private PaymentResponse mapToResponse(Payment payment) {
        Bill bill = payment.getBill();
        if (bill == null) {
            // Handle old payments that don't have a bill
            PaymentResponse response = new PaymentResponse();
            response.setId(payment.getId());
            response.setReservationId(null);
            response.setBillId(null);
            response.setCustomerId(payment.getCustomer().getId());
            response.setCustomerName(payment.getCustomer().getFullName());
            response.setAmount(payment.getAmount());
            response.setTotalAmount(BigDecimal.ZERO);
            response.setChangeAmount(BigDecimal.ZERO);
            response.setRemainingAmount(BigDecimal.ZERO);
            response.setPaymentMethod(payment.getPaymentMethod());
            response.setStatus(payment.getStatus());
            response.setNotes(payment.getNotes());
            response.setPaidAt(payment.getPaidAt());
            response.setCreatedAt(payment.getCreatedAt());
            return response;
        }
        return mapToResponse(payment, bill);
    }
}
