package com.prms.serviceImpl;

import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
import com.prms.repository.EmployeeRepository;
import com.prms.service.ReportService;

import jakarta.servlet.http.HttpServletResponse;

import java.awt.Color;

import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Override
    public void exportEmployeesPdf(HttpServletResponse response) throws Exception {

        List<Employee> employees = employeeRepository.findAll();

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=employees.pdf");

        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        document.add(new Paragraph("EMPLOYEE REPORT"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(5);

        table.addCell("ID");
        table.addCell("Name");
        table.addCell("Email");
        table.addCell("Department");
        table.addCell("Role");

        for (Employee e : employees) {

            table.addCell(String.valueOf(e.getEmployeeId()));
            table.addCell(e.getEmployeeName());
            table.addCell(e.getEmail());
            table.addCell(e.getDepartment());
            table.addCell(e.getRole());

        }

        document.add(table);

        document.close();
    }

    @Override
    public void exportEmployeesExcel(HttpServletResponse response) throws Exception {

        List<Employee> employees = employeeRepository.findAll();

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Employees");

        Row header = sheet.createRow(0);

        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Name");
        header.createCell(2).setCellValue("Email");
        header.createCell(3).setCellValue("Department");
        header.createCell(4).setCellValue("Role");

        int rowNo = 1;

        for (Employee e : employees) {

            Row row = sheet.createRow(rowNo++);

            row.createCell(0).setCellValue(e.getEmployeeId());
            row.createCell(1).setCellValue(e.getEmployeeName());
            row.createCell(2).setCellValue(e.getEmail());
            row.createCell(3).setCellValue(e.getDepartment());
            row.createCell(4).setCellValue(e.getRole());

        }

        workbook.write(response.getOutputStream());

        workbook.close();
    }

    @Override
    public void exportProjectsPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=Project_Report.pdf");

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        document.add(new Paragraph("PROJECT REPORT"));

        document.close();
    }

    @Override
    public void exportProjectsExcel(HttpServletResponse response) throws Exception {

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Projects");

        Row row = sheet.createRow(0);

        row.createCell(0).setCellValue("Project Report");

        workbook.write(response.getOutputStream());

        workbook.close();
    }

    @Override
    public void exportTasksPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=Task_Report.pdf");

        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        document.add(new Paragraph("TASK REPORT"));

        document.close();
    }

    @Override
    public void exportTasksExcel(HttpServletResponse response) throws Exception {

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Tasks");

        Row row = sheet.createRow(0);

        row.createCell(0).setCellValue("Task Report");

        workbook.write(response.getOutputStream());

        workbook.close();
    }

    @Override
    public void exportTimesheetsPdf(HttpServletResponse response) throws Exception {

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "attachment; filename=Timesheet_Report.pdf");

        Document document = new Document(PageSize.A4);

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        document.add(new Paragraph("TIMESHEET REPORT"));

        document.close();
    }

    @Override
    public void exportTimesheetsExcel(HttpServletResponse response) throws Exception {

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet = workbook.createSheet("Timesheets");

        Row row = sheet.createRow(0);

        row.createCell(0).setCellValue("Timesheet Report");

        workbook.write(response.getOutputStream());

        workbook.close();
    }

	
	
	
	
	
}