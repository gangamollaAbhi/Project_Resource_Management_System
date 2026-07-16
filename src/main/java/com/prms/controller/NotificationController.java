package com.prms.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.prms.entity.User;
import com.prms.repository.UserRepository;
import com.prms.service.INotificationService;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final INotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(INotificationService notificationService,
                                  UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String viewNotifications(Model model, Principal principal) {

        User user = userRepository
                .findByEmailOrUsername(principal.getName(), principal.getName())
                .orElse(null);

        if (user == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("notifications",
                notificationService.getNotifications(user.getId()));

        model.addAttribute("unreadCount",
                notificationService.getUnreadCount(user.getId()));

        return "notifications";
    }

    @GetMapping("/read/{id}")
    public String markAsRead(@PathVariable Long id) {

        notificationService.markAsRead(id);

        return "redirect:/notifications";
    }

    @GetMapping("/read-all")
    public String markAllAsRead(Principal principal) {

        User user = userRepository
                .findByEmailOrUsername(principal.getName(), principal.getName())
                .orElse(null);

        if (user != null) {
            notificationService.markAllAsRead(user.getId());
        }

        return "redirect:/notifications";
    }

    @GetMapping("/delete/{id}")
    public String deleteNotification(@PathVariable Long id) {

        notificationService.deleteNotification(id);

        return "redirect:/notifications";
    }

    @GetMapping("/delete-all")
    public String deleteAllNotifications(Principal principal) {

        User user = userRepository
                .findByEmailOrUsername(principal.getName(), principal.getName())
                .orElse(null);

        if (user != null) {
            notificationService.deleteAllNotifications(user.getId());
        }

        return "redirect:/notifications";
    }
}