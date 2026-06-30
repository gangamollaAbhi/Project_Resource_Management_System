package com.prms.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prms.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Employee Tasks
    List<Task> findByEmployeeId(Long employeeId);

    // Status
    List<Task> findByStatus(String status);

    // Priority
    List<Task> findByPriority(String priority);

    // ==========================
    // Admin Dashboard
    // ==========================

    long countByStatus(String status);

    // ==========================
    // Employee Dashboard
    // ==========================

    long countByEmployeeId(Long employeeId);

    long countByEmployeeIdAndStatus(Long employeeId, String status);

    long countByEmployeeIdAndDueDate(Long employeeId, LocalDate dueDate);

    List<Task> findByEmployeeIdAndDueDateGreaterThanEqualOrderByDueDateAsc(
            Long employeeId,
            LocalDate dueDate);

}