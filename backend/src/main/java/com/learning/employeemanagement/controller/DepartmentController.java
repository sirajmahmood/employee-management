package com.learning.employeemanagement.controller;

import com.learning.employeemanagement.dto.ApiResponse;
import com.learning.employeemanagement.dto.DepartmentRequestDTO;
import com.learning.employeemanagement.dto.DepartmentResponseDTO;
import com.learning.employeemanagement.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/departments")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<DepartmentResponseDTO> create(@Valid @RequestBody DepartmentRequestDTO req) {
        return ApiResponse.success("Department created", departmentService.create(req));
    }

    @GetMapping
    public ApiResponse<List<DepartmentResponseDTO>> getAll() {
        return ApiResponse.success("All departments", departmentService.getAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<DepartmentResponseDTO> getOne(@PathVariable Long id) {
        return ApiResponse.success("Department found", departmentService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<DepartmentResponseDTO> update(@PathVariable Long id,
                                                     @Valid @RequestBody DepartmentRequestDTO req) {
        return ApiResponse.success("Department updated", departmentService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
