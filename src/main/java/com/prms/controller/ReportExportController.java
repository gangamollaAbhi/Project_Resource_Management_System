package com.prms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.prms.service.ReportService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ReportExportController {

    @Autowired
    private ReportService reportService;

    // Employee PDF
    @GetMapping("/reports/employees/pdf")
    public void employeePdf(HttpServletResponse response) throws Exception {
        reportService.exportEmployeesPdf(response);
    }

    // Employee Excel
    @GetMapping("/reports/employees/excel")
    public void employeeExcel(HttpServletResponse response) throws Exception {
        reportService.exportEmployeesExcel(response);
    }

    // Project PDF
    @GetMapping("/reports/projects/pdf")
    public void projectPdf(HttpServletResponse response) throws Exception {
        reportService.exportProjectsPdf(response);
    }

    // Project Excel
    @GetMapping("/reports/projects/excel")
    public void projectExcel(HttpServletResponse response) throws Exception {
        reportService.exportProjectsExcel(response);
    }

    // Task PDF
    @GetMapping("/reports/tasks/pdf")
    public void taskPdf(HttpServletResponse response) throws Exception {
        reportService.exportTasksPdf(response);
    }

    // Task Excel
    @GetMapping("/reports/tasks/excel")
    public void taskExcel(HttpServletResponse response) throws Exception {
        reportService.exportTasksExcel(response);
    }

    // Timesheet PDF
    @GetMapping("/reports/timesheets/pdf")
    public void timesheetPdf(HttpServletResponse response) throws Exception {
        reportService.exportTimesheetsPdf(response);
    }

    // Timesheet Excel
    @GetMapping("/reports/timesheets/excel")
    public void timesheetExcel(HttpServletResponse response) throws Exception {
        reportService.exportTimesheetsExcel(response);
    }
}