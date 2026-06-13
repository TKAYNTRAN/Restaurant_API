package com.tkayn.restaurant.service;

import com.tkayn.restaurant.dto.employee.EmployeeRequest;
import com.tkayn.restaurant.dto.employee.EmployeeResponse;
import com.tkayn.restaurant.dto.employee.EmployeeUpdateRequest;
import com.tkayn.restaurant.entity.Employee;
import com.tkayn.restaurant.enums.EmployeeType;
import com.tkayn.restaurant.exception.BusinessException;
import com.tkayn.restaurant.exception.ResourceNotFoundException;
import com.tkayn.restaurant.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email đã tồn tại", "EMAIL_EXISTS");
        }

        Employee employee = Employee.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .employeeType(request.getEmployeeType())
                .active(true)
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Created employee: {} ({})", saved.getId(), saved.getEmployeeType());

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByType(EmployeeType employeeType) {
        List<Employee> employees = employeeType == null
                ? employeeRepository.findByActiveTrueOrderByCreatedAtDesc()
                : employeeRepository.findByEmployeeTypeAndActiveTrueOrderByCreatedAtDesc(employeeType);

        return employees.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        return mapToResponse(findActiveEmployee(id));
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee employee = findActiveEmployee(id);

        if (!employee.getEmail().equals(request.getEmail())
                && employeeRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email đã tồn tại", "EMAIL_EXISTS");
        }

        employee.setFullName(request.getFullName());
        employee.setEmail(request.getEmail());
        employee.setPhoneNumber(request.getPhoneNumber());
        employee.setEmployeeType(request.getEmployeeType());

        if (request.getActive() != null) {
            employee.setActive(request.getActive());
        }

        Employee updated = employeeRepository.save(employee);
        log.info("Updated employee: {}", id);

        return mapToResponse(updated);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = findActiveEmployee(id);
        employee.setActive(false);
        employeeRepository.save(employee);
        log.info("Deactivated employee: {}", id);
    }

    private Employee findActiveEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        if (!Boolean.TRUE.equals(employee.getActive())) {
            throw new ResourceNotFoundException("Employee", "id", id);
        }

        return employee;
    }

    private EmployeeResponse mapToResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setFullName(employee.getFullName());
        response.setEmail(employee.getEmail());
        response.setPhoneNumber(employee.getPhoneNumber());
        response.setEmployeeType(employee.getEmployeeType());
        response.setActive(employee.getActive());
        response.setCreatedAt(employee.getCreatedAt());
        return response;
    }
}
