package com.prms.controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.prms.dto.ProjectProgressDTO;
import com.prms.dto.TaskReportView;
import com.prms.dto.TimesheetReportDTO;
import com.prms.entity.Employee;
import com.prms.entity.Project;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.TimesheetRepository;
import com.prms.service.IAdminNotificationService;
import com.prms.service.IDashboardService;
import com.prms.service.IEmployeeNotificationService;

@Controller
public class ReportController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TimesheetRepository timesheetRepository;
    
    @Autowired
    private IEmployeeNotificationService employeeNotificationService;
    
    @Autowired
    private IDashboardService dashboardService;

    @Autowired
    private IAdminNotificationService adminNotificationService;


    // ===========================
    // Admin Reports
    // ===========================
    @GetMapping("/admin/reports")
    public String adminReports(Model model) {

        loadReportData(model);
        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "recentNotifications",
                adminNotificationService.getRecentNotifications());

        return "admin_reports";
    }

    // ===========================
    // Employee Reports
    // ===========================
    @GetMapping("/employee/reports")
    public String employeeReports(Model model, Principal principal) {

        Employee employee = employeeRepository
                .findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Long employeeId = employee.getEmployeeId();

        loadReportData(model);

        // Employee Details
        model.addAttribute("employee", employee);

        // Notifications
        model.addAttribute("unreadCount",
                employeeNotificationService.getUnreadCount(employeeId));

        model.addAttribute("recentNotifications",
                employeeNotificationService.getRecentNotifications(employeeId));

        return "reports";
    }

    // ===========================
    // Common Report Data
    // ===========================
    private void loadReportData(Model model) {

        // Projects dropdown
        model.addAttribute("projects", projectRepository.findAll());

        // ===============================
        // Timesheet Report
        // ===============================
        List<TimesheetReportDTO> reports = new ArrayList<>();

        for (Timesheet t : timesheetRepository.findAll()) {

            TimesheetReportDTO dto = new TimesheetReportDTO();

            dto.setEmployeeName(
                    t.getEmployee() != null
                            ? t.getEmployee().getEmployeeName()
                            : "N/A");

            dto.setProjectName(
                    t.getProject() != null
                            ? t.getProject().getProjectName()
                            : "N/A");

            dto.setTaskTitle(
                    t.getTask() != null
                            ? t.getTask().getTitle()
                            : "N/A");

            dto.setHoursWorked(
                    t.getHoursWorked() != null
                            ? t.getHoursWorked().doubleValue()
                            : 0);

            dto.setWorkDate(t.getWorkDate());
            dto.setStatus(t.getStatus());

            reports.add(dto);
        }

        model.addAttribute("reports", reports);

        // ===============================
        // Task Report
        // ===============================
        List<TaskReportView> taskViews = new ArrayList<>();

        for (Task task : taskRepository.findAll()) {

            TaskReportView view = new TaskReportView();

            view.setTitle(task.getTitle());

            view.setProjectName(
                    task.getProject() != null
                            ? task.getProject().getProjectName()
                            : "N/A");

            Employee emp = null;

            if (task.getEmployeeId() != null) {
                emp = employeeRepository
                        .findById(task.getEmployeeId())
                        .orElse(null);
            }

            view.setAssigneeName(
                    emp != null
                            ? emp.getEmployeeName()
                            : "Unassigned");

            view.setPriority(task.getPriority());
            view.setStatus(task.getStatus());
            view.setDueDate(task.getDueDate());

            taskViews.add(view);
        }

        model.addAttribute("tasks", taskViews);

        // ===============================
        // Project Progress Report
        // ===============================
        List<ProjectProgressDTO> projectProgress = new ArrayList<>();

        for (Project project : projectRepository.findAll()) {

            ProjectProgressDTO dto = new ProjectProgressDTO();

            dto.setProjectName(project.getProjectName());

            Employee manager = null;

            if (project.getManagerId() != null) {
                manager = employeeRepository
                        .findById(project.getManagerId())
                        .orElse(null);
            }

            dto.setManagerName(
                    manager != null
                            ? manager.getEmployeeName()
                            : "N/A");

            long completed = taskRepository.findAll()
                    .stream()
                    .filter(t ->
                            t.getProject() != null
                                    && t.getProject().getProjectId().equals(project.getProjectId())
                                    && "COMPLETED".equalsIgnoreCase(t.getStatus()))
                    .count();

            long pending = taskRepository.findAll()
                    .stream()
                    .filter(t ->
                            t.getProject() != null
                                    && t.getProject().getProjectId().equals(project.getProjectId())
                                    && !"COMPLETED".equalsIgnoreCase(t.getStatus()))
                    .count();

            dto.setCompletedTasks(completed);
            dto.setPendingTasks(pending);

            dto.setCompletionPct(
                    project.getProgress() != null
                            ? project.getProgress()
                            : 0);

            dto.setStatus(project.getStatus());

            projectProgress.add(dto);
        }

        model.addAttribute("projectProgress", projectProgress);

        // Dashboard Counts
        model.addAttribute("totalEmployees", employeeRepository.count());
        model.addAttribute("totalProjects", projectRepository.count());
        model.addAttribute("totalTasks", taskRepository.count());
        model.addAttribute("totalTimesheets", timesheetRepository.count());

        // Lists
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("projects", projectRepository.findAll());
        model.addAttribute("timesheets", timesheetRepository.findAll());
    }
}