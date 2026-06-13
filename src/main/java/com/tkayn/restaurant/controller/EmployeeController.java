package com.tkayn.restaurant.controller;

import com.tkayn.restaurant.dto.ApiResponse;
import com.tkayn.restaurant.dto.employee.EmployeeRequest;
import com.tkayn.restaurant.dto.employee.EmployeeResponse;
import com.tkayn.restaurant.dto.employee.EmployeeUpdateRequest;
import com.tkayn.restaurant.enums.EmployeeType;
import com.tkayn.restaurant.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Thêm nhân viên thành công",
                employeeService.createEmployee(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees(
            @RequestParam(required = false) EmployeeType employeeType) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeesByType(employeeType)));
    }

    @GetMapping("/by-type/{employeeType}")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getEmployeesByType(
            @PathVariable EmployeeType employeeType) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeesByType(employeeType)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(employeeService.getEmployeeById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật nhân viên thành công",
                employeeService.updateEmployee(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa nhân viên thành công", null));
    }
}
