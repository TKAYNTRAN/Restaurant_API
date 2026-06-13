package com.tkayn.restaurant.dto.menu;

import com.tkayn.restaurant.entity.MenuItem;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MenuItemResponse {
    private Long id;
    private String name;
    private String description;
    private String ingredients;
    private String origin;
    private BigDecimal basePrice;
    private String imageUrl;
    private Long categoryId;
    private String categoryName;
    private Boolean available;

    public static MenuItemResponse from(MenuItem item) {
        MenuItemResponse response = new MenuItemResponse();
        response.setId(item.getId());
        response.setName(item.getName());
        response.setDescription(item.getDescription());
        response.setIngredients(item.getIngredients());
        response.setOrigin(item.getOrigin());
        response.setBasePrice(item.getBasePrice());
        response.setImageUrl(item.getImageUrl());
        response.setAvailable(item.getAvailable());
        if (item.getCategory() != null) {
            response.setCategoryId(item.getCategory().getId());
            response.setCategoryName(item.getCategory().getName());
        }
        return response;
    }
}
