package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.MenuItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByCategoryIdAndActiveTrue(Long categoryId);

    @EntityGraph(attributePaths = "category")
    List<MenuItem> findByActiveTrueAndAvailableTrue();

    @EntityGraph(attributePaths = "category")
    List<MenuItem> findByCategoryIdAndActiveTrueAndAvailableTrue(Long categoryId);

    @EntityGraph(attributePaths = "category")
    @Override
    Optional<MenuItem> findById(Long id);
}
