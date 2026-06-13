package com.tkayn.restaurant.repository;

import com.tkayn.restaurant.entity.Employee;
import com.tkayn.restaurant.enums.EmployeeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmail(String email);
    Optional<Employee> findByEmail(String email);
    List<Employee> findByActiveTrueOrderByCreatedAtDesc();
    List<Employee> findByEmployeeTypeAndActiveTrueOrderByCreatedAtDesc(EmployeeType employeeType);
}
