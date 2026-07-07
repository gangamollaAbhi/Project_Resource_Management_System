package com.prms.serviceImpl;

import java.util.ArrayList;
import java.util.List;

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
                taskRepository.countByProject_ManagerIdAndStatus(managerId, "COMPLETED");

        long pending =
                taskRepository.countByProject_ManagerIdAndStatus(managerId, "PENDING");

        long inProgress =
                taskRepository.countByProject_ManagerIdAndStatus(managerId, "IN_PROGRESS");

        long blocked =
                taskRepository.countByProject_ManagerIdAndStatus(managerId, "BLOCKED");

        Long pendingTimesheets =
                timesheetRepository.countByProject_ManagerIdAndStatus(managerId, "PENDING");

        long totalTasks = completed + pending + inProgress + blocked;

        double completion = 0;

        if (totalTasks > 0) {
            completion = ((double) completed / totalTasks) * 100;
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
    public List<Project> getProjects(Long managerId) {

        return projectRepository.findByManagerId(managerId);
    }

    @Override
    public List<ProjectMember> getProjectMembers(Long managerId) {

        List<ProjectMember> members = new ArrayList<>();

        List<Project> projects =
                projectRepository.findByManagerId(managerId);

        for (Project project : projects) {

            members.addAll(
                    projectMemberRepository.findByProject_ProjectId(
                            project.getProjectId()));
        }

        return members;
    }

    @Override
    public List<Task> getTasks(Long managerId) {

        return taskRepository.findByProject_ManagerId(managerId);
    }

    @Override
    public List<Timesheet> getPendingTimesheets(Long managerId) {

        return timesheetRepository
                .findByProject_ManagerIdAndStatus(managerId,
                        "PENDING");
    }

}