package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.entity.Combo;
import com.tkayn.restaurant.entity.MenuCategory;
import com.tkayn.restaurant.entity.MenuItem;
import com.tkayn.restaurant.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<MenuCategory>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success(menuService.getAllActiveCategories()));
    }

    @GetMapping("/items")
    public ResponseEntity<ApiResponse<List<MenuItem>>> getAllItems() {
        return ResponseEntity.ok(ApiResponse.success(menuService.getAllAvailableItems()));
    }

    @GetMapping("/categories/{categoryId}/items")
    public ResponseEntity<ApiResponse<List<MenuItem>>> getItemsByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getItemsByCategory(categoryId)));
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<ApiResponse<MenuItem>> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getMenuItemById(id)));
    }

    @GetMapping("/combos")
    public ResponseEntity<ApiResponse<List<Combo>>> getAllCombos() {
        return ResponseEntity.ok(ApiResponse.success(menuService.getAllAvailableCombos()));
    }

    @GetMapping("/combos/{id}")
    public ResponseEntity<ApiResponse<Combo>> getComboById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(menuService.getComboById(id)));
    }
}
