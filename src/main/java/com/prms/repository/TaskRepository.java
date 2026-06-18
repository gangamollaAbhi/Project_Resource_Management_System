package com.prms.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.prms.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    List<Task> findByEmployeeId(Long employeeId);
    List<Task> findByStatus(String status);
    List<Task> findByPriority(String priority);
    List<Task> findByProjectIdAndStatus(Long projectId, String status);

    long countByStatus(String status);
}
