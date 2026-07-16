package com.prms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.prms.entity.EmployeeNotification;

public interface EmployeeNotificationRepository
        extends JpaRepository<EmployeeNotification, Long> {

    List<EmployeeNotification>
        findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<EmployeeNotification>
        findTop5ByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<EmployeeNotification>
        findByEmployeeIdAndReadFalseOrderByCreatedAtDesc(Long employeeId);

    long countByEmployeeIdAndReadFalse(Long employeeId);
    
    
    List<EmployeeNotification>
    findByEmployeeIdAndReadTrueOrderByCreatedAtDesc(Long employeeId);

    List<EmployeeNotification>
    findByEmployeeIdAndTypeIgnoreCaseOrderByCreatedAtDesc(
            Long employeeId,
            String type);
}