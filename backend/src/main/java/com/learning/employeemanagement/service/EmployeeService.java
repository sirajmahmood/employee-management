package com.learning.employeemanagement.service;

import com.learning.employeemanagement.dto.EmployeeRequestDTO;
import com.learning.employeemanagement.dto.EmployeeResponseDTO;
import com.learning.employeemanagement.entity.Employee.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Programming to an interface is idiomatic Spring — it allows
 * easy swapping of implementations, mocking in tests, and clear contracts.
 */
public interface EmployeeService {
    EmployeeResponseDTO createEmployee(EmployeeRequestDTO request);
    EmployeeResponseDTO getEmployeeById(Long id);
    List<EmployeeResponseDTO> getAllEmployees();
    Page<EmployeeResponseDTO> searchByLastName(String lastName, Pageable pageable);
    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request);
    void deleteEmployee(Long id);
    EmployeeResponseDTO updateStatus(Long id, EmploymentStatus status);
    List<EmployeeResponseDTO> getByDepartment(Long departmentId);
}
