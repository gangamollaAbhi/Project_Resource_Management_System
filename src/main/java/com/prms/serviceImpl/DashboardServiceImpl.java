package com.prms.serviceImpl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.prms.dto.AdminDashboardDTO;
import com.prms.entity.Employee;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.ProjectRepository;
import com.prms.repository.ResourceAllocationRepository;
import com.prms.repository.TaskRepository;
import com.prms.service.IDashboardService;

@Service
public class DashboardServiceImpl implements IDashboardService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ResourceAllocationRepository resourceAllocationRepository;

    @Override
    public AdminDashboardDTO getAdminDashboard() {
        AdminDashboardDTO dto = new AdminDashboardDTO();

        dto.setTotalEmployees(employeeRepository.count());
        dto.setTotalProjects(projectRepository.count());
        dto.setActiveProjects(projectRepository.countByStatus("IN_PROGRESS"));
        dto.setCompletedProjects(projectRepository.countByStatus("COMPLETED"));
        dto.setPendingTasks(taskRepository.countByStatus("PENDING"));

        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();

        for (Object[] row : resourceAllocationRepository.sumAllocationByEmployee()) {
            Long employeeId = (Long) row[0];
            Long totalAllocation = (Long) row[1];
            String label = employeeRepository.findById(employeeId)
                    .map(Employee::getEmployeeName)
                    .orElse("Employee " + employeeId);
            labels.add(label);
            values.add(totalAllocation.intValue());
        }

        dto.setUtilizationLabels(labels);
        dto.setUtilizationValues(values);

        return dto;
    }
}
