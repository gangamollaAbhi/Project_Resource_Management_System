package com.prms.service;

import jakarta.servlet.http.HttpServletResponse;

public interface ReportService {

    void exportEmployeesPdf(HttpServletResponse response) throws Exception;
    void exportEmployeesExcel(HttpServletResponse response) throws Exception;
    void exportProjectsPdf(HttpServletResponse response) throws Exception;
    void exportProjectsExcel(HttpServletResponse response) throws Exception;
    void exportTasksPdf(HttpServletResponse response) throws Exception;
    void exportTasksExcel(HttpServletResponse response) throws Exception;
    void exportTimesheetsPdf(HttpServletResponse response) throws Exception;
    void exportTimesheetsExcel(HttpServletResponse response) throws Exception;

}