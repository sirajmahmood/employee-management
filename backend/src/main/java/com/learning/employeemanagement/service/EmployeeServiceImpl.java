package com.learning.employeemanagement.service;

import com.learning.employeemanagement.dto.EmployeeRequestDTO;
import com.learning.employeemanagement.dto.EmployeeResponseDTO;
import com.learning.employeemanagement.entity.Department;
import com.learning.employeemanagement.entity.Employee;
import com.learning.employeemanagement.entity.Employee.EmploymentStatus;
import com.learning.employeemanagement.exception.DuplicateResourceException;
import com.learning.employeemanagement.exception.ResourceNotFoundException;
import com.learning.employeemanagement.repository.DepartmentRepository;
import com.learning.employeemanagement.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Service     → stereotype annotation marking this as a service-layer bean.
 *                Functionally the same as @Component, but semantic.
 *
 * @Transactional(readOnly = true) at class level
 *              → every method runs inside a read-only transaction by default.
 *                Individual methods that write data override with @Transactional.
 *
 * @RequiredArgsConstructor (Lombok) generates a constructor for all `final` fields,
 *              giving us constructor-based dependency injection without writing it.
 *              Spring auto-wires constructor args (no @Autowired needed).
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional   // write op → overrides class-level readOnly = true
    @CacheEvict(value = "employees", allEntries = true)
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO request) {
        log.info("Creating employee with email={}", request.getEmail());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Employee already exists with email: " + request.getEmail());
        }

        Department dept = null;
        if (request.getDepartmentId() != null) {
            dept = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department", "id", request.getDepartmentId()));
        }

        Employee employee = Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .hireDate(request.getHireDate())
                .salary(request.getSalary())
                .status(request.getStatus())
                .department(dept)
                .build();

        Employee saved = employeeRepository.save(employee);

        // fire-and-forget; runs on a different thread thanks to @Async
        notificationService.sendWelcomeEmail(saved.getEmail());

        return toResponseDTO(saved);
    }

    @Override
    @Cacheable(value = "employees", key = "#id")
    public EmployeeResponseDTO getEmployeeById(Long id) {
        log.debug("Fetching employee id={} (cache miss if you see this line)", id);
        Employee e = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        return toResponseDTO(e);
    }

    @Override
    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::toResponseDTO).toList();
    }

    @Override
    public Page<EmployeeResponseDTO> searchByLastName(String lastName, Pageable pageable) {
        return employeeRepository
                .findByLastNameContainingIgnoreCase(lastName, pageable)
                .map(this::toResponseDTO);
    }

    @Override
    @Transactional
    @CacheEvict(value = "employees", key = "#id")
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));

        // email uniqueness check (allow keeping the same email)
        if (!employee.getEmail().equals(request.getEmail())
                && employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Another employee already uses email: " + request.getEmail());
        }

        Department dept = null;
        if (request.getDepartmentId() != null) {
            dept = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department", "id", request.getDepartmentId()));
        }

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setHireDate(request.getHireDate());
        employee.setSalary(request.getSalary());
        employee.setStatus(request.getStatus());
        employee.setDepartment(dept);

        return toResponseDTO(employeeRepository.save(employee));
    }

    @Override
    @Transactional
    @CacheEvict(value = "employees", key = "#id")
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee", "id", id);
        }
        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = "employees", key = "#id")
    public EmployeeResponseDTO updateStatus(Long id, EmploymentStatus status) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        employee.setStatus(status);
        return toResponseDTO(employeeRepository.save(employee));
    }

    @Override
    public List<EmployeeResponseDTO> getByDepartment(Long departmentId) {
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department", "id", departmentId);
        }
        return employeeRepository.findByDepartmentId(departmentId)
                .stream().map(this::toResponseDTO).toList();
    }

    // ---- mapping helper ----
    private EmployeeResponseDTO toResponseDTO(Employee e) {
        return EmployeeResponseDTO.builder()
                .id(e.getId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .fullName(e.getFullName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .hireDate(e.getHireDate())
                .salary(e.getSalary())
                .status(e.getStatus())
                .departmentId(e.getDepartment() != null ? e.getDepartment().getId() : null)
                .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
