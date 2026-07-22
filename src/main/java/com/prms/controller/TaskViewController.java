package com.prms.controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prms.entity.Employee;
import com.prms.entity.Project;
import com.prms.entity.ProjectMember;
import com.prms.entity.Task;
import com.prms.entity.User;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectMemberRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.UserRepository;
import com.prms.service.IAdminNotificationService;
import com.prms.service.IDashboardService;
import com.prms.service.ITaskService;

@Controller
@RequestMapping("/view/tasks")
public class TaskViewController {
	@Autowired
    private IDashboardService dashboardService;

    @Autowired
    private IAdminNotificationService adminNotificationService;


    private final ITaskService taskService;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    public TaskViewController(ITaskService taskService,
                              ProjectRepository projectRepository,
                              ProjectMemberRepository projectMemberRepository,
                              UserRepository userRepository,
                              EmployeeRepository employeeRepository) {
        this.taskService = taskService;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listTasks(@RequestParam(required = false) String status,
                            @RequestParam(required = false) String priority,
                            Model model,
                            Principal principal,
                            Authentication authentication) {

        User loggedUser = getLoggedUser(principal);
        boolean isManager = hasRole(authentication, "ROLE_PROJECT_MANAGER");
        boolean isEmployee = hasRole(authentication, "ROLE_EMPLOYEE");

        List<Task> taskList;

        if (isManager && loggedUser != null) {
            taskList = taskService.getTasksByManagerId(loggedUser.getId());
            model.addAttribute("dashboardUrl", "/manager/dashboard");
        } else if (isEmployee && loggedUser != null) {
            Employee employee = employeeRepository.findByEmail(loggedUser.getEmail()).orElse(null);
            taskList = employee != null ? taskService.getTasksByEmployeeId(employee.getEmployeeId()) : List.of();
            model.addAttribute("dashboardUrl", "/employee/dashboard");
        } else {
            if (status != null && !status.isBlank()) {
                taskList = taskService.getTasksByStatus(status);
                model.addAttribute("filterStatus", status);
            } else if (priority != null && !priority.isBlank()) {
                taskList = taskService.getTasksByPriority(priority);
                model.addAttribute("filterPriority", priority);
            } else {
                taskList = taskService.getAllTasks();
            }

            model.addAttribute("dashboardUrl", "/admin/dashboard");
        }

        model.addAttribute("tasks", taskList);
        model.addAttribute("employeeNames", buildEmployeeNames(taskList));
        model.addAttribute("isManager", isManager);
        model.addAttribute("isEmployee", isEmployee);
        
        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "recentNotifications",
                adminNotificationService.getRecentNotifications());
        return "tasks/task-list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model,
                              Principal principal,
                              Authentication authentication) {

        User loggedUser = getLoggedUser(principal);
        boolean isManager = hasRole(authentication, "ROLE_PROJECT_MANAGER");

        model.addAttribute("task", new Task());

        if (isManager && loggedUser != null) {
            model.addAttribute("projects", projectRepository.findByManagerId(loggedUser.getId()));
            model.addAttribute("dashboardUrl", "/manager/dashboard");
        } else {
            model.addAttribute("projects", projectRepository.findAll());
            model.addAttribute("dashboardUrl", "/admin/dashboard");
        }

        return "tasks/task-form";
    }

    @GetMapping("/project-members/{projectId}")
    @ResponseBody
    public List<Map<String, String>> getProjectMembers(@PathVariable Long projectId) {
        List<ProjectMember> members = projectMemberRepository.findByProject_ProjectId(projectId);
        List<Map<String, String>> response = new ArrayList<>();

        for (ProjectMember member : members) {
            User user = member.getUser();

            if (user != null && user.getEmail() != null) {
                Employee employee = employeeRepository.findByEmail(user.getEmail()).orElse(null);

                if (employee != null) {
                    Map<String, String> data = new HashMap<>();
                    data.put("id", String.valueOf(employee.getEmployeeId()));
                    data.put("name", employee.getEmployeeName() != null ? employee.getEmployeeName() : user.getFullName());
                    data.put("role", user.getRole() != null ? user.getRole().name() : "");
                    response.add(data);
                }
            }
        }

        return response;
    }

