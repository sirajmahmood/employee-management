package com.learning.employeemanagement.repository;

import com.learning.employeemanagement.entity.Employee;
import com.learning.employeemanagement.entity.Employee.EmploymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Employee repository — demonstrates several Spring Data JPA features.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // ---- Derived queries (parsed from method names) ----
    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Employee> findByStatus(EmploymentStatus status);

    List<Employee> findByDepartmentId(Long departmentId);

    Page<Employee> findByLastNameContainingIgnoreCase(String lastName, Pageable pageable);

    // ---- JPQL query with named parameters ----
    @Query("SELECT e FROM Employee e WHERE e.salary >= :minSalary AND e.salary <= :maxSalary")
    List<Employee> findBySalaryRange(@Param("minSalary") BigDecimal minSalary,
                                     @Param("maxSalary") BigDecimal maxSalary);

    // ---- Native SQL query ----
    @Query(value = "SELECT * FROM employees WHERE hire_date >= CURRENT_DATE - 365",
           nativeQuery = true)
    List<Employee> findEmployeesHiredInLastYear();

    // ---- Modifying (UPDATE/DELETE) query — needs @Modifying + @Transactional ----
    @Modifying
    @Transactional
    @Query("UPDATE Employee e SET e.status = :status WHERE e.id = :id")
    int updateEmployeeStatus(@Param("id") Long id, @Param("status") EmploymentStatus status);
}
