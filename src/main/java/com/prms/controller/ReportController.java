package com.prms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.TimesheetRepository;

@Controller
public class ReportController {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TimesheetRepository timesheetRepository;

    @GetMapping("/admin/reports")
    public String reports(Model model) {

        model.addAttribute("totalEmployees",
                employeeRepository.count());

        model.addAttribute("totalProjects",
                projectRepository.count());

        model.addAttribute("totalTasks",
                taskRepository.count());

        model.addAttribute("totalTimesheets",
                timesheetRepository.count());

        model.addAttribute("employees",
                employeeRepository.findAll());

        model.addAttribute("projects",
                projectRepository.findAll());

        model.addAttribute("tasks",
                taskRepository.findAll());

        model.addAttribute("timesheets",
                timesheetRepository.findAll());

        return "reports";
    }

}