    @PostMapping("/save")
    public String saveTask(@ModelAttribute Task task,
                           @RequestParam(value = "projectId", required = false) Long projectId,
                           RedirectAttributes redirectAttributes,
                           Principal principal,
                           Authentication authentication) {

        User loggedUser = getLoggedUser(principal);
        boolean isManager = hasRole(authentication, "ROLE_PROJECT_MANAGER");

        if (projectId != null) {
            Project project = projectRepository.findById(projectId).orElse(null);

            if (project == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Project not found.");
                return "redirect:/view/tasks";
            }

            if (isManager && loggedUser != null && !project.getManagerId().equals(loggedUser.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "You are not allowed to assign tasks for this project.");
                return "redirect:/view/tasks";
            }

            task.setProject(project);
            task.setProjectDocument(project.getProjectDocument());
        }

        if (task.getEmployeeId() == null || employeeRepository.findById(task.getEmployeeId()).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid employee.");
            return "redirect:/view/tasks/new";
        }

        taskService.saveTask(task);

        redirectAttributes.addFlashAttribute("successMessage", "Task created successfully!");
        return "redirect:/view/tasks";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               Model model,
                               Principal principal,
                               Authentication authentication) {

        Task task = taskService.getTaskById(id);

        if (task == null) {
            return "redirect:/view/tasks";
        }

        User loggedUser = getLoggedUser(principal);
        boolean isManager = hasRole(authentication, "ROLE_PROJECT_MANAGER");

        if (isManager && loggedUser != null && task.getProject() != null && !task.getProject().getManagerId().equals(loggedUser.getId())) {
            return "redirect:/view/tasks";
        }

        model.addAttribute("task", task);

        if (isManager && loggedUser != null) {
            model.addAttribute("projects", projectRepository.findByManagerId(loggedUser.getId()));
            model.addAttribute("dashboardUrl", "/manager/dashboard");
        } else {
            model.addAttribute("projects", projectRepository.findAll());
            model.addAttribute("dashboardUrl", "/admin/dashboard");
        }

        return "tasks/task-form";
    }

    @PostMapping("/update/{id}")
    public String updateTask(@PathVariable Long id,
                             @ModelAttribute Task task,
                             @RequestParam(value = "projectId", required = false) Long projectId,
                             RedirectAttributes redirectAttributes,
                             Principal principal,
                             Authentication authentication) {

        User loggedUser = getLoggedUser(principal);
        boolean isManager = hasRole(authentication, "ROLE_PROJECT_MANAGER");
        Task existingTask = taskService.getTaskById(id);

        if (existingTask == null) {
            return "redirect:/view/tasks";
        }

        if (isManager && loggedUser != null && existingTask.getProject() != null && !existingTask.getProject().getManagerId().equals(loggedUser.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You are not allowed to update this task.");
            return "redirect:/view/tasks";
        }

        if (projectId != null) {
            Project project = projectRepository.findById(projectId).orElse(null);

            if (project == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Project not found.");
                return "redirect:/view/tasks";
            }

            if (isManager && loggedUser != null && !project.getManagerId().equals(loggedUser.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "You are not allowed to assign tasks for this project.");
                return "redirect:/view/tasks";
            }

            task.setProject(project);
            task.setProjectDocument(project.getProjectDocument());
        }

        if (task.getEmployeeId() == null || employeeRepository.findById(task.getEmployeeId()).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid employee.");
            return "redirect:/view/tasks/edit/" + id;
        }

        taskService.updateTask(id, task);

        redirectAttributes.addFlashAttribute("successMessage", "Task updated successfully!");
        return "redirect:/view/tasks";
    }

    @GetMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             Principal principal,
                             Authentication authentication) {

        User loggedUser = getLoggedUser(principal);
        boolean isManager = hasRole(authentication, "ROLE_PROJECT_MANAGER");
        Task task = taskService.getTaskById(id);

        if (task == null) {
            return "redirect:/view/tasks";
        }

        if (isManager && loggedUser != null && task.getProject() != null && !task.getProject().getManagerId().equals(loggedUser.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You are not allowed to delete this task.");
            return "redirect:/view/tasks";
        }

        taskService.deleteTask(id);

        redirectAttributes.addFlashAttribute("successMessage", "Task deleted successfully!");
        return "redirect:/view/tasks";
    }

    private Map<Long, String> buildEmployeeNames(List<Task> tasks) {
        Map<Long, String> employeeNames = new HashMap<>();

        if (tasks == null) {
            return employeeNames;
        }

        for (Task task : tasks) {
            if (task.getEmployeeId() != null) {
                employeeRepository.findById(task.getEmployeeId()).ifPresent(employee -> {
                    employeeNames.put(task.getEmployeeId(), employee.getEmployeeName());
                });
            }
        }

        return employeeNames;
    }

    private User getLoggedUser(Principal principal) {
        if (principal == null) {
            return null;
        }

        return userRepository.findByEmailOrUsername(principal.getName(), principal.getName()).orElse(null);
    }

    private boolean hasRole(Authentication authentication, String role) {
        return authentication != null && authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }
}