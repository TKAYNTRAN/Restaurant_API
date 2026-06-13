package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.Combo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComboRepository extends JpaRepository<Combo, Long> {
    @EntityGraph(attributePaths = {"items", "items.menuItem", "items.menuItem.category"})
    List<Combo> findByActiveTrue();

    @EntityGraph(attributePaths = {"items", "items.menuItem", "items.menuItem.category"})
    List<Combo> findByActiveTrueAndAvailableTrue();

    @EntityGraph(attributePaths = {"items", "items.menuItem", "items.menuItem.category"})
    Combo findActiveById(Long id);
}
