package com.learning.employeemanagement.controller;

import com.learning.employeemanagement.dto.ApiResponse;
import com.learning.employeemanagement.dto.EmployeeRequestDTO;
import com.learning.employeemanagement.dto.EmployeeResponseDTO;
import com.learning.employeemanagement.entity.Employee.EmploymentStatus;
import com.learning.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for /employees.
 *
 * @RestController = @Controller + @ResponseBody
 *      → every method returns JSON by default.
 *
 * @RequestMapping("/employees")   → base path.
 *
 * @CrossOrigin                    → allow the Angular dev server.
 *
 * @Validated                      → enables validation on @PathVariable and
 *                                   @RequestParam values (in addition to @Valid on bodies).
 */
@Slf4j
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "http://localhost:4200")
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * @PostMapping → handles HTTP POST.
     * @Valid       → triggers Bean Validation on the request body.
     * @RequestBody → deserializes JSON to DTO.
     * @ResponseStatus(CREATED) → returns 201 instead of default 200.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EmployeeResponseDTO> create(@Valid @RequestBody EmployeeRequestDTO request) {
        log.info("POST /employees");
        return ApiResponse.success("Employee created", employeeService.createEmployee(request));
    }

    /**
     * @GetMapping  → handles HTTP GET.
     * @PathVariable → binds the {id} URI segment to the method parameter.
     */
    @GetMapping("/{id}")
    public ApiResponse<EmployeeResponseDTO> getOne(
            @PathVariable @Positive(message = "id must be positive") Long id) {
        return ApiResponse.success("Employee found", employeeService.getEmployeeById(id));
    }

    @GetMapping
    public ApiResponse<List<EmployeeResponseDTO>> getAll() {
        return ApiResponse.success("All employees", employeeService.getAllEmployees());
    }

    /**
     * @RequestParam → binds query string params, with default + required attributes.
     * Pageable    → Spring auto-binds ?page=, ?size=, ?sort= from the query string.
     */
    @GetMapping("/search")
    public ApiResponse<Page<EmployeeResponseDTO>> search(
            @RequestParam(defaultValue = "") String lastName,
            Pageable pageable) {
        return ApiResponse.success("Search results",
                employeeService.searchByLastName(lastName, pageable));
    }

    @GetMapping("/department/{departmentId}")
    public ApiResponse<List<EmployeeResponseDTO>> byDepartment(@PathVariable Long departmentId) {
        return ApiResponse.success("Employees by department",
                employeeService.getByDepartment(departmentId));
    }

    @PutMapping("/{id}")
    public ApiResponse<EmployeeResponseDTO> update(@PathVariable Long id,
                                                   @Valid @RequestBody EmployeeRequestDTO request) {
        return ApiResponse.success("Employee updated",
                employeeService.updateEmployee(id, request));
    }

    /**
     * @PatchMapping → demonstrating the verb; here we just flip status.
     */
    @PatchMapping("/{id}/status")
    public ApiResponse<EmployeeResponseDTO> updateStatus(@PathVariable Long id,
                                                         @RequestParam EmploymentStatus status) {
        return ApiResponse.success("Status updated",
                employeeService.updateStatus(id, status));
    }

    /**
     * Returns 204 No Content using ResponseEntity directly — another common style.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
