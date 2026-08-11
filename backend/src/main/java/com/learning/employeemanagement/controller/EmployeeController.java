package com.learning.employeemanagement.controller;

import com.learning.employeemanagement.dto.ApiResponse;
import com.learning.employeemanagement.dto.EmployeeRequestDTO;
import com.learning.employeemanagement.dto.EmployeeResponseDTO;
import com.learning.employeemanagement.entity.Employee.EmploymentStatus;
import com.learning.employeemanagement.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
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
 *
 * OpenAPI 3.x: @Tag groups this controller's operations in the generated spec;
 * @Operation / @ApiResponses document each endpoint. Error responses reference
 * the RFC 9457 ProblemDetail schema with media type application/problem+json.
 */
@Slf4j
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Employees", description = "Manage employee records")
public class EmployeeController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final EmployeeService employeeService;

    @Operation(summary = "Create an employee",
            description = "Creates a new employee record. Email must be unique.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Employee created"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "Duplicate email",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<EmployeeResponseDTO> create(@Valid @RequestBody EmployeeRequestDTO request) {
        log.info("POST /employees");
        return ApiResponse.success("Employee created", employeeService.createEmployee(request));
    }

    @Operation(summary = "Get an employee by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Employee found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Invalid ID",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Employee not found",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ApiResponse<EmployeeResponseDTO> getOne(
            @Parameter(description = "Employee ID", example = "1")
            @PathVariable @Positive(message = "id must be positive") Long id) {
        return ApiResponse.success("Employee found", employeeService.getEmployeeById(id));
    }

    @Operation(summary = "List all employees")
    @GetMapping
    public ApiResponse<List<EmployeeResponseDTO>> getAll() {
        return ApiResponse.success("All employees", employeeService.getAllEmployees());
    }

    @Operation(summary = "Search employees by last name",
            description = "Paginated search. Supports ?page=, ?size= and ?sort= parameters.")
    @GetMapping("/search")
    public ApiResponse<Page<EmployeeResponseDTO>> search(
            @Parameter(description = "Last name filter (prefix match)")
            @RequestParam(defaultValue = "") String lastName,
            Pageable pageable) {
        return ApiResponse.success("Search results",
                employeeService.searchByLastName(lastName, pageable));
    }

    @Operation(summary = "List employees in a department")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Employees returned"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Department not found",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/department/{departmentId}")
    public ApiResponse<List<EmployeeResponseDTO>> byDepartment(@PathVariable Long departmentId) {
        return ApiResponse.success("Employees by department",
                employeeService.getByDepartment(departmentId));
    }

    @Operation(summary = "Update an employee")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Employee updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Validation failed",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Employee not found",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409",
                    description = "Duplicate email",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    public ApiResponse<EmployeeResponseDTO> update(@PathVariable Long id,
                                                   @Valid @RequestBody EmployeeRequestDTO request) {
        return ApiResponse.success("Employee updated",
                employeeService.updateEmployee(id, request));
    }

    @Operation(summary = "Update employment status",
            description = "Partial update (PATCH) that only changes the employment status.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
                    description = "Status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Employee not found",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PatchMapping("/{id}/status")
    public ApiResponse<EmployeeResponseDTO> updateStatus(@PathVariable Long id,
                                                         @RequestParam EmploymentStatus status) {
        return ApiResponse.success("Status updated",
                employeeService.updateStatus(id, status));
    }

    @Operation(summary = "Delete an employee")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204",
                    description = "Employee deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Employee not found",
                    content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
