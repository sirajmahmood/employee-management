package com.learning.employeemanagement.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Department entity.
 *
 * JPA annotations used here:
 *   @Entity     → marks this class as a JPA-managed entity
 *   @Table      → maps to a specific DB table name
 *   @Id         → primary key
 *   @GeneratedValue → auto-generated id strategy
 *   @Column     → fine-grained column mapping (length, nullable, unique)
 *   @OneToMany  → one department has many employees
 *
 * Lombok notes:
 *   We use @Getter/@Setter (not @Data) and exclude the employees collection from
 *   @ToString to avoid the classic bidirectional-relationship infinite-loop trap.
 */
@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "employees")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    /**
     * Bidirectional one-to-many.
     * mappedBy → tells JPA the foreign key lives on the Employee side.
     * cascade  → operations on Department cascade to its Employees.
     * fetch    → load employees lazily (default for @OneToMany, made explicit for clarity).
     */
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Employee> employees = new ArrayList<>();
}
