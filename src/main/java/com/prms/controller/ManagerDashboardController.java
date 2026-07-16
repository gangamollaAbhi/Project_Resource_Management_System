package com.prms.controller;

import java.security.Principal;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prms.entity.Project;
import com.prms.entity.Task;
import com.prms.entity.User;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.UserRepository;
import com.prms.service.IAdminNotificationService;
import com.prms.service.ITimesheetService_Manager;

@Controller
public class ManagerDashboardController {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;
    private final ITimesheetService_Manager timesheetServiceManager;
    private final IAdminNotificationService notificationService;

    public ManagerDashboardController(
            UserRepository userRepository,
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            EmployeeRepository employeeRepository,
            ITimesheetService_Manager timesheetServiceManager,
            IAdminNotificationService notificationService) {

        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.employeeRepository = employeeRepository;
        this.timesheetServiceManager = timesheetServiceManager;
        this.notificationService = notificationService;
    }

    @GetMapping("/manager/dashboard")
    public String managerDashboard(
            Model model,
            Principal principal) {

        if (principal == null) {
            return "redirect:/auth/login";
        }

        User manager = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/auth/login";
        }

        Long managerId = manager.getId();

        model.addAttribute("manager", manager);

        model.addAttribute(
                "myProjects",
                projectRepository.findByManagerId(managerId));

        model.addAttribute(
                "myTasks",
                taskRepository.findByProject_ManagerId(managerId));

        model.addAttribute(
                "totalProjects",
                projectRepository.countByManagerId(managerId));

        model.addAttribute(
                "activeProjects",
                projectRepository.countByManagerIdAndStatus(
                        managerId,
                        "IN_PROGRESS"));

        model.addAttribute(
                "plannedProjects",
                projectRepository.countByManagerIdAndStatus(
                        managerId,
                        "PLANNED"));

        model.addAttribute(
                "completedProjects",
                projectRepository.countByManagerIdAndStatus(
                        managerId,
                        "COMPLETED"));

        model.addAttribute(
                "totalTasks",
                taskRepository.countByProject_ManagerId(managerId));

        model.addAttribute(
                "pendingTasks",
                taskRepository.countByProject_ManagerIdAndStatus(
                        managerId,
                        "PENDING"));

        model.addAttribute(
                "inProgressTasks",
                taskRepository.countByProject_ManagerIdAndStatus(
                        managerId,
                        "IN_PROGRESS"));

        model.addAttribute(
                "completedTasks",
                taskRepository.countByProject_ManagerIdAndStatus(
                        managerId,
                        "COMPLETED"));

        model.addAttribute(
                "unreadNotificationCount",
                notificationService.getUnreadCount());

        return "manager/manager-dashboard";
    }

    @GetMapping("/manager/tasks/new")
    public String showManagerAddTaskForm(
            Model model,
            Principal principal) {

        if (principal == null) {
            return "redirect:/auth/login";
        }

        User manager = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("task", new Task());

        model.addAttribute(
                "projects",
                projectRepository.findByManagerId(manager.getId()));

        return "manager/task-form";
    }

    @PostMapping("/manager/tasks/save")
    public String saveManagerTask(
            @ModelAttribute Task task,
            @RequestParam(
                    value = "projectId",
                    required = false)
            Long projectId,
            RedirectAttributes redirectAttributes,
            Principal principal) {

        if (principal == null) {
            return "redirect:/auth/login";
        }

        User manager = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/auth/login";
        }

        if (projectId == null) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please select a project.");

            return "redirect:/manager/tasks/new";
        }

        Project project = projectRepository
                .findById(projectId)
                .orElse(null);

        if (project == null
                || project.getManagerId() == null
                || !project.getManagerId().equals(manager.getId())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You are not allowed to assign tasks for this project.");

            return "redirect:/manager/dashboard";
        }

        if (task.getEmployeeId() == null
                || employeeRepository.findById(
                        task.getEmployeeId()).isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please select a valid employee.");

            return "redirect:/manager/tasks/new";
        }

        task.setProject(project);
        task.setProjectDocument(project.getProjectDocument());

        taskRepository.save(task);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Task created successfully!");

        return "redirect:/manager/dashboard";
    }

    @GetMapping("/manager/timesheet_approval")
    public String timesheetApproval(Model model) {

        model.addAttribute(
                "timesheets",
                timesheetServiceManager.getAllTimesheets());

        model.addAttribute(
                "totalTimesheets",
                timesheetServiceManager.getTotalTimesheets());

        model.addAttribute(
                "pendingCount",
                timesheetServiceManager.getPendingTimesheets());

        model.addAttribute(
                "approvedCount",
                timesheetServiceManager.getApprovedTimesheets());

        model.addAttribute(
                "rejectedCount",
                timesheetServiceManager.getRejectedTimesheets());

        return "timesheet_approval";
    }

    @GetMapping("/approve/{id}")
    public String approveTimesheet(
            @PathVariable Long id) {

        timesheetServiceManager.approveTimesheet(id);

        return "redirect:/manager/timesheet_approval";
    }

    @GetMapping("/reject/{id}")
    public String rejectTimesheet(
            @PathVariable Long id) {

        timesheetServiceManager.rejectTimesheet(id);

        return "redirect:/manager/timesheet_approval";
    }

    @GetMapping("/manager/profile")
    public String managerProfile(
            Model model,
            Principal principal) {

        if (principal == null) {
            return "redirect:/auth/login";
        }

        User manager = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("manager", manager);

        return "manager/manager-profile";
    }

    @GetMapping("/manager/team-members")
    public String teamMembers(
            Model model,
            Principal principal) {

        if (principal == null) {
            return "redirect:/auth/login";
        }

        User manager = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/auth/login";
        }

        Long managerId = manager.getId();

        List<Task> tasks =
                taskRepository.findByProject_ManagerId(managerId);

        List<Long> employeeIds = tasks.stream()
                .map(Task::getEmployeeId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        model.addAttribute("manager", manager);

        model.addAttribute(
                "employees",
                employeeRepository.findByEmployeeIdIn(employeeIds));

        model.addAttribute(
                "unreadNotificationCount",
                notificationService.getUnreadCount());

        return "manager/team-members";
    }
}