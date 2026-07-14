package com.prms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.RequestParam;
import com.prms.entity.AdminNotification;
import com.prms.service.IAdminNotificationService;

@Controller
@RequestMapping("/admin/notifications")
public class AdminNotificationController {

    @Autowired
    private IAdminNotificationService adminNotificationService;

    /**
     * Display all Admin notifications.
     */
    @GetMapping
    public String showNotifications(
            @RequestParam(
                    name = "filter",
                    required = false,
                    defaultValue = "ALL")
            String filter,
            Model model) {

        model.addAttribute(
                "notifications",
                adminNotificationService
                        .getFilteredNotifications(filter));

        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "selectedFilter",
                filter.toUpperCase());

        return "admin/admin-notifications";
    }

    /**
     * Mark one notification as read.
     */
    @PostMapping("/{id}/read")
    public String markAsRead(
            @PathVariable("id") Long notificationId,
            RedirectAttributes redirectAttributes) {

        try {
            adminNotificationService.markAsRead(notificationId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Notification marked as read.");

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/admin/notifications";
    }

    /**
     * Open a notification.
     * Marks it as read and redirects to its related page.
     */
    @GetMapping("/{id}/open")
    public String openNotification(
            @PathVariable("id") Long notificationId,
            RedirectAttributes redirectAttributes) {

        try {
        	AdminNotification notification =
        	        adminNotificationService.getNotificationById(notificationId);

            adminNotificationService.markAsRead(notificationId);

            String actionUrl = notification.getActionUrl();

            if (actionUrl != null && !actionUrl.isBlank()) {
                return "redirect:" + actionUrl;
            }

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/admin/notifications";
    }

    /**
     * Mark every Admin notification as read.
     */
    @PostMapping("/read-all")
    public String markAllAsRead(
            RedirectAttributes redirectAttributes) {

        adminNotificationService.markAllAsRead();

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "All notifications marked as read.");

        return "redirect:/admin/notifications";
    }

    /**
     * Delete one notification.
     */
    @PostMapping("/{id}/delete")
    public String deleteNotification(
            @PathVariable("id") Long notificationId,
            RedirectAttributes redirectAttributes) {

        try {
            adminNotificationService
                    .deleteNotification(notificationId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Notification deleted successfully.");

        } catch (IllegalArgumentException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage());
        }

        return "redirect:/admin/notifications";
    }
}