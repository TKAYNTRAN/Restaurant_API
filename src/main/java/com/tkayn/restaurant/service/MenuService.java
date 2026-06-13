package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.menu.ComboResponse;
import com.tkayn.restaurant.dto.menu.MenuItemResponse;
import com.tkayn.restaurant.entity.Combo;
import com.tkayn.restaurant.entity.MenuCategory;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.ComboRepository;
import com.tkayn.restaurant.repository.MenuCategoryRepository;
import com.tkayn.restaurant.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final ComboRepository comboRepository;

    @Transactional(readOnly = true)
    public List<MenuCategory> getAllActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public MenuCategory getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getAllAvailableItems() {
        return menuItemRepository.findByActiveTrueAndAvailableTrue().stream()
                .map(MenuItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponse> getItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryIdAndActiveTrueAndAvailableTrue(categoryId).stream()
                .map(MenuItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public MenuItemResponse getMenuItemById(Long id) {
        return menuItemRepository.findById(id)
                .map(MenuItemResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", id));
    }

    @Transactional(readOnly = true)
    public List<ComboResponse> getAllAvailableCombos() {
        return comboRepository.findByActiveTrueAndAvailableTrue().stream()
                .map(ComboResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ComboResponse getComboById(Long id) {
        return comboRepository.findById(id)
                .map(ComboResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Combo", "id", id));
    }
}
