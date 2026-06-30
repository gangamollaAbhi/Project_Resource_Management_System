package com.prms.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.prms.entity.Timesheet;

@Repository
public interface TimesheetRepository extends JpaRepository<Timesheet, Long> {

    // Find timesheets by employee
    List<Timesheet> findByEmployeeEmployeeId(Long employeeId);

    // Find timesheets by project
    List<Timesheet> findByProjectProjectId(Long projectId);

    // Find timesheets by task
    List<Timesheet> findByTaskTaskId(Long taskId);

    // Find by status
    List<Timesheet> findByStatus(String status);

    // Find by work date
    List<Timesheet> findByWorkDate(LocalDate workDate);

    // Find between dates
    List<Timesheet> findByWorkDateBetween(LocalDate startDate,
                                          LocalDate endDate);

    // Count total timesheets
    long count();

    // Count pending timesheets
    long countByStatus(String status);

    // Total worked hours
    @Query("SELECT COALESCE(SUM(t.hoursWorked),0) FROM Timesheet t")
    Double getTotalHours();

    // Total hours by employee
    @Query("""
           SELECT COALESCE(SUM(t.hoursWorked),0)
           FROM Timesheet t
           WHERE t.employee.employeeId = :employeeId
           """)
    Double getEmployeeHours(Long employeeId);

    // Recent timesheets
    List<Timesheet> findTop10ByOrderByWorkDateDesc();

}