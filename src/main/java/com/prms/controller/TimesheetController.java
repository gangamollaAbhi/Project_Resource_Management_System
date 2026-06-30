package com.prms.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.prms.dto.TimesheetDTO;
import com.prms.entity.Employee;
import com.prms.entity.Project;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.service.ITimesheetService;

@Controller
@RequestMapping("/employee")
public class TimesheetController {

    @Autowired
    private ITimesheetService timesheetService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @GetMapping("/timesheet/list")
    public String loadTimesheetPage(Model model,
                                    Principal principal) {

        Employee employee = employeeRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        model.addAttribute("projects", projectRepository.findAll());

        model.addAttribute("tasks",
                taskRepository.findByEmployeeId(
                        employee.getEmployeeId()));

        model.addAttribute("timesheets",
                timesheetService.getEmployeeTimesheets(
                        employee.getEmployeeId()));

        model.addAttribute("timesheetDTO",
                new TimesheetDTO());

        return "employees/timesheet-list";
    }

	/*
	 * @PostMapping("/timesheet/save") public String saveTimesheet(@ModelAttribute
	 * TimesheetDTO dto, Principal principal) {
	 * 
	 * Employee employee = employeeRepository .findByEmail(principal.getName())
	 * .orElseThrow(() -> new RuntimeException("Employee not found"));
	 * 
	 * Project project = projectRepository .findById(dto.getProjectId())
	 * .orElseThrow(() -> new RuntimeException("Project not found"));
	 * 
	 * Task task = taskRepository .findById(dto.getTaskId()) .orElseThrow(() -> new
	 * RuntimeException("Task not found"));
	 * 
	 * Timesheet timesheet = new Timesheet();
	 * 
	 * timesheet.setEmployee(employee); timesheet.setProject(project);
	 * timesheet.setTask(task); timesheet.setHoursWorked(dto.getHoursWorked());
	 * timesheet.setWorkDate(dto.getWorkDate());
	 * timesheet.setRemarks(dto.getRemarks()); timesheet.setStatus("PENDING");
	 * 
	 * timesheetService.saveTimesheet(timesheet);
	 * 
	 * return "redirect:/employee/timesheet"; }
	 */
    
    @PostMapping("/timesheet/save")
    public String saveTimesheet(@ModelAttribute TimesheetDTO dto,
                                Principal principal) {

        // Debugging
        System.out.println("========== TIMESHEET DATA ==========");
        System.out.println("ProjectId   : " + dto.getProjectId());
        System.out.println("TaskId      : " + dto.getTaskId());
        System.out.println("HoursWorked : " + dto.getHoursWorked());
        System.out.println("WorkDate    : " + dto.getWorkDate());
        System.out.println("Remarks     : " + dto.getRemarks());
        System.out.println("====================================");

        // Validation
        if (dto.getProjectId() == null) {
            throw new RuntimeException("Please select a project");
        }

        if (dto.getTaskId() == null) {
            throw new RuntimeException("Please select a task");
        }

        Employee employee = employeeRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        Project project = projectRepository
                .findById(dto.getProjectId())
                .orElseThrow(() ->
                        new RuntimeException("Project not found"));

        Task task = taskRepository
                .findById(dto.getTaskId())
                .orElseThrow(() ->
                        new RuntimeException("Task not found"));

        Timesheet timesheet = new Timesheet();

        timesheet.setEmployee(employee);
        timesheet.setProject(project);
        timesheet.setTask(task);
        timesheet.setHoursWorked(dto.getHoursWorked());
        timesheet.setWorkDate(dto.getWorkDate());
        timesheet.setRemarks(dto.getRemarks());
        timesheet.setStatus("PENDING");

        timesheetService.saveTimesheet(timesheet);

        System.out.println("Timesheet Saved Successfully");

        return "redirect:/employee/timesheet";
    }
    
    
}