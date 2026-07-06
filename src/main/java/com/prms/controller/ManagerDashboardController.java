package com.prms.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.prms.entity.User;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.UserRepository;

@Controller
public class ManagerDashboardController {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public ManagerDashboardController(UserRepository userRepository,
                                      ProjectRepository projectRepository,
                                      TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    @GetMapping("/manager/dashboard")
    public String managerDashboard(Model model, Principal principal) {

        User manager = userRepository.findByEmailOrUsername(principal.getName(), principal.getName())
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

        return "manager/manager-dashboard";
    }
}