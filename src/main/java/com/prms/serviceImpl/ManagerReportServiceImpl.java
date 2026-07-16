package com.prms.serviceImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.prms.dto.ManagerReportDTO;
import com.prms.entity.Project;
import com.prms.entity.ProjectMember;
import com.prms.entity.Task;
import com.prms.entity.Timesheet;
import com.prms.repository.ProjectMemberRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.TimesheetRepository;
import com.prms.service.IManagerReportService;

@Service
public class ManagerReportServiceImpl implements IManagerReportService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final TimesheetRepository timesheetRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public ManagerReportServiceImpl(ProjectRepository projectRepository,
                                    TaskRepository taskRepository,
                                    TimesheetRepository timesheetRepository,
                                    ProjectMemberRepository projectMemberRepository) {

        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.timesheetRepository = timesheetRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    @Override
    public ManagerReportDTO getDashboard(Long managerId) {

        ManagerReportDTO dto = new ManagerReportDTO();

        long totalProjects =
                projectRepository.countByManagerId(managerId);

        long totalMembers =
                projectMemberRepository.countByProject_ManagerId(managerId);

        long completed =
                taskRepository.countByProject_ManagerIdAndStatus(
                        managerId,
                        "COMPLETED");

        long pending =
                taskRepository.countByProject_ManagerIdAndStatus(
                        managerId,
                        "PENDING");

        long inProgress =
                taskRepository.countByProject_ManagerIdAndStatus(
                        managerId,
                        "IN_PROGRESS");

        long blocked =
                taskRepository.countByProject_ManagerIdAndStatus(
                        managerId,
                        "BLOCKED");

        Long pendingTimesheets =
                timesheetRepository
                        .countByProject_ManagerIdAndStatus(
                                managerId,
                                "PENDING");

        long totalTasks =
                completed +
                pending +
                inProgress +
                blocked;

        double completion = 0;

        if (totalTasks > 0) {

            completion =
                    ((double) completed / totalTasks) * 100;
        }

        dto.setTotalProjects(totalProjects);
        dto.setTotalTeamMembers(totalMembers);
        dto.setCompletedTasks(completed);
        dto.setPendingTasks(pending);
        dto.setInProgressTasks(inProgress);
        dto.setBlockedTasks(blocked);

        dto.setPendingTimesheets(
                pendingTimesheets == null ? 0 : pendingTimesheets);

        dto.setCompletionPercentage(
                Math.round(completion * 100.0) / 100.0);

        return dto;
    }
    
    @Override
    public List<Project> getProjects(Long managerId,
                                     Long projectId,
                                     String status,
                                     LocalDate fromDate,
                                     LocalDate toDate) {

        List<Project> projects =
                projectRepository.findByManagerId(managerId);

        return projects.stream()

                .filter(project ->
                        projectId == null ||
                        project.getProjectId().equals(projectId))

                .filter(project ->
                        status == null ||
                        status.isBlank() ||
                        project.getStatus().equalsIgnoreCase(status))

                .filter(project -> {

                    if (fromDate == null) {
                        return true;
                    }

                    return project.getStartDate() != null &&
                           !project.getStartDate().isBefore(fromDate);
                })

                .filter(project -> {

                    if (toDate == null) {
                        return true;
                    }

                    return project.getEndDate() != null &&
                           !project.getEndDate().isAfter(toDate);
                })

                .sorted((p1, p2) ->
                        p1.getProjectName()
                          .compareToIgnoreCase(p2.getProjectName()))

                .collect(Collectors.toList());
    }



    @Override
    public List<ProjectMember> getProjectMembers(Long managerId) {

        List<ProjectMember> members =
                new ArrayList<>();

        List<Project> projects =
                projectRepository.findByManagerId(managerId);

        for (Project project : projects) {

            members.addAll(

                    projectMemberRepository
                            .findByProject_ProjectId(
                                    project.getProjectId()));
        }

        return members;
    }
    
    
    
    @Override
    public List<Task> getTasks(Long managerId,
                               Long projectId,
                               String status,
                               LocalDate fromDate,
                               LocalDate toDate) {

        List<Task> tasks =
                taskRepository.findByProject_ManagerId(managerId);

        return tasks.stream()

                .filter(task ->
                        projectId == null ||
                        (task.getProject() != null &&
                         task.getProject().getProjectId().equals(projectId)))

                .filter(task ->
                        status == null ||
                        status.isBlank() ||
                        task.getStatus().equalsIgnoreCase(status))

                .filter(task -> {

                    if (fromDate == null) {
                        return true;
                    }

                    return task.getStartDate() != null &&
                           !task.getStartDate().isBefore(fromDate);
                })

                .filter(task -> {

                    if (toDate == null) {
                        return true;
                    }

                    return task.getDueDate() != null &&
                           !task.getDueDate().isAfter(toDate);
                })

                .sorted((t1, t2) -> {

                    if (t1.getDueDate() == null && t2.getDueDate() == null) {
                        return 0;
                    }

                    if (t1.getDueDate() == null) {
                        return 1;
                    }

                    if (t2.getDueDate() == null) {
                        return -1;
                    }

                    return t1.getDueDate().compareTo(t2.getDueDate());
                })

                .collect(Collectors.toList());
    }



    @Override
    public List<Timesheet> getPendingTimesheets(Long managerId,
                                                Long projectId,
                                                LocalDate fromDate,
                                                LocalDate toDate) {

        List<Timesheet> timesheets =
                timesheetRepository.findByProject_ManagerIdAndStatus(
                        managerId,
                        "PENDING");

        return timesheets.stream()

                .filter(sheet ->
                        projectId == null ||
                        (sheet.getProject() != null &&
                         sheet.getProject().getProjectId().equals(projectId)))

                .filter(sheet -> {

                    if (fromDate == null) {
                        return true;
                    }

                    return sheet.getWorkDate() != null &&
                           !sheet.getWorkDate().isBefore(fromDate);
                })

                .filter(sheet -> {

                    if (toDate == null) {
                        return true;
                    }

                    return sheet.getWorkDate() != null &&
                           !sheet.getWorkDate().isAfter(toDate);
                })

                .sorted((s1, s2) -> {

                    if (s1.getWorkDate() == null && s2.getWorkDate() == null) {
                        return 0;
                    }

                    if (s1.getWorkDate() == null) {
                        return 1;
                    }

                    if (s2.getWorkDate() == null) {
                        return -1;
                    }

                    return s2.getWorkDate().compareTo(s1.getWorkDate());
                })

                .collect(Collectors.toList());
    }
    
    
    @Override
    public ManagerReportDTO getFilteredDashboard(
            Long managerId,
            Long projectId,
            String status,
            LocalDate fromDate,
            LocalDate toDate) {

        List<Project> projects =
                getProjects(
                        managerId,
                        projectId,
                        status,
                        fromDate,
                        toDate);

        List<Task> tasks =
                getTasks(
                        managerId,
                        projectId,
                        status,
                        fromDate,
                        toDate);

        List<Timesheet> pendingSheets =
                getPendingTimesheets(
                        managerId,
                        projectId,
                        fromDate,
                        toDate);

        ManagerReportDTO dto = new ManagerReportDTO();

        dto.setTotalProjects(projects.size());

        dto.setTotalTeamMembers(
                projectMemberRepository.countByProject_ManagerId(managerId));

        long completed =
                tasks.stream()
                        .filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus()))
                        .count();

        long pending =
                tasks.stream()
                        .filter(t -> "PENDING".equalsIgnoreCase(t.getStatus()))
                        .count();

        long inProgress =
                tasks.stream()
                        .filter(t -> "IN_PROGRESS".equalsIgnoreCase(t.getStatus()))
                        .count();

        long blocked =
                tasks.stream()
                        .filter(t -> "BLOCKED".equalsIgnoreCase(t.getStatus()))
                        .count();

        dto.setCompletedTasks(completed);

        dto.setPendingTasks(pending);

        dto.setInProgressTasks(inProgress);

        dto.setBlockedTasks(blocked);

        dto.setPendingTimesheets((long) pendingSheets.size());

        long totalTasks =
                completed +
                pending +
                inProgress +
                blocked;

        double completion = 0;

        if (totalTasks > 0) {

            completion =
                    ((double) completed / totalTasks) * 100;
        }

        dto.setCompletionPercentage(
                Math.round(completion * 100.0) / 100.0);

        return dto;
    }

}