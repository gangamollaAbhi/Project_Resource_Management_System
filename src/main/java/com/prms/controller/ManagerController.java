package com.prms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/manager")
public class ManagerController {

    @GetMapping("/dashboard")
    public String managerDashboard() {
        return "dashboard/manager_dashboard";
    }
    
    @GetMapping("/timesheet_approval")
    public String timesheetApproval(Model model) {
        return "timesheet_approval";
    }
}
