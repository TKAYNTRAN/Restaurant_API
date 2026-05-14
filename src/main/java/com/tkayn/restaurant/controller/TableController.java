package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.dto.table.TableAvailabilityRequest;
import com.tkayn.restaurant.dto.table.TableResponse;
import com.tkayn.restaurant.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TableResponse>>> getAllTables() {
        return ResponseEntity.ok(ApiResponse.success(tableService.getAllActiveTables()));
    }

    @GetMapping("/area/{areaId}")
    public ResponseEntity<ApiResponse<List<TableResponse>>> getTablesByArea(@PathVariable Long areaId) {
        return ResponseEntity.ok(ApiResponse.success(tableService.getTablesByArea(areaId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TableResponse>> getTableById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(tableService.getTableById(id)));
    }

    @PostMapping("/available")
    public ResponseEntity<ApiResponse<List<TableResponse>>> findAvailableTables(
            @Valid @RequestBody TableAvailabilityRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                tableService.getAvailableTables(request.getStartTime(), request.getEndTime(), request.getNumberOfGuests())));
    }
}
