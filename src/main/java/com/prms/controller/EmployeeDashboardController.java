package com.prms.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.prms.dto.TimesheetDTO;
import com.prms.entity.Employee;
import com.prms.entity.Project;
import com.prms.entity.Task;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.serviceImpl.TimesheetServiceImpl;

@Controller
public class EmployeeDashboardController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private TimesheetServiceImpl timesheetService;

    @GetMapping("/employee/profile")
    public String employeeProfile(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Employee employee = employeeRepository.findByEmail(auth.getName()).orElse(null);

        model.addAttribute("employee", employee);

        return "employees/employee-profile";
    }

    @GetMapping("/employee/tasks")
    public String myTasks(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Employee employee = employeeRepository.findByEmail(auth.getName()).orElse(null);

        if (employee != null) {

            model.addAttribute("employee", employee);

            model.addAttribute("tasks",
                    taskRepository.findByEmployeeId(employee.getEmployeeId()));
        }

        return "employees/my-tasks";
    }

    @PostMapping("/employee/task/update-status")
    public String updateTaskStatus(@RequestParam Long taskId,
                                   @RequestParam String status) {

        Task task = taskRepository.findById(taskId).orElse(null);

        if (task != null) {

            task.setStatus(status);

            taskRepository.save(task);
        }

        return "redirect:/employee/tasks";
    }
   
    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Model model) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        Employee employee =
                employeeRepository.findByEmail(auth.getName())
                        .orElse(null);

        if (employee == null) {
            return "redirect:/login";
        }

        Long employeeId = employee.getEmployeeId();

        model.addAttribute("employee", employee);

        // Employee Tasks
        List<Task> tasks =
                taskRepository.findByEmployeeId(employeeId);

        model.addAttribute("tasks", tasks);

        // Dashboard Cards
        long assignedTasks =
                taskRepository.countByEmployeeId(employeeId);

        long completedTasks =
                taskRepository.countByEmployeeIdAndStatus(
                        employeeId,
                        "COMPLETED");

        long todayTasks =
                taskRepository.countByEmployeeIdAndDueDate(
                        employeeId,
                        LocalDate.now());

        long activeProjects =
                projectRepository.countByStatus("ACTIVE");

        int completionPercentage = 0;

        if (assignedTasks > 0) {
            completionPercentage =
                    (int) ((completedTasks * 100) / assignedTasks);
        }

        model.addAttribute("assignedTasks", assignedTasks);
        model.addAttribute("todayTasks", todayTasks);
        model.addAttribute("activeProjects", activeProjects);
        model.addAttribute("completionPercentage", completionPercentage);

        // Timesheet Dashboard Data
        model.addAttribute("pendingTimesheets",
                timesheetService.getPendingCount(employeeId));

        model.addAttribute("weeklyHours",
                timesheetService.getEmployeeHours(employeeId));

        model.addAttribute("timesheets",
                timesheetService.getEmployeeTimesheets(employeeId));

        // Upcoming Tasks
        List<Task> upcomingTasks =
                taskRepository
                        .findByEmployeeIdAndDueDateGreaterThanEqualOrderByDueDateAsc(
                                employeeId,
                                LocalDate.now());

        model.addAttribute("upcomingTasks", upcomingTasks);

        // Active Projects
        List<Project> projects =
                projectRepository.findByStatus("ACTIVE");

        model.addAttribute("projects", projects);

        // Notifications
        model.addAttribute("notifications", new ArrayList<>());

        return "employee-dashboard";
    }
    
    @GetMapping("/timesheet/list")
    public String loadTimesheetPage(Model model, Principal principal) {

        Employee employee = employeeRepository
                .findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Long employeeId = employee.getEmployeeId();

        model.addAttribute("projects", projectRepository.findAll());

        model.addAttribute("tasks",
                taskRepository.findByEmployeeId(employeeId));

        model.addAttribute("timesheets",
                timesheetService.getEmployeeTimesheets(employeeId));

        // Dashboard Cards
        model.addAttribute("totalHours",
                timesheetService.getEmployeeHours(employeeId));

        model.addAttribute("pendingCount",
                timesheetService.getPendingCount(employeeId));

        model.addAttribute("approvedCount",
                timesheetService.getApprovedCount(employeeId));

        model.addAttribute("rejectedCount",
                timesheetService.getRejectedCount(employeeId));

        model.addAttribute("timesheetDTO", new TimesheetDTO());

        return "employees/timesheet-list";
    }

}