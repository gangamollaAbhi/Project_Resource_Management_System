package com.prms.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prms.entity.AdminNotification;
import com.prms.entity.User;
import com.prms.repository.UserRepository;
import com.prms.service.IAdminNotificationService;

@Controller
@RequestMapping("/manager/notifications")
public class ManagerNotificationController {

    private final IAdminNotificationService notificationService;
    private final UserRepository userRepository;

    public ManagerNotificationController(
            IAdminNotificationService notificationService,
            UserRepository userRepository) {

        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    /**
     * Display Manager notifications.
     */
    @GetMapping
    public String showNotifications(
            @RequestParam(
                    name = "filter",
                    required = false,
                    defaultValue = "ALL")
            String filter,
            Model model,
            Principal principal) {

        User manager = getLoggedInManager(principal);

        if (manager == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("manager", manager);

        model.addAttribute(
                "notifications",
                notificationService.getFilteredNotifications(filter));

        model.addAttribute(
                "unreadCount",
                notificationService.getUnreadCount());

        model.addAttribute(
                "selectedFilter",
                filter == null ? "ALL" : filter.toUpperCase());

        return "manager/manager-notifications";
    }

    /**
     * Open a notification, mark it as read and redirect to its action URL.
     */
    @GetMapping("/{id}/open")
    public String openNotification(
            @PathVariable("id") Long notificationId,
            RedirectAttributes redirectAttributes) {

        try {
            AdminNotification notification =
                    notificationService.getNotificationById(notificationId);

            notificationService.markAsRead(notificationId);

            String managerUrl =
                    resolveManagerActionUrl(notification.getActionUrl());

            if (managerUrl != null && !managerUrl.isBlank()) {
                return "redirect:" + managerUrl;
            }

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/manager/notifications";
    }

    /**
     * Mark one notification as read.
     */
    @PostMapping("/{id}/read")
    public String markAsRead(
            @PathVariable("id") Long notificationId,
            RedirectAttributes redirectAttributes) {

        try {
            notificationService.markAsRead(notificationId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Notification marked as read.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/manager/notifications";
    }

    /**
     * Mark all notifications as read.
     */
    @PostMapping("/read-all")
    public String markAllAsRead(
            RedirectAttributes redirectAttributes) {

        notificationService.markAllAsRead();

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "All notifications marked as read.");

        return "redirect:/manager/notifications";
    }

    /**
     * Delete one notification.
     */
    @PostMapping("/{id}/delete")
    public String deleteNotification(
            @PathVariable("id") Long notificationId,
            RedirectAttributes redirectAttributes) {

        try {
            notificationService.deleteNotification(notificationId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Notification deleted successfully.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/manager/notifications";
    }

    private User getLoggedInManager(Principal principal) {

        if (principal == null) {
            return null;
        }

        return userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);
    }

    /**
     * Prevent Manager users from being redirected to Admin-only pages.
     */
    private String resolveManagerActionUrl(String actionUrl) {

        if (actionUrl == null || actionUrl.isBlank()) {
            return "/manager/notifications";
        }

        if (actionUrl.startsWith("/manager/")) {
            return actionUrl;
        }

        if (actionUrl.startsWith("/view/tasks")) {
            return actionUrl;
        }

        if (actionUrl.startsWith("/employee/timesheet")) {
            return "/manager/timesheet_approval";
        }

        if (actionUrl.startsWith("/admin/projects")) {
            return "/manager/dashboard#myProjects";
        }

        if (actionUrl.startsWith("/employees")) {
            return "/manager/team-members";
        }

        return "/manager/dashboard";
    }
}