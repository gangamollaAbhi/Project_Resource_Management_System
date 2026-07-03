package com.prms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.prms.service.ReportService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin/reports")
public class ReportExportController {

    @Autowired
    private ReportService reportService;

    // Reports Dashboard Page
    @GetMapping
    public String reportsPage() {
        return "reports";
    }

    // Employee PDF
    @GetMapping("/employees/pdf")
    public void employeePdf(HttpServletResponse response) throws Exception {
        reportService.exportEmployeesPdf(response);
    }

    // Employee Excel
    @GetMapping("/employees/excel")
    public void employeeExcel(HttpServletResponse response) throws Exception {
        reportService.exportEmployeesExcel(response);
    }

    // Project PDF
    @GetMapping("/projects/pdf")
    public void projectPdf(HttpServletResponse response) throws Exception {
        reportService.exportProjectsPdf(response);
    }

    // Project Excel
    @GetMapping("/projects/excel")
    public void projectExcel(HttpServletResponse response) throws Exception {
        reportService.exportProjectsExcel(response);
    }

    // Task PDF
    @GetMapping("/tasks/pdf")
    public void taskPdf(HttpServletResponse response) throws Exception {
        reportService.exportTasksPdf(response);
    }

    // Task Excel
    @GetMapping("/tasks/excel")
    public void taskExcel(HttpServletResponse response) throws Exception {
        reportService.exportTasksExcel(response);
    }

    // Timesheet PDF
    @GetMapping("/timesheets/pdf")
    public void timesheetPdf(HttpServletResponse response) throws Exception {
        reportService.exportTimesheetsPdf(response);
    }

    // Timesheet Excel
    @GetMapping("/timesheets/excel")
    public void timesheetExcel(HttpServletResponse response) throws Exception {
        reportService.exportTimesheetsExcel(response);
    }
}