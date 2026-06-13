package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.table.TableResponse;
import com.tkayn.restaurant.entity.RestaurantTable;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TableService {

    private final RestaurantTableRepository tableRepository;

    @Transactional(readOnly = true)
    public List<TableResponse> getAllActiveTables() {
        return tableRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getTablesByArea(Long areaId) {
        return tableRepository.findByAreaIdAndActiveTrue(areaId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TableResponse getTableById(Long id) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table", "id", id));
        return mapToResponse(table);
    }

    @Transactional(readOnly = true)
    public List<TableResponse> getAvailableTables(LocalDateTime startTime, LocalDateTime endTime, Integer guests) {
        return tableRepository.findAvailableTables(guests, startTime, endTime)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TableResponse mapToResponse(RestaurantTable table) {
        TableResponse response = new TableResponse();
        response.setId(table.getId());
        response.setTableNumber(table.getTableNumber());
        response.setCapacity(table.getCapacity());
        response.setAreaId(table.getArea().getId());
        response.setAreaName(table.getArea().getName());
        response.setPrice(table.getPrice());
        response.setStatus(table.getStatus());
        response.setActive(table.getActive());
        return response;
    }
}
