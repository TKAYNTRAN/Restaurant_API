package com.tkayn.restaurant.dto.payment;

import com.tkayn.restaurant.enums.PaymentMethod;
import com.tkayn.restaurant.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentResponse {
    private Long id;
    private Long billId;
    private Long reservationId;
    private Long customerId;
    private String customerName;
    private BigDecimal amount;
    private BigDecimal totalAmount;
    private BigDecimal changeAmount;
    private BigDecimal remainingAmount;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private String notes;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
