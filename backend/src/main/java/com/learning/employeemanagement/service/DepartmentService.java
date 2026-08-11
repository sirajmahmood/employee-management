package com.learning.employeemanagement.service;

import com.learning.employeemanagement.dto.DepartmentRequestDTO;
import com.learning.employeemanagement.dto.DepartmentResponseDTO;
import com.learning.employeemanagement.entity.Department;
import com.learning.employeemanagement.exception.DuplicateResourceException;
import com.learning.employeemanagement.exception.ResourceNotFoundException;
import com.learning.employeemanagement.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Transactional
    public DepartmentResponseDTO create(DepartmentRequestDTO request) {
        if (departmentRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Department already exists with name: " + request.getName());
        }
        Department d = Department.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return toDto(departmentRepository.save(d));
    }

    public DepartmentResponseDTO getById(Long id) {
        return toDto(departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id)));
    }

    public List<DepartmentResponseDTO> getAll() {
        return departmentRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public DepartmentResponseDTO update(Long id, DepartmentRequestDTO request) {
        Department d = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
        d.setName(request.getName());
        d.setDescription(request.getDescription());
        return toDto(departmentRepository.save(d));
    }

    @Transactional
    public void delete(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Department", "id", id);
        }
        departmentRepository.deleteById(id);
    }

    private DepartmentResponseDTO toDto(Department d) {
        return DepartmentResponseDTO.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .employeeCount(d.getEmployees() == null ? 0 : d.getEmployees().size())
                .build();
    }
}
