package com.prms.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prms.entity.Employee;
import com.prms.entity.EmployeeNotification;
import com.prms.entity.User;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.UserRepository;
import com.prms.service.IEmployeeNotificationService;

@Controller
@RequestMapping("/employee/notifications")
public class EmployeeNotificationController {

    @Autowired
    private IEmployeeNotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @GetMapping
    public String notifications(
            @RequestParam(defaultValue = "ALL") String filter,
            Principal principal,
            Model model) {

        User user = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        Employee employee = employeeRepository
                .findByEmail(user.getEmail())
                .orElse(null);

        if (employee == null) {
            return "redirect:/employee/dashboard";
        }

        Long employeeId = employee.getEmployeeId();

        model.addAttribute(
                "notifications",
                notificationService.getFilteredNotifications(
                        employeeId,
                        filter));

        model.addAttribute(
                "selectedFilter",
                filter);

        model.addAttribute(
                "unreadCount",
                notificationService.getUnreadCount(employeeId));

        return "employee/employee-notifications";
    }

    @PostMapping("/{id}/read")
    public String markRead(
            @PathVariable Long id) {

        notificationService.markAsRead(id);

        return "redirect:/employee/notifications";
    }

    @PostMapping("/read-all")
    public String markAllRead(
            Principal principal) {

        User user = userRepository
                .findByEmailOrUsername(
                        principal.getName(),
                        principal.getName())
                .orElse(null);

        if (user != null) {

            employeeRepository
                    .findByEmail(user.getEmail())
                    .ifPresent(employee ->
                            notificationService.markAllAsRead(
                                    employee.getEmployeeId()));
        }

        return "redirect:/employee/notifications";
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id) {

        notificationService.deleteNotification(id);

        return "redirect:/employee/notifications";
    }

    @GetMapping("/{id}/open")
    public String open(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        EmployeeNotification notification =
                notificationService.getNotification(id);

        notificationService.markAsRead(id);

        if (notification.getActionUrl() != null &&
                !notification.getActionUrl().isBlank()) {

            return "redirect:" + notification.getActionUrl();
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Notification opened.");

        return "redirect:/employee/notifications";
    }
}