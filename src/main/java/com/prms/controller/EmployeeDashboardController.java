package com.prms.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
import com.prms.entity.ProjectMember;
import com.prms.entity.Task;
import com.prms.entity.User;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectMemberRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.UserRepository;
import com.prms.service.ITaskService;
import com.prms.serviceImpl.TimesheetServiceImpl;
import com.prms.service.IEmployeeNotificationService;
@Controller
public class EmployeeDashboardController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TimesheetServiceImpl timesheetService;

    @Autowired
    private ITaskService taskService;
    
    @Autowired
    private IEmployeeNotificationService employeeNotificationService;

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Employee employee = employeeRepository.findByEmail(auth.getName()).orElse(null);

        if (employee == null) {
            return "redirect:/auth/login";
        }

        Long employeeId = employee.getEmployeeId();

        List<Task> tasks = taskRepository.findByEmployeeId(employeeId);

        long assignedTasks = taskRepository.countByEmployeeId(employeeId);
        long completedTasks = taskRepository.countByEmployeeIdAndStatus(employeeId, "COMPLETED");
        long todayTasks = taskRepository.countByEmployeeIdAndDueDate(employeeId, LocalDate.now());

        int completionPercentage = 0;

        if (assignedTasks > 0) {
            completionPercentage = (int) ((completedTasks * 100) / assignedTasks);
        }

        List<Project> projects = getAssignedProjects(auth.getName());

        List<Task> upcomingTasks = taskRepository.findByEmployeeIdAndDueDateGreaterThanEqualOrderByDueDateAsc(
                employeeId,
                LocalDate.now()
        );

        model.addAttribute("employee", employee);
        model.addAttribute("tasks", tasks);
        model.addAttribute("projects", projects);
        model.addAttribute("assignedTasks", assignedTasks);
        model.addAttribute("todayTasks", todayTasks);
        model.addAttribute("activeProjects", projects.size());
        model.addAttribute("completionPercentage", completionPercentage);
        model.addAttribute("pendingTimesheets", timesheetService.getPendingCount(employeeId));
        model.addAttribute("weeklyHours", timesheetService.getEmployeeHours(employeeId));
        model.addAttribute("timesheets", timesheetService.getEmployeeTimesheets(employeeId));
        model.addAttribute("upcomingTasks", upcomingTasks);
        model.addAttribute(
                "recentNotifications",
                employeeNotificationService.getRecentNotifications(employeeId));

        model.addAttribute(
                "unreadCount",
                employeeNotificationService.getUnreadCount(employeeId));

        return "employee-dashboard";
    }

    @GetMapping("/employee/projects")
    public String employeeProjects(Model model, Principal principal) {

        Employee employee = employeeRepository.findByEmail(principal.getName()).orElse(null);

        if (employee == null) {
            return "redirect:/auth/login";
        }

        Long employeeId = employee.getEmployeeId();

        model.addAttribute("employee", employee);
        model.addAttribute("projects", getAssignedProjects(principal.getName()));

        // Notification Count
        model.addAttribute("unreadCount",
                employeeNotificationService.getUnreadCount(employeeId));

        // Optional: If your projects page has a notification dropdown
        model.addAttribute("recentNotifications",
                employeeNotificationService.getRecentNotifications(employeeId));

        return "employees/projects";
    }
    @GetMapping("/employee/profile")
    public String employeeProfile(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Employee employee = employeeRepository.findByEmail(auth.getName()).orElse(null);

        if (employee == null) {
            return "redirect:/auth/login";
        }

        Long employeeId = employee.getEmployeeId();

        model.addAttribute("employee", employee);

        // Notification Count
        model.addAttribute("unreadCount",
                employeeNotificationService.getUnreadCount(employeeId));

        // Recent Notifications (optional, if you have a notification dropdown)
        model.addAttribute("recentNotifications",
                employeeNotificationService.getRecentNotifications(employeeId));

        return "employees/employee-profile";
    }
    

    @GetMapping("/employee/tasks")
    public String myTasks(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Employee employee = employeeRepository.findByEmail(auth.getName()).orElse(null);

        if (employee == null) {
            return "redirect:/auth/login";
        }

        Long employeeId = employee.getEmployeeId();

        model.addAttribute("employee", employee);
        model.addAttribute("tasks", taskRepository.findByEmployeeId(employeeId));

        // Add these two lines
        model.addAttribute("recentNotifications",
                employeeNotificationService.getRecentNotifications(employeeId));

        model.addAttribute("unreadCount",
                employeeNotificationService.getUnreadCount(employeeId));

        return "employees/my-tasks";
    }

    @PostMapping("/employee/task/update-status")
    public String updateTaskStatus(@RequestParam Long taskId,
                                   @RequestParam String status) {
        taskService.updateTaskStatus(taskId, status);
        
        
        
        
        return "redirect:/employee/tasks";
    }

    @GetMapping("/timesheet/list")
    public String loadTimesheetPage(Model model, Principal principal) {
        Employee employee = employeeRepository
                .findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        Long employeeId = employee.getEmployeeId();

        model.addAttribute("projects", getAssignedProjects(principal.getName()));
        model.addAttribute("tasks", taskRepository.findByEmployeeId(employeeId));
        model.addAttribute("timesheets", timesheetService.getEmployeeTimesheets(employeeId));
        model.addAttribute("totalHours", timesheetService.getEmployeeHours(employeeId));
        model.addAttribute("pendingCount", timesheetService.getPendingCount(employeeId));
        model.addAttribute("approvedCount", timesheetService.getApprovedCount(employeeId));
        model.addAttribute("rejectedCount", timesheetService.getRejectedCount(employeeId));
        model.addAttribute("timesheetDTO", new TimesheetDTO());
        
        return "employees/timesheet-list";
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