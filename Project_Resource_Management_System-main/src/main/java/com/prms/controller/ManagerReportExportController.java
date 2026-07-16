package com.prms.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.prms.service.ReportService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/manager/reports/export")
public class ManagerReportExportController {

    private final ReportService reportService;

    public ManagerReportExportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/projects/pdf")
    public void projectPdf(HttpServletResponse response) throws Exception {
        reportService.exportProjectsPdf(response);
    }

    @GetMapping("/projects/excel")
    public void projectExcel(HttpServletResponse response) throws Exception {
        reportService.exportProjectsExcel(response);
    }

    @GetMapping("/tasks/pdf")
    public void taskPdf(HttpServletResponse response) throws Exception {
        reportService.exportTasksPdf(response);
    }

    @GetMapping("/tasks/excel")
    public void taskExcel(HttpServletResponse response) throws Exception {
        reportService.exportTasksExcel(response);
    }

    @GetMapping("/timesheets/pdf")
    public void timesheetPdf(HttpServletResponse response) throws Exception {
        reportService.exportTimesheetsPdf(response);
    }

    @GetMapping("/timesheets/excel")
    public void timesheetExcel(HttpServletResponse response) throws Exception {
        reportService.exportTimesheetsExcel(response);
    }

}