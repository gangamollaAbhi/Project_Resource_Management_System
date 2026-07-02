package com.prms.serviceImpl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.prms.dto.ProjectProgressDTO;
import com.prms.dto.TaskReportView;
import com.prms.dto.TimesheetReportDTO;
import com.prms.entity.Employee;
import com.prms.entity.Project;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.TimesheetRepository;
import com.prms.service.EmployeeReportService;
import com.prms.service.ReportService;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class EmployeeReportServiceImpl implements EmployeeReportService {

    @Autowired
    private TimesheetRepository timesheetRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public List<TimesheetReportDTO> getTimesheetReports() {

        List<TimesheetReportDTO> reports = new ArrayList<>();

        List<Timesheet> timesheets =
                timesheetRepository.findAll();

        for (Timesheet t : timesheets) {

            TimesheetReportDTO dto =
                    new TimesheetReportDTO();

            dto.setEmployeeName(
                    t.getEmployee() != null
                            ? t.getEmployee().getEmployeeName()
                            : "N/A");

            dto.setProjectName(
                    t.getProject() != null
                            ? t.getProject().getProjectName()
                            : "N/A");

            dto.setTaskTitle(
                    t.getTask() != null
                            ? t.getTask().getTitle()
                            : "N/A");

            dto.setHoursWorked(
                    t.getHoursWorked() != null
                            ? t.getHoursWorked().doubleValue()
                            : 0);

            dto.setWorkDate(t.getWorkDate());
            dto.setStatus(t.getStatus());

            reports.add(dto);
        }

        return reports;
    }

    @Override
    public List<TaskReportView> getTaskReports() {

        List<TaskReportView> reports =
                new ArrayList<>();

        List<Task> tasks =
                taskRepository.findAll();

        for (Task task : tasks) {

            TaskReportView dto =
                    new TaskReportView();

            dto.setTitle(task.getTitle());

            dto.setProjectName(
                    task.getProject() != null
                            ? task.getProject().getProjectName()
                            : "N/A");

            Employee employee = null;

            if (task.getEmployeeId() != null) {

                employee = employeeRepository
                        .findById(task.getEmployeeId())
                        .orElse(null);
            }

            dto.setAssigneeName(
                    employee != null
                            ? employee.getEmployeeName()
                            : "Unassigned");

            dto.setPriority(task.getPriority());
            dto.setStatus(task.getStatus());
            dto.setDueDate(task.getDueDate());

            reports.add(dto);
        }

        return reports;
    }

    @Override
    public List<ProjectProgressDTO> getProjectProgressReports() {

        List<ProjectProgressDTO> reports =
                new ArrayList<>();

        List<Project> projects =
                projectRepository.findAll();

        for (Project project : projects) {

            ProjectProgressDTO dto =
                    new ProjectProgressDTO();

            dto.setProjectName(
                    project.getProjectName());

            Employee manager = null;

            if (project.getManagerId() != null) {

                manager = employeeRepository
                        .findById(project.getManagerId())
                        .orElse(null);
            }

            dto.setManagerName(
                    manager != null
                            ? manager.getEmployeeName()
                            : "N/A");

            long completedTasks =
                    taskRepository.findAll()
                            .stream()
                            .filter(task ->
                                    task.getProject() != null
                                            && task.getProject()
                                                    .getProjectId()
                                                    .equals(project.getProjectId())
                                            && "COMPLETED"
                                                    .equalsIgnoreCase(task.getStatus()))
                            .count();

            long pendingTasks =
                    taskRepository.findAll()
                            .stream()
                            .filter(task ->
                                    task.getProject() != null
                                            && task.getProject()
                                                    .getProjectId()
                                                    .equals(project.getProjectId())
                                            && !"COMPLETED"
                                                    .equalsIgnoreCase(task.getStatus()))
                            .count();

            dto.setCompletedTasks(completedTasks);
            dto.setPendingTasks(pendingTasks);

            dto.setCompletionPct(
                    project.getProgress() != null
                            ? project.getProgress()
                            : 0);

            dto.setStatus(project.getStatus());

            reports.add(dto);
        }

        return reports;
    }

	
}