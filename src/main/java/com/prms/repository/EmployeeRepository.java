package com.prms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.prms.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByEmployeeNameContainingIgnoreCase(String employeeName);

    long countByStatus(String status);

    Optional<Employee> findByEmail(String email);
    
 // Custom query to handle keyword searching AND optional department filtering
    @Query("SELECT e FROM Employee e WHERE " +
            "(:keyword IS NULL OR :keyword = '' OR LOWER(e.employeeName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (:department IS NULL OR :department = '' " +
            "OR e.department = :department " +
            "OR (:department = 'HR' AND (e.department = 'Human Resource' OR e.department = 'Human Resources')))")
     List<Employee> searchEmployees(@Param("keyword") String keyword, 
                                    @Param("department") String department);
 
}