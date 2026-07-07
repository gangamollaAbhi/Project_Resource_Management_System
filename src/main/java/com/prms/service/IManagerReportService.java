package com.prms.service;

import java.util.List;

import com.prms.dto.ManagerReportDTO;
import com.prms.entity.Project;
import com.prms.entity.ProjectMember;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;

public interface IManagerReportService {

    ManagerReportDTO getDashboard(Long managerId);

    List<Project> getProjects(Long managerId);

    List<ProjectMember> getProjectMembers(Long managerId);

    List<Task> getTasks(Long managerId);

    List<Timesheet> getPendingTimesheets(Long managerId);

}