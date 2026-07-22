package com.prms.controller;

import java.lang.ProcessBuilder.Redirect;
import java.security.Principal;
import java.util.List;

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
	private final ITimesheetService_Manager timesheetService_Manager;
	private final IAdminNotificationService notificationService;

	public ManagerDashboardController(
	        UserRepository userRepository,
	        ProjectRepository projectRepository,
	        TaskRepository taskRepository,
	        EmployeeRepository employeeRepository,
	        ITimesheetService_Manager timesheetService_Manager,
	        IAdminNotificationService notificationService) {

	    this.userRepository = userRepository;
	    this.projectRepository = projectRepository;
	    this.taskRepository = taskRepository;
	    this.employeeRepository = employeeRepository;
	    this.timesheetService_Manager = timesheetService_Manager;
	    this.notificationService = notificationService;
	}


	@GetMapping("/manager/dashboard")
	public String managerDashboard(Model model, Principal principal) {

	    User manager = userRepository.findByEmailOrUsername(
	            principal.getName(),
	            principal.getName())
	            .orElse(null);

	    if (manager == null) {
	        return "redirect:/login";
	    }

	    Long managerId = manager.getId();

	    model.addAttribute("manager", manager);
	    model.addAttribute("myProjects", projectRepository.findByManagerId(managerId));
	    model.addAttribute("myTasks", taskRepository.findByProject_ManagerId(managerId));

	    model.addAttribute("totalProjects", projectRepository.countByManagerId(managerId));
	    model.addAttribute("activeProjects", projectRepository.countByManagerIdAndStatus(managerId, "IN_PROGRESS"));
	    model.addAttribute("plannedProjects", projectRepository.countByManagerIdAndStatus(managerId, "PLANNED"));
	    model.addAttribute("completedProjects", projectRepository.countByManagerIdAndStatus(managerId, "COMPLETED"));

	    model.addAttribute("totalTasks", taskRepository.countByProject_ManagerId(managerId));
	    model.addAttribute("pendingTasks", taskRepository.countByProject_ManagerIdAndStatus(managerId, "PENDING"));
	    model.addAttribute("inProgressTasks", taskRepository.countByProject_ManagerIdAndStatus(managerId, "IN_PROGRESS"));
	    model.addAttribute("completedTasks", taskRepository.countByProject_ManagerIdAndStatus(managerId, "COMPLETED"));

	    // Notification Badge
	    model.addAttribute("unreadCount",
	            notificationService.getUnreadCount());

	    // Notification List (if dashboard has a dropdown)
	    model.addAttribute("notifications",
	            notificationService.getFilteredNotifications("ALL"));

	    return "manager/manager-dashboard";
	}


    @GetMapping("/manager/tasks/new")
    public String showManagerAddTaskForm(Model model, Principal principal) {

        User manager = userRepository.findByEmailOrUsername(principal.getName(), principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/login";
        }

        model.addAttribute("task", new Task());
        model.addAttribute("projects", projectRepository.findByManagerId(manager.getId()));

        // Notification Badge
	    model.addAttribute("unreadCount",
	            notificationService.getUnreadCount());

	    // Notification List (if dashboard has a dropdown)
	    model.addAttribute("notifications",
	            notificationService.getFilteredNotifications("ALL"));

        return "manager/task-form";
    }

    @PostMapping("/manager/tasks/save")
    public String saveManagerTask(@ModelAttribute Task task,
                                  @RequestParam(value = "projectId", required = false) Long projectId,
                                  RedirectAttributes redirectAttributes,
                                  Principal principal) {

        User manager = userRepository.findByEmailOrUsername(principal.getName(), principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/login";
        }

        if (projectId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a project.");
            return "redirect:/manager/tasks/new";
        }

        Project project = projectRepository.findById(projectId).orElse(null);

        if (project == null || project.getManagerId() == null || !project.getManagerId().equals(manager.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You are not allowed to assign tasks for this project.");
            return "redirect:/manager/dashboard";
        }

        if (task.getEmployeeId() == null || employeeRepository.findById(task.getEmployeeId()).isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid employee.");
            return "redirect:/manager/tasks/new";
        }

        task.setProject(project);
        task.setProjectDocument(project.getProjectDocument());

        taskRepository.save(task);

        redirectAttributes.addFlashAttribute("successMessage", "Task created successfully!");
        return "redirect:/manager/dashboard";
    }


    @GetMapping("/manager/timesheet_approval")
    public String timesheetApproval(Model model) {

        model.addAttribute("timesheets",
        		timesheetService_Manager.getAllTimesheets());

        model.addAttribute("totalTimesheets",
        		timesheetService_Manager.getTotalTimesheets());

        model.addAttribute("pendingCount",
        		timesheetService_Manager.getPendingTimesheets());

        model.addAttribute("approvedCount",
        		timesheetService_Manager.getApprovedTimesheets());

        model.addAttribute("rejectedCount",
        		timesheetService_Manager.getRejectedTimesheets());
        
        // Notification Badge
	    model.addAttribute("unreadCount",
	            notificationService.getUnreadCount());

	    // Notification List (if dashboard has a dropdown)
	    model.addAttribute("notifications",
	            notificationService.getFilteredNotifications("ALL"));


        return "timesheet_approval";
    }
    
    @GetMapping("/approve/{id}")
    public String approveTimesheet(@PathVariable Long id) {
    	timesheetService_Manager.approveTimesheet(id);
    	return "redirect:/manager/timesheet_approval";
    	
    }
    

    @GetMapping("/reject/{id}")
    public String rejectTimesheet(@PathVariable Long id) {
    	timesheetService_Manager.rejectTimesheet(id);
        return "redirect:/manager/timesheet_approval";
    }
    

    @GetMapping("/manager/profile")
    public String managerProfile(Model model, Principal principal) {

        User manager = userRepository
                .findByEmailOrUsername(principal.getName(), principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/login";
        }

        model.addAttribute("manager", manager);
        
        // Notification Badge
	    model.addAttribute("unreadCount",
	            notificationService.getUnreadCount());

	    // Notification List (if dashboard has a dropdown)
	    model.addAttribute("notifications",
	            notificationService.getFilteredNotifications("ALL"));


        return "manager/manager-profile";
    }
    
    @GetMapping("/manager/team-members")
    public String teamMembers(Model model, Principal principal) {

        User manager = userRepository
                .findByEmailOrUsername(principal.getName(), principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/login";
        }

        Long managerId = manager.getId();
        
        System.out.println("Logged in User = " + principal.getName());
        System.out.println("Manager ID = " + managerId);

        List<Task> tasks = taskRepository.findByProject_ManagerId(managerId);

        List<Long> employeeIds = tasks.stream()
                .map(Task::getEmployeeId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();

        model.addAttribute("employees",
                employeeRepository.findByEmployeeIdIn(employeeIds));
        
        // Notification Badge
	    model.addAttribute("unreadCount",
	            notificationService.getUnreadCount());

	    // Notification List (if dashboard has a dropdown)
	    model.addAttribute("notifications",
	            notificationService.getFilteredNotifications("ALL"));


        return "manager/team-members";
    }
    

}