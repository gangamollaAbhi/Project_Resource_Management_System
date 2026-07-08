package com.prms.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.prms.entity.Timesheet;

@Repository
public interface TimesheetRepository extends JpaRepository<Timesheet, Long> {

    List<Timesheet> findByEmployeeEmployeeId(Long employeeId);

    List<Timesheet> findByProjectProjectId(Long projectId);

    List<Timesheet> findByTaskTaskId(Long taskId);

    List<Timesheet> findByStatus(String status);

    List<Timesheet> findByWorkDate(LocalDate workDate);

    List<Timesheet> findByWorkDateBetween(LocalDate startDate,
                                          LocalDate endDate);

    @Query("""
           SELECT COALESCE(SUM(t.hoursWorked),0)
           FROM Timesheet t
           WHERE t.employee.employeeId = :employeeId
           """)
    Double getEmployeeHours(Long employeeId);

    Long countByEmployeeEmployeeIdAndStatus(Long employeeId,
                                            String status);

    List<Timesheet> findTop10ByOrderByWorkDateDesc();
    
    
    List<Timesheet> findByProject_ManagerId(Long managerId);

    Long countByProject_ManagerIdAndStatus(Long managerId,
                                           String status);
    
    List<Timesheet> findByProject_ManagerIdAndStatus(Long managerId, String status);
    
    
    
    List<Timesheet> findByProject_ManagerIdAndProject_ProjectId(
            Long managerId,
            Long projectId);

    List<Timesheet> findByProject_ManagerIdAndWorkDateBetween(
            Long managerId,
            LocalDate from,
            LocalDate to);

    List<Timesheet> findByProject_ManagerIdAndProject_ProjectIdAndWorkDateBetween(
            Long managerId,
            Long projectId,
            LocalDate from,
            LocalDate to);
}