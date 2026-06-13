package com.tkayn.restaurant.dto.menu;

import com.tkayn.restaurant.entity.ComboItem;
import lombok.Data;

@Data
public class ComboItemResponse {
    private Long id;
    private Long menuItemId;
    private String menuItemName;
    private String menuItemDescription;
    private String menuItemIngredients;
    private String menuItemOrigin;
    private String menuItemImageUrl;
    private Long categoryId;
    private String categoryName;
    private Integer quantity;

    public static ComboItemResponse from(ComboItem comboItem) {
        ComboItemResponse response = new ComboItemResponse();
        response.setId(comboItem.getId());
        response.setQuantity(comboItem.getQuantity());
        
        if (comboItem.getMenuItem() != null) {
            response.setMenuItemId(comboItem.getMenuItem().getId());
            response.setMenuItemName(comboItem.getMenuItem().getName());
            response.setMenuItemDescription(comboItem.getMenuItem().getDescription());
            response.setMenuItemIngredients(comboItem.getMenuItem().getIngredients());
            response.setMenuItemOrigin(comboItem.getMenuItem().getOrigin());
            response.setMenuItemImageUrl(comboItem.getMenuItem().getImageUrl());
            
            if (comboItem.getMenuItem().getCategory() != null) {
                response.setCategoryId(comboItem.getMenuItem().getCategory().getId());
                response.setCategoryName(comboItem.getMenuItem().getCategory().getName());
            }
        }
        
        return response;
    }
}
