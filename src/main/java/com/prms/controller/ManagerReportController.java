package com.prms.controller;

import java.security.Principal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.prms.dto.ManagerReportDTO;
import com.prms.entity.User;
import com.prms.repository.UserRepository;
import com.prms.service.IAdminNotificationService;
import com.prms.service.IManagerReportService;

@Controller
public class ManagerReportController {

    private final UserRepository userRepository;
    private final IManagerReportService managerReportService;
    private final IAdminNotificationService adminNotificationService;

    public ManagerReportController(UserRepository userRepository,
                                   IManagerReportService managerReportService,
                                   IAdminNotificationService adminNotificationService) {
        this.userRepository = userRepository;
        this.managerReportService = managerReportService;
        this.adminNotificationService = adminNotificationService;
    }

    @GetMapping("/manager/reports")
    public String managerReports(
            @RequestParam(required = false)
            Long projectId,
            @RequestParam(required = false)
            String status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,
            Model model,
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
                managerReportService.getFilteredDashboard(
                        managerId,
                        projectId,
                        status,
                        fromDate,
                        toDate);

        model.addAttribute("manager", manager);
        model.addAttribute("dashboard", dashboard);
        model.addAttribute(
                "projects",
                managerReportService.getProjects(
                        managerId,
                        projectId,
                        status,
                        fromDate,
                        toDate));
        model.addAttribute(
                "projectMembers",
                managerReportService.getProjectMembers(managerId));
        model.addAttribute(
                "tasks",
                managerReportService.getTasks(
                        managerId,
                        projectId,
                        status,
                        fromDate,
                        toDate));
        model.addAttribute(
                "pendingTimesheets",
                managerReportService.getPendingTimesheets(
                        managerId,
                        projectId,
                        fromDate,
                        toDate));
        model.addAttribute("projectId", projectId);
        model.addAttribute("status", status);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);

        // Notification Badge
        model.addAttribute("unreadCount",
                adminNotificationService.getUnreadCount());

        // Notification List (if dashboard has a dropdown)
        model.addAttribute("notifications",
                adminNotificationService.getFilteredNotifications("ALL"));

        return "manager/manager-reports";
    }
}