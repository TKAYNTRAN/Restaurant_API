package com.tkayn.restaurant.dto.table;

import com.tkayn.restaurant.enums.TableStatus;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TableResponse {
    private Long id;
    private String tableNumber;
    private Integer capacity;
    private Long areaId;
    private String areaName;
    private BigDecimal price;
    private TableStatus status;
    private Boolean active;
}
