package com.prms.service;

import java.time.LocalDate;
import java.util.List;

import com.prms.dto.ManagerReportDTO;
import com.prms.entity.Project;
import com.prms.entity.ProjectMember;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;

public interface IManagerReportService {

    ManagerReportDTO getDashboard(Long managerId);

    List<Project> getProjects(
            Long managerId,
            Long projectId,
            String status,
            LocalDate fromDate,
            LocalDate toDate);

    List<ProjectMember> getProjectMembers(Long managerId);

    List<Task> getTasks(
            Long managerId,
            Long projectId,
            String status,
            LocalDate fromDate,
            LocalDate toDate);

    List<Timesheet> getPendingTimesheets(
            Long managerId,
            Long projectId,
            LocalDate fromDate,
            LocalDate toDate);
    
    
    ManagerReportDTO getFilteredDashboard(
            Long managerId,
            Long projectId,
            String status,
            LocalDate fromDate,
            LocalDate toDate);

}