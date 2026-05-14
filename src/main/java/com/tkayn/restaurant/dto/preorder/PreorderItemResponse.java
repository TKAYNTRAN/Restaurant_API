package com.tkayn.restaurant.dto.preorder;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PreorderItemResponse {
    private Long id;
    private Long menuItemId;
    private String menuItemName;
    private Long comboId;
    private String comboName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private String specialInstructions;
}
