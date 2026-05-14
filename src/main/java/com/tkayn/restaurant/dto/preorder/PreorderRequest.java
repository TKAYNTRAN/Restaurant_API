package com.tkayn.restaurant.dto.preorder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PreorderRequest {
    @NotNull(message = "Reservation ID is required")
    private Long reservationId;

    @NotEmpty(message = "At least one item is required")
    @Valid
    private List<PreorderItemRequest> items;

    private String notes;
}
