package com.prms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.prms.service.IDashboardService;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private IDashboardService dashboardService;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {

        model.addAttribute(
                "dashboard",
                dashboardService.getAdminDashboard());
        
        

        return "dashboard/admin-dashboard";
    }
}