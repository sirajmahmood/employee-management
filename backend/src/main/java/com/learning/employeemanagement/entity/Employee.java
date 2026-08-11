package com.learning.employeemanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Employee entity.
 *
 * Annotations of interest:
 *   @EntityListeners(AuditingEntityListener.class)
 *     → hooks Spring Data JPA auditing so @CreatedDate / @LastModifiedDate are auto-set.
 *
 *   @ManyToOne + @JoinColumn → many employees belong to one department.
 *
 *   @Enumerated(EnumType.STRING) → store the enum name (not ordinal) in the DB.
 *
 *   @JsonIgnore → exclude department from JSON serialization to avoid recursion
 *                 (we expose departmentId/departmentName via DTO instead).
 */
@Entity
@Table(name = "employees",
       indexes = {
           @Index(name = "idx_employee_email", columnList = "email", unique = true),
           @Index(name = "idx_employee_dept",  columnList = "department_id")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "department")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal salary;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private EmploymentStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @JsonIgnore
    private Department department;

    // ---- auditing fields (auto-populated by Spring Data JPA) ----
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Derived at runtime — not a JPA-managed field, so no @Transient needed.
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public enum EmploymentStatus {
        ACTIVE, ON_LEAVE, TERMINATED
    }
}
