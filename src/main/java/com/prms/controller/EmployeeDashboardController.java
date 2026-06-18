package com.prms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Controller
@RequestMapping("/view/employee")
public class EmployeeDashboardController {

	@GetMapping("/dashboard")
    public String showDashboard() {
        // This cleanly opens src/main/resources/templates/employee-dashboard.html
        return "employee-dashboard";
    }
}
