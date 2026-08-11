package com.learning.employeemanagement.dto;

import com.learning.employeemanagement.entity.Employee.EmploymentStatus;
import com.learning.employeemanagement.validation.ValidPhone;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Incoming request DTO for create/update.
 *
 * Bean Validation (JSR-380 / Jakarta Validation) annotations:
 *   @NotBlank, @NotNull, @Size, @Email, @Pattern, @Positive,
 *   @DecimalMin, @DecimalMax, @PastOrPresent
 *
 * @ValidPhone is a CUSTOM annotation we define (see validation/ package).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequestDTO {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be 2–50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be 2–50 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    @ValidPhone // custom annotation
    private String phone;

    @PastOrPresent(message = "Hire date cannot be in the future")
    private LocalDate hireDate;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be greater than 0")
    @DecimalMax(value = "9999999.99", message = "Salary is too large")
    private BigDecimal salary;

    @NotNull(message = "Status is required")
    private EmploymentStatus status;

    @Positive(message = "Department id must be positive")
    private Long departmentId;
}
