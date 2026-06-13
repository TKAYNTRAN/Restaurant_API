package com.tkayn.restaurant.dto.employee;

import com.tkayn.restaurant.enums.EmployeeType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EmployeeResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private EmployeeType employeeType;
    private Boolean active;
    private LocalDateTime createdAt;
}
