package com.tkayn.restaurant.dto.menu;

import com.tkayn.restaurant.entity.Combo;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class ComboResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private Boolean available;
    private List<ComboItemResponse> items;

    public static ComboResponse from(Combo combo) {
        ComboResponse response = new ComboResponse();
        response.setId(combo.getId());
        response.setName(combo.getName());
        response.setDescription(combo.getDescription());
        response.setPrice(combo.getPrice());
        response.setImageUrl(combo.getImageUrl());
        response.setAvailable(combo.getAvailable());
        
        if (combo.getItems() != null) {
            response.setItems(combo.getItems().stream()
                    .map(ComboItemResponse::from)
                    .collect(Collectors.toList()));
        }
        
        return response;
    }
}
