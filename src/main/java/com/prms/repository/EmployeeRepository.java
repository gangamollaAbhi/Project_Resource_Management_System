package com.prms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.prms.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    long countByStatus(String status);
}
