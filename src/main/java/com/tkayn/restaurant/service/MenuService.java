package com.tkayn.restaurant.service;

import com.tkayn.restaurant.entity.Combo;
import com.tkayn.restaurant.entity.MenuCategory;
import com.tkayn.restaurant.entity.MenuItem;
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
    public List<MenuItem> getAllAvailableItems() {
        return menuItemRepository.findByActiveTrueAndAvailableTrue();
    }

    @Transactional(readOnly = true)
    public List<MenuItem> getItemsByCategory(Long categoryId) {
        return menuItemRepository.findByCategoryIdAndActiveTrueAndAvailableTrue(categoryId);
    }

    @Transactional(readOnly = true)
    public MenuItem getMenuItemById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", id));
    }

    @Transactional(readOnly = true)
    public List<Combo> getAllAvailableCombos() {
        return comboRepository.findByActiveTrueAndAvailableTrue();
    }

    @Transactional(readOnly = true)
    public Combo getComboById(Long id) {
        return comboRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Combo", "id", id));
    }
}
