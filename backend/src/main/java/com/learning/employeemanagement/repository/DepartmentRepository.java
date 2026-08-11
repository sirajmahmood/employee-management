package com.learning.employeemanagement.repository;

import com.learning.employeemanagement.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @Repository  → marks this as a DAO bean; enables exception translation
 *                (Spring converts JPA exceptions to DataAccessException).
 *
 * Extending JpaRepository gives us, for free:
 *   save, findById, findAll, deleteById, count, existsById, ...
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * Derived query — Spring Data JPA generates the SQL from the method name.
     */
    Optional<Department> findByName(String name);

    boolean existsByName(String name);
}
