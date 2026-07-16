package com.prms.serviceImpl;

import java.util.List;


import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



import com.prms.entity.Project;
import com.prms.repository.ProjectRepository;




import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.prms.dto.ProjectProgressDTO;


import com.prms.dto.TaskReportView;
import com.prms.dto.TimesheetReportDTO;
import com.prms.entity.Employee;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.TimesheetRepository;
import com.prms.service.ReportService;

import jakarta.servlet.http.HttpServletResponse;

import java.awt.Color;
import java.time.LocalDate;

import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private TimesheetRepository timesheetRepository;
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Override
    public void exportEmployeesPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Employee_Report.pdf");

        List<Employee> employees = employeeRepository.findAll();

        Document document =
                new Document(PageSize.A4.rotate(), 20, 20, 20, 20);

        PdfWriter.getInstance(
                document,
                response.getOutputStream());

        document.open();

        // ==========================
        // Fonts
        // ==========================

        Font titleFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        18,
                        new java.awt.Color(37, 99, 235));

        Font subTitleFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA,
                        10);

        Font headerFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        10,
                        java.awt.Color.WHITE);

        Font dataFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA,
                        9);

        // ==========================
        // Company Name
        // ==========================

        Paragraph company =
                new Paragraph(
                        "PROJECT RESOURCE MANAGEMENT SYSTEM",
                        titleFont);

        company.setAlignment(Element.ALIGN_CENTER);

        document.add(company);

        // ==========================
        // Report Title
        // ==========================

        Paragraph report =
                new Paragraph(
                        "EMPLOYEE REPORT",
                        FontFactory.getFont(
                                FontFactory.HELVETICA_BOLD,
                                14));

        report.setAlignment(Element.ALIGN_CENTER);

        document.add(report);

        document.add(new Paragraph(
                "Generated On : "
                        + java.time.LocalDate.now(),
                subTitleFont));

        document.add(new Paragraph(" "));

        // ==========================
        // Table
        // ==========================

        PdfPTable table = new PdfPTable(5);

        table.setWidthPercentage(100);

        table.setWidths(new float[]{
                1.2f,
                3f,
                4f,
                2.5f,
                2f
        });

        // Header Color

        java.awt.Color headerColor =
                new java.awt.Color(37, 99, 235);

        String[] headers = {
                "ID",
                "Employee Name",
                "Email",
                "Department",
                "Role"
        };

        for (String h : headers) {

            PdfPCell cell =
                    new PdfPCell(
                            new Phrase(h, headerFont));

            cell.setBackgroundColor(headerColor);

            cell.setHorizontalAlignment(
                    Element.ALIGN_CENTER);

            cell.setVerticalAlignment(
                    Element.ALIGN_MIDDLE);

            cell.setPadding(8);

            table.addCell(cell);
        }

        // ==========================
        // Employee Data
        // ==========================

        boolean alternate = false;

        for (Employee e : employees) {

            java.awt.Color rowColor =
                    alternate
                            ? new java.awt.Color(245, 245, 245)
                            : java.awt.Color.WHITE;

            PdfPCell cell1 =
                    new PdfPCell(
                            new Phrase(
                                    e.getEmployeeId() != null
                                            ? e.getEmployeeId().toString()
                                            : "",
                                    dataFont));

            cell1.setBackgroundColor(rowColor);
            table.addCell(cell1);

            PdfPCell cell2 =
                    new PdfPCell(
                            new Phrase(
                                    e.getEmployeeName() != null
                                            ? e.getEmployeeName()
                                            : "",
                                    dataFont));

            cell2.setBackgroundColor(rowColor);
            table.addCell(cell2);

            PdfPCell cell3 =
                    new PdfPCell(
                            new Phrase(
                                    e.getEmail() != null
                                            ? e.getEmail()
                                            : "",
                                    dataFont));

            cell3.setBackgroundColor(rowColor);
            table.addCell(cell3);

            PdfPCell cell4 =
                    new PdfPCell(
                            new Phrase(
                                    e.getDepartment() != null
                                            ? e.getDepartment()
                                            : "",
                                    dataFont));

            cell4.setBackgroundColor(rowColor);
            table.addCell(cell4);

            PdfPCell cell5 =
                    new PdfPCell(
                            new Phrase(
                                    e.getRole() != null
                                            ? e.getRole()
                                            : "",
                                    dataFont));

            cell5.setBackgroundColor(rowColor);
            table.addCell(cell5);

            alternate = !alternate;
        }

        document.add(table);

        document.add(new Paragraph(" "));

        // ==========================
        // Footer
        // ==========================

        Paragraph footer =
                new Paragraph(
                        "Total Employees : "
                                + employees.size(),
                        FontFactory.getFont(
                                FontFactory.HELVETICA_BOLD,
                                11));

        footer.setAlignment(Element.ALIGN_RIGHT);

        document.add(footer);

        document.close();
    }
    @Override
    public void exportEmployeesExcel(HttpServletResponse response)
            throws Exception {

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Employee_Report.xlsx");

        List<Employee> employees =
                employeeRepository.findAll();

        Workbook workbook =
                new XSSFWorkbook();

        Sheet sheet =
                workbook.createSheet("Employees");

        // Header Style
        CellStyle headerStyle =
                workbook.createCellStyle();

        org.apache.poi.ss.usermodel.Font headerFont =
                workbook.createFont();

        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);

        headerStyle.setFont(headerFont);

        headerStyle.setFillForegroundColor(
                IndexedColors.GREY_25_PERCENT.getIndex());

        headerStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);

        // Title Row
        Row titleRow = sheet.createRow(0);

        Cell titleCell = titleRow.createCell(0);

        titleCell.setCellValue("EMPLOYEE REPORT");

        // Header Row
        Row header = sheet.createRow(2);

        String[] columns = {
                "ID",
                "Name",
                "Email",
                "Department",
                "Role"
        };

        for (int i = 0; i < columns.length; i++) {

            Cell cell = header.createCell(i);

            cell.setCellValue(columns[i]);

            cell.setCellStyle(headerStyle);
        }

        int rowNum = 3;

        for (Employee e : employees) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(
                    e.getEmployeeId() != null
                            ? e.getEmployeeId()
                            : 0);

            row.createCell(1).setCellValue(
                    e.getEmployeeName() != null
                            ? e.getEmployeeName()
                            : "");

            row.createCell(2).setCellValue(
                    e.getEmail() != null
                            ? e.getEmail()
                            : "");

            row.createCell(3).setCellValue(
                    e.getDepartment() != null
                            ? e.getDepartment()
                            : "");

            row.createCell(4).setCellValue(
                    e.getRole() != null
                            ? e.getRole()
                            : "");
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());

        workbook.close();
    }

    @Override
    public void exportProjectsPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Project_Report.pdf");

        List<Project> projects = projectRepository.findAll();

        Document document = new Document(PageSize.A4.rotate(),20,20,20,20);

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                18,
                Color.BLUE);

        Font headerFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                10,
                Color.WHITE);

        Font dataFont = FontFactory.getFont(
                FontFactory.HELVETICA,
                9);

        Paragraph title = new Paragraph(
                "PROJECT REPORT",
                titleFont);

        title.setAlignment(Element.ALIGN_CENTER);

        document.add(title);

        document.add(new Paragraph(
                "Generated On : " + LocalDate.now()));

        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(8);

        table.setWidthPercentage(100);

        table.setWidths(new float[]{
                1.2f,
                3.2f,
                2f,
                1.5f,
                1.8f,
                2f,
                2f,
                2f
        });

        Color headerColor = new Color(37,99,235);

        String[] headers = {
                "ID",
                "Project",
                "Status",
                "Progress",
                "Manager",
                "Start",
                "End",
                "Budget"
        };

        for (String h : headers) {

            PdfPCell cell = new PdfPCell(
                    new Phrase(h, headerFont));

            cell.setBackgroundColor(headerColor);

            cell.setHorizontalAlignment(Element.ALIGN_CENTER);

            cell.setPadding(7);

            table.addCell(cell);
        }

        boolean alternate = false;

        for (Project p : projects) {

            Color rowColor =
                    alternate
                            ? new Color(245,245,245)
                            : Color.WHITE;

            addCell(table,String.valueOf(p.getProjectId()),dataFont,rowColor);

            addCell(table,p.getProjectName(),dataFont,rowColor);

            addCell(table,p.getStatus(),dataFont,rowColor);

            addCell(table,
                    p.getProgress()+"%",
                    dataFont,
                    rowColor);

            addCell(table,
                    String.valueOf(p.getManagerId()),
                    dataFont,
                    rowColor);

            addCell(table,
                    p.getStartDate()!=null
                            ? p.getStartDate().toString()
                            : "",
                    dataFont,
                    rowColor);

            addCell(table,
                    p.getEndDate()!=null
                            ? p.getEndDate().toString()
                            : "",
                    dataFont,
                    rowColor);

            addCell(table,
                    p.getBudget()!=null
                            ? p.getBudget().toString()
                            : "",
                    dataFont,
                    rowColor);

            alternate = !alternate;
        }

        document.add(table);

        document.add(new Paragraph(" "));

        Paragraph footer = new Paragraph(
                "Total Projects : " + projects.size(),
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        11));

        footer.setAlignment(Element.ALIGN_RIGHT);

        document.add(footer);

        document.close();
    }
    
    
    

    @Override
    public void exportProjectsExcel(HttpServletResponse response) throws Exception {

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Project_Report.xlsx");

        List<Project> projects = projectRepository.findAll();

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Projects");

        CellStyle headerStyle = workbook.createCellStyle();

        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();

        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());

        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("PROJECT REPORT");

        Row headerRow = sheet.createRow(2);

        String[] columns = {
                "Project ID",
                "Project Name",
                "Status",
                "Progress %",
                "Manager ID",
                "Start Date",
                "End Date",
                "Budget"
        };

        for (int i = 0; i < columns.length; i++) {

            Cell cell = headerRow.createCell(i);

            cell.setCellValue(columns[i]);

            cell.setCellStyle(headerStyle);
        }

        int rowNum = 3;

        for (Project project : projects) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(project.getProjectId());

            row.createCell(1).setCellValue(
                    project.getProjectName() != null
                            ? project.getProjectName()
                            : "");

            row.createCell(2).setCellValue(
                    project.getStatus() != null
                            ? project.getStatus()
                            : "");

            row.createCell(3).setCellValue(
                    project.getProgress() != null
                            ? project.getProgress()
                            : 0);

            row.createCell(4).setCellValue(
                    project.getManagerId() != null
                            ? project.getManagerId()
                            : 0);

            row.createCell(5).setCellValue(
                    project.getStartDate() != null
                            ? project.getStartDate().toString()
                            : "");

            row.createCell(6).setCellValue(
                    project.getEndDate() != null
                            ? project.getEndDate().toString()
                            : "");

            row.createCell(7).setCellValue(
                    project.getBudget() != null
                            ? project.getBudget().doubleValue()
                            : 0);
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());

        workbook.close();
    }
    
    
    


    @Override
    public void exportTasksPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Task_Report.pdf");

        List<Task> tasks = taskRepository.findAll();

        Document document =
                new Document(PageSize.A4.rotate(), 20, 20, 20, 20);

        PdfWriter.getInstance(
                document,
                response.getOutputStream());

        document.open();

        // ==========================
        // Fonts
        // ==========================

        Font titleFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        18,
                        new java.awt.Color(37, 99, 235));

        Font subTitleFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA,
                        10);

        Font headerFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        10,
                        java.awt.Color.WHITE);

        Font dataFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA,
                        9);

        // ==========================
        // Company Title
        // ==========================

        Paragraph company =
                new Paragraph(
                        "PROJECT RESOURCE MANAGEMENT SYSTEM",
                        titleFont);

        company.setAlignment(Element.ALIGN_CENTER);

        document.add(company);

        // ==========================
        // Report Title
        // ==========================

        Paragraph report =
                new Paragraph(
                        "TASK REPORT",
                        FontFactory.getFont(
                                FontFactory.HELVETICA_BOLD,
                                14));

        report.setAlignment(Element.ALIGN_CENTER);

        document.add(report);

        document.add(new Paragraph(
                "Generated On : " + LocalDate.now(),
                subTitleFont));

        document.add(new Paragraph(" "));

        // ==========================
        // Table
        // ==========================

        PdfPTable table = new PdfPTable(7);

        table.setWidthPercentage(100);

        table.setWidths(new float[]{
                1.2f,
                2.5f,
                1.5f,
                3.5f,
                1.5f,
                1.5f,
                2f
        });

        java.awt.Color headerColor =
                new java.awt.Color(37, 99, 235);

        String[] headers = {
                "Task ID",
                "Project",
                "Employee",
                "Title",
                "Priority",
                "Status",
                "Due Date"
        };

        for (String h : headers) {

            PdfPCell cell =
                    new PdfPCell(
                            new Phrase(h, headerFont));

            cell.setBackgroundColor(headerColor);

            cell.setHorizontalAlignment(
                    Element.ALIGN_CENTER);

            cell.setVerticalAlignment(
                    Element.ALIGN_MIDDLE);

            cell.setPadding(8);

            table.addCell(cell);
        }

        // ==========================
        // Task Data
        // ==========================

        boolean alternate = false;

        for (Task task : tasks) {

            java.awt.Color rowColor =
                    alternate
                            ? new java.awt.Color(245, 245, 245)
                            : java.awt.Color.WHITE;

            PdfPCell cell1 =
                    new PdfPCell(
                            new Phrase(
                                    task.getTaskId() != null
                                            ? task.getTaskId().toString()
                                            : "",
                                    dataFont));

            cell1.setBackgroundColor(rowColor);
            table.addCell(cell1);

            PdfPCell cell2 =
                    new PdfPCell(
                            new Phrase(
                                    task.getProject() != null
                                            ? task.getProject().getProjectName()
                                            : "",
                                    dataFont));

            cell2.setBackgroundColor(rowColor);
            table.addCell(cell2);

            PdfPCell cell3 =
                    new PdfPCell(
                            new Phrase(
                                    task.getEmployeeId() != null
                                            ? task.getEmployeeId().toString()
                                            : "",
                                    dataFont));

            cell3.setBackgroundColor(rowColor);
            table.addCell(cell3);

            PdfPCell cell4 =
                    new PdfPCell(
                            new Phrase(
                                    task.getTitle() != null
                                            ? task.getTitle()
                                            : "",
                                    dataFont));

            cell4.setBackgroundColor(rowColor);
            table.addCell(cell4);

            PdfPCell cell5 =
                    new PdfPCell(
                            new Phrase(
                                    task.getPriority() != null
                                            ? task.getPriority()
                                            : "",
                                    dataFont));

            cell5.setBackgroundColor(rowColor);
            table.addCell(cell5);

            PdfPCell cell6 =
                    new PdfPCell(
                            new Phrase(
                                    task.getStatus() != null
                                            ? task.getStatus()
                                            : "",
                                    dataFont));

            cell6.setBackgroundColor(rowColor);
            table.addCell(cell6);

            PdfPCell cell7 =
                    new PdfPCell(
                            new Phrase(
                                    task.getDueDate() != null
                                            ? task.getDueDate().toString()
                                            : "",
                                    dataFont));

            cell7.setBackgroundColor(rowColor);
            table.addCell(cell7);

            alternate = !alternate;
        }

        document.add(table);

        document.add(new Paragraph(" "));

        // ==========================
        // Footer
        // ==========================

        Paragraph footer =
                new Paragraph(
                        "Total Tasks : " + tasks.size(),
                        FontFactory.getFont(
                                FontFactory.HELVETICA_BOLD,
                                11));

        footer.setAlignment(Element.ALIGN_RIGHT);

        document.add(footer);

        document.close();
    }
    
    @Override
    public void exportTasksExcel(HttpServletResponse response)
            throws Exception {

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Task_Report.xlsx");

        List<Task> tasks = taskRepository.findAll();

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Tasks");

        // Header Style
        CellStyle headerStyle =
                workbook.createCellStyle();

        org.apache.poi.ss.usermodel.Font headerFont =
                workbook.createFont();

        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);

        headerStyle.setFont(headerFont);

        headerStyle.setFillForegroundColor(
                IndexedColors.GREY_25_PERCENT.getIndex());

        headerStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);

        // Title Row
        Row titleRow = sheet.createRow(0);

        Cell titleCell = titleRow.createCell(0);

        titleCell.setCellValue("TASK REPORT");

        // Header Row
        Row header = sheet.createRow(2);

        String[] columns = {
                "Task ID",
                "Project",
                "Employee ID",
                "Title",
                "Priority",
                "Status",
                "Due Date"
        };

        for (int i = 0; i < columns.length; i++) {

            Cell cell = header.createCell(i);

            cell.setCellValue(columns[i]);

            cell.setCellStyle(headerStyle);
        }

        int rowNum = 3;

        for (Task task : tasks) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(
                    task.getTaskId() != null
                            ? task.getTaskId()
                            : 0);

            row.createCell(1).setCellValue(
                    task.getProject() != null
                            ? task.getProject().getProjectName()
                            : "");

            row.createCell(2).setCellValue(
                    task.getEmployeeId() != null
                            ? task.getEmployeeId()
                            : 0);

            row.createCell(3).setCellValue(
                    task.getTitle() != null
                            ? task.getTitle()
                            : "");

            row.createCell(4).setCellValue(
                    task.getPriority() != null
                            ? task.getPriority()
                            : "");

            row.createCell(5).setCellValue(
                    task.getStatus() != null
                            ? task.getStatus()
                            : "");

            row.createCell(6).setCellValue(
                    task.getDueDate() != null
                            ? task.getDueDate().toString()
                            : "");
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(response.getOutputStream());

        workbook.close();
    }

    @Override
    public void exportTimesheetsPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Timesheet_Report.pdf");

        List<Timesheet> timesheets = timesheetRepository.findAll();

        Document document = new Document(
                PageSize.A4.rotate(),
                20, 20, 20, 20);

        PdfWriter.getInstance(
                document,
                response.getOutputStream());

        document.open();

        // Title Font
        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                18,
                Color.BLUE);

        Font subTitleFont = FontFactory.getFont(
                FontFactory.HELVETICA,
                10,
                Color.DARK_GRAY);

        Font headerFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD,
                11,
                Color.WHITE);

        Font dataFont = FontFactory.getFont(
                FontFactory.HELVETICA,
                10,
                Color.BLACK);
        

        Paragraph company =
                new Paragraph(
                        "PROJECT RESOURCE MANAGEMENT SYSTEM",
                        titleFont);

        company.setAlignment(Element.ALIGN_CENTER);

        document.add(company);

        // Title
        Paragraph title = new Paragraph(
                "TIMESHEET REPORT",
                titleFont);

        title.setAlignment(Element.ALIGN_CENTER);

        document.add(title);

        Paragraph date = new Paragraph(
                "Generated On : "
                        + LocalDate.now(),
                subTitleFont);

        date.setAlignment(Element.ALIGN_RIGHT);

        document.add(date);
        document.add(new Paragraph(" "));

        // Table
        PdfPTable table = new PdfPTable(8);

        table.setWidthPercentage(100);

        table.setWidths(
                new float[] {
                        1.0f,
                        2.5f,
                        2.5f,
                        2.5f,
                        1.5f,
                        2.0f,
                        3.0f,
                        1.5f
                });

        Color headerColor =
                new Color(37, 99, 235);

        String[] headers = {
                "ID",
                "Employee",
                "Project",
                "Task",
                "Hours",
                "Work Date",
                "Remarks",
                "Status"
        };

        for (String header : headers) {

            PdfPCell cell = new PdfPCell(
                    new Phrase(header, headerFont));

            cell.setBackgroundColor(headerColor);
            cell.setHorizontalAlignment(
                    Element.ALIGN_CENTER);
            cell.setPadding(8);

            table.addCell(cell);
        }

        // Data Rows
        boolean alternate = false;

        for (Timesheet t : timesheets) {

            Color rowColor = alternate
                    ? new Color(245, 245, 245)
                    : Color.WHITE;

            addCell(
                    table,
                    t.getTimesheetId() != null
                            ? t.getTimesheetId().toString()
                            : "",
                    dataFont,
                    rowColor);

            addCell(
                    table,
                    t.getEmployee() != null
                            ? t.getEmployee()
                                    .getEmployeeName()
                            : "",
                    dataFont,
                    rowColor);

            addCell(
                    table,
                    t.getProject() != null
                            ? t.getProject()
                                    .getProjectName()
                            : "",
                    dataFont,
                    rowColor);

            addCell(
                    table,
                    t.getTask() != null
                            ? t.getTask()
                                    .getTitle()
                            : "",
                    dataFont,
                    rowColor);

            addCell(
                    table,
                    t.getHoursWorked() != null
                            ? t.getHoursWorked()
                                    .toString()
                            : "0",
                    dataFont,
                    rowColor);

            addCell(
                    table,
                    t.getWorkDate() != null
                            ? t.getWorkDate()
                                    .toString()
                            : "",
                    dataFont,
                    rowColor);

            addCell(
                    table,
                    t.getRemarks() != null
                            ? t.getRemarks()
                            : "",
                    dataFont,
                    rowColor);

            addCell(
                    table,
                    t.getStatus() != null
                            ? t.getStatus()
                            : "",
                    dataFont,
                    rowColor);

            alternate = !alternate;
        }

        document.add(table);

        document.add(new Paragraph(" "));

        Paragraph footer = new Paragraph(
                "Total Timesheets : "
                        + timesheets.size(),
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        11));

        footer.setAlignment(
                Element.ALIGN_RIGHT);

        document.add(footer);

        document.close();
    }

    @Override
    public void exportTimesheetsExcel(HttpServletResponse response) throws Exception {

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=Timesheet_Report.xlsx");

        List<Timesheet> timesheets = timesheetRepository.findAll();

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Timesheets");

        // ==========================
        // Title Style
        // ==========================

        CellStyle titleStyle = workbook.createCellStyle();

        org.apache.poi.ss.usermodel.Font titleFont =
                workbook.createFont();

        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 16);

        titleStyle.setFont(titleFont);

        // Title Row

        Row titleRow = sheet.createRow(0);

        Cell titleCell = titleRow.createCell(0);

        titleCell.setCellValue("TIMESHEET REPORT");

        titleCell.setCellStyle(titleStyle);

        // Generated Date

        Row dateRow = sheet.createRow(1);

        dateRow.createCell(0).setCellValue(
                "Generated On : "
                        + java.time.LocalDate.now());

        // ==========================
        // Header Style
        // ==========================

        CellStyle headerStyle = workbook.createCellStyle();

        org.apache.poi.ss.usermodel.Font headerFont =
                workbook.createFont();

        headerFont.setBold(true);

        headerFont.setColor(
                IndexedColors.WHITE.getIndex());

        headerStyle.setFont(headerFont);

        headerStyle.setFillForegroundColor(
                IndexedColors.BLUE.getIndex());

        headerStyle.setFillPattern(
                FillPatternType.SOLID_FOREGROUND);

        // Header Row

        Row headerRow = sheet.createRow(3);

        String[] columns = {
                "Timesheet ID",
                "Employee",
                "Project",
                "Task",
                "Hours Worked",
                "Work Date",
                "Remarks",
                "Status"
        };

        for (int i = 0; i < columns.length; i++) {

            Cell cell = headerRow.createCell(i);

            cell.setCellValue(columns[i]);

            cell.setCellStyle(headerStyle);
        }

        // ==========================
        // Data Rows
        // ==========================

        int rowNum = 4;

        for (Timesheet time : timesheets) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(
                    time.getTimesheetId() != null
                            ? time.getTimesheetId()
                            : 0);

            row.createCell(1).setCellValue(
                    time.getEmployee() != null
                            ? time.getEmployee()
                                    .getEmployeeName()
                            : "");

            row.createCell(2).setCellValue(
                    time.getProject() != null
                            ? time.getProject()
                                    .getProjectName()
                            : "");

            row.createCell(3).setCellValue(
                    time.getTask() != null
                            ? time.getTask()
                                    .getTitle()
                            : "");

            row.createCell(4).setCellValue(
                    time.getHoursWorked() != null
                            ? time.getHoursWorked()
                                    .doubleValue()
                            : 0.0);

            row.createCell(5).setCellValue(
                    time.getWorkDate() != null
                            ? time.getWorkDate()
                                    .toString()
                            : "");

            row.createCell(6).setCellValue(
                    time.getRemarks() != null
                            ? time.getRemarks()
                            : "");

            row.createCell(7).setCellValue(
                    time.getStatus() != null
                            ? time.getStatus()
                            : "");
        }

        // ==========================
        // Total Count
        // ==========================

        Row totalRow = sheet.createRow(rowNum + 1);

        totalRow.createCell(0)
                .setCellValue("Total Timesheets");

        totalRow.createCell(1)
                .setCellValue(timesheets.size());

        // ==========================
        // Auto Size Columns
        // ==========================

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Freeze Header Row

        sheet.createFreezePane(0, 4);

        workbook.write(response.getOutputStream());

        workbook.close();
    }
    
    // helper method 
    private void addCell(
            PdfPTable table,
            String value,
            Font font,
            Color backgroundColor) {

        PdfPCell cell =
                new PdfPCell(
                        new Phrase(value, font));

        cell.setBackgroundColor(
                backgroundColor);

        cell.setPadding(6);

        table.addCell(cell);
    }
}