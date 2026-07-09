
package com.prms.repository;



import java.time.LocalDate;

import java.util.List;



import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;



import com.prms.entity.Task;



@Repository

public interface TaskRepository extends JpaRepository<Task, Long> {



    List<Task> findByEmployeeId(Long employeeId);



    List<Task> findByStatus(String status);



    List<Task> findByPriority(String priority);



    long countByStatus(String status);



    long countByEmployeeId(Long employeeId);



    long countByEmployeeIdAndStatus(Long employeeId, String status);



    long countByEmployeeIdAndDueDate(Long employeeId, LocalDate dueDate);



    void deleteByProject_ProjectId(Long projectId);



    List<Task> findByEmployeeIdAndDueDateGreaterThanEqualOrderByDueDateAsc(Long employeeId, LocalDate dueDate);



    List<Task> findByProject_ManagerId(Long managerId);



    long countByProject_ManagerId(Long managerId);



    long countByProject_ManagerIdAndStatus(Long managerId, String status);



    List<Task> findByProject_ProjectId(Long projectId);



    long countByProject_ProjectId(Long projectId);



    long countByProject_ProjectIdAndStatus(Long projectId, String status);



    List<Task> findByProject_ManagerIdOrderByDueDateAsc(Long managerId);



    List<Task> findByProject_ManagerIdAndStatus(Long managerId, String status);



    List<Task> findByProject_ManagerIdAndProject_ProjectId(Long managerId, Long projectId);



    List<Task> findByProject_ManagerIdAndProject_ProjectIdAndStatus(Long managerId, Long projectId, String status);



    List<Task> findByProject_ManagerIdAndDueDateBetween(Long managerId, LocalDate from, LocalDate to);



    List<Task> findByProject_ManagerIdAndProject_ProjectIdAndDueDateBetween(Long managerId, Long projectId, LocalDate from, LocalDate to);

}

