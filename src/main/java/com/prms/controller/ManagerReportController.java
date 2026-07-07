package com.prms.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.prms.dto.ManagerReportDTO;
import com.prms.entity.User;
import com.prms.repository.UserRepository;
import com.prms.service.IManagerReportService;

@Controller
public class ManagerReportController {

    private final UserRepository userRepository;
    private final IManagerReportService managerReportService;

    public ManagerReportController(UserRepository userRepository,
                                   IManagerReportService managerReportService) {

        this.userRepository = userRepository;
        this.managerReportService = managerReportService;
    }

    @GetMapping("/manager/reports")
    public String managerReports(Model model,
                                 Principal principal) {

        User manager = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (manager == null) {
            return "redirect:/login";
        }

        Long managerId = manager.getId();

        ManagerReportDTO dashboard =
                managerReportService.getDashboard(managerId);

        model.addAttribute("manager", manager);

        model.addAttribute("dashboard", dashboard);

        model.addAttribute("projects",
                managerReportService.getProjects(managerId));

        model.addAttribute("projectMembers",
                managerReportService.getProjectMembers(managerId));

        model.addAttribute("tasks",
                managerReportService.getTasks(managerId));

        model.addAttribute("pendingTimesheets",
                managerReportService.getPendingTimesheets(managerId));

        return "manager/manager-reports";
    }

}