package com.tkayn.restaurant.dto.preorder;

import com.tkayn.restaurant.enums.PreorderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PreorderResponse {
    private Long id;
    private Long reservationId;
    private BigDecimal totalAmount;
    private PreorderStatus status;
    private String notes;
    private List<PreorderItemResponse> items;
    private LocalDateTime createdAt;
}
