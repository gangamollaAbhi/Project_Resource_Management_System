package com.prms.controller;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.prms.dto.TimesheetDTO;
import com.prms.entity.Employee;
import com.prms.entity.Project;
import com.prms.entity.ProjectMember;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;
import com.prms.entity.User;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectMemberRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.UserRepository;
import com.prms.service.IEmployeeNotificationService;
import com.prms.service.ITimesheetService;

@Controller
@RequestMapping("/employee")
public class TimesheetController {

    @Autowired
    private ITimesheetService timesheetService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;
    
    @Autowired
    private IEmployeeNotificationService employeeNotificationService;


    @GetMapping("/timesheet/list")
    public String loadTimesheetPage(Model model, Principal principal) {

        Employee employee = employeeRepository
                .findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Long employeeId = employee.getEmployeeId();

        List<Project> assignedProjects = getAssignedProjects(principal.getName());

        // Employee Details
        model.addAttribute("employee", employee);

        // Project & Task Details
        model.addAttribute("projects", assignedProjects);
        model.addAttribute("tasks", taskRepository.findByEmployeeId(employeeId));

        // Timesheet Details
        model.addAttribute("timesheets", timesheetService.getEmployeeTimesheets(employeeId));
        model.addAttribute("totalHours", timesheetService.getEmployeeHours(employeeId));
        model.addAttribute("pendingCount", timesheetService.getPendingCount(employeeId));
        model.addAttribute("approvedCount", timesheetService.getApprovedCount(employeeId));
        model.addAttribute("rejectedCount", timesheetService.getRejectedCount(employeeId));
        model.addAttribute("timesheetDTO", new TimesheetDTO());

        // Notifications
        model.addAttribute("unreadCount",
                employeeNotificationService.getUnreadCount(employeeId));

        model.addAttribute("recentNotifications",
                employeeNotificationService.getRecentNotifications(employeeId));

        return "employees/timesheet-list";
    }

    @PostMapping("/timesheet/save")
    public String saveTimesheet(@ModelAttribute TimesheetDTO dto, Principal principal) {

        if (dto.getProjectId() == null) {
            throw new RuntimeException("Please select a project");
        }

        if (dto.getTaskId() == null) {
            throw new RuntimeException("Please select a task");
        }

        Employee employee = employeeRepository
                .findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<Long> assignedProjectIds = getAssignedProjects(principal.getName())
                .stream()
                .map(Project::getProjectId)
                .collect(Collectors.toList());

        if (!assignedProjectIds.contains(dto.getProjectId())) {
            throw new RuntimeException("You are not assigned to this project");
        }

        Project project = projectRepository
                .findById(dto.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        Task task = taskRepository
                .findById(dto.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!employee.getEmployeeId().equals(task.getEmployeeId())) {
            throw new RuntimeException("You are not assigned to this task");
        }

        Timesheet timesheet = new Timesheet();

        timesheet.setEmployee(employee);
        timesheet.setProject(project);
        timesheet.setTask(task);
        timesheet.setHoursWorked(dto.getHoursWorked());
        timesheet.setWorkDate(dto.getWorkDate());
        timesheet.setRemarks(dto.getRemarks());
        timesheet.setStatus("PENDING");

        timesheetService.saveTimesheet(timesheet);

        return "redirect:/employee/timesheet/list";
    }

    private List<Project> getAssignedProjects(String loginName) {
        User user = userRepository.findByEmailOrUsername(loginName, loginName).orElse(null);

        if (user == null) {
            return List.of();
        }

        return projectMemberRepository.findByUser_Id(user.getId())
                .stream()
                .map(ProjectMember::getProject)
                .collect(Collectors.toList());
    }
}