package com.prms.service;

import java.util.List;

import com.prms.dto.ProjectProgressDTO;
import com.prms.dto.TaskReportView;
import com.prms.dto.TimesheetReportDTO;

import jakarta.servlet.http.HttpServletResponse;

public interface EmployeeReportService {

    List<TimesheetReportDTO> getTimesheetReports();

    List<TaskReportView> getTaskReports();

    List<ProjectProgressDTO> getProjectProgressReports();

	
}
