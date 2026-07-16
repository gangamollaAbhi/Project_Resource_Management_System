package com.prms.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.prms.entity.Project;
import com.prms.entity.Task;
import com.prms.repository.ProjectRepository;
import com.prms.repository.TaskRepository;
import com.prms.service.ITaskService;
import com.prms.service.IAdminNotificationService;
import com.prms.service.IEmployeeNotificationService;
@Service
public class TaskServiceImpl implements ITaskService {

    @Autowired
    private TaskRepository repo;

    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private IAdminNotificationService adminNotificationService;
    
    @Autowired
    private IEmployeeNotificationService employeeNotificationService;

    @Override
    public Task saveTask(Task task) {

        Task savedTask = repo.save(task);

        updateProjectProgress(savedTask.getProject());

        adminNotificationService.createNotification(
                "New Task Created",
                "Task \"" + savedTask.getTitle() + "\" was created successfully.",
                "TASK",
                savedTask.getTaskId(),
                "/view/tasks"
        );
        
        
        if (savedTask.getEmployeeId() != null) {

            employeeNotificationService.createNotification(
                    savedTask.getEmployeeId(),
                    "New Task Assigned",
                    "You have been assigned the task \"" +
                            savedTask.getTitle() + "\".",
                    "TASK",
                    "/employee/tasks"
            );
        }

        return savedTask;
    }

    @Override
    public List<Task> getAllTasks() {
        return repo.findAll();
    }

    @Override
    public Task getTaskById(Long id) {
        return repo.findById(id).orElse(null);
    }

    @Override
    public Task updateTask(Long id, Task task) {

        Task existing = repo.findById(id).orElse(null);

        if (existing != null) {

            Project oldProject = existing.getProject();

            existing.setProject(task.getProject());
            existing.setProjectDocument(task.getProjectDocument());
            existing.setEmployeeId(task.getEmployeeId());
            existing.setTitle(task.getTitle());
            existing.setDescription(task.getDescription());
            existing.setPriority(task.getPriority());
            existing.setStatus(task.getStatus());
            existing.setStartDate(task.getStartDate());
            existing.setDueDate(task.getDueDate());

            Task updatedTask = repo.save(existing);

            updateProjectProgress(oldProject);
            updateProjectProgress(updatedTask.getProject());

            adminNotificationService.createNotification(
                    "Task Updated",
                    "Task \"" + updatedTask.getTitle()
                            + "\" was updated successfully.",
                    "TASK",
                    updatedTask.getTaskId(),
                    "/view/tasks"
            );
            
            
            if (updatedTask.getEmployeeId() != null) {

                employeeNotificationService.createNotification(
                        updatedTask.getEmployeeId(),
                        "Task Updated",
                        "Task \"" +
                                updatedTask.getTitle() +
                                "\" has been updated.",
                        "TASK",
                        "/employee/tasks"
                );
            }

            return updatedTask;
        }

        return null;
    }

    @Override
    public void deleteTask(Long id) {

        Task existing = repo.findById(id).orElse(null);

        if (existing != null) {

            Project project = existing.getProject();
            String taskTitle = existing.getTitle();

            repo.deleteById(id);

            updateProjectProgress(project);

            adminNotificationService.createNotification(
                    "Task Deleted",
                    "Task \"" + taskTitle
                            + "\" was deleted from the system.",
                    "TASK",
                    id,
                    "/view/tasks"
            );
            
            if (existing.getEmployeeId() != null) {

                employeeNotificationService.createNotification(
                        existing.getEmployeeId(),
                        "Task Removed",
                        "Task \"" +
                                taskTitle +
                                "\" has been removed.",
                        "TASK",
                        "/employee/tasks"
                );
            }
        }
    }

    @Override
    public List<Task> getTasksByEmployeeId(Long employeeId) {
        return repo.findByEmployeeId(employeeId);
    }

    @Override
    public List<Task> getTasksByStatus(String status) {
        return repo.findByStatus(status);
    }

    @Override
    public List<Task> getTasksByPriority(String priority) {
        return repo.findByPriority(priority);
    }

    @Override
    public Task updateTaskStatus(Long id, String status) {

        Task existing = repo.findById(id).orElse(null);

        if (existing != null) {

            String oldStatus = existing.getStatus();

            existing.setStatus(status);

            Task updatedTask = repo.save(existing);

            updateProjectProgress(updatedTask.getProject());

            if (oldStatus == null
                    || !oldStatus.equalsIgnoreCase(status)) {

                adminNotificationService.createNotification(
                        "Task Status Changed",
                        "Task \"" + updatedTask.getTitle()
                                + "\" status changed from "
                                + (oldStatus != null ? oldStatus : "N/A")
                                + " to " + status + ".",
                        "TASK",
                        updatedTask.getTaskId(),
                        "/view/tasks"
                );
                
                
                if (updatedTask.getEmployeeId() != null) {

                    employeeNotificationService.createNotification(
                            updatedTask.getEmployeeId(),
                            "Task Status Updated",
                            "Status of task \"" +
                                    updatedTask.getTitle() +
                                    "\" changed to " +
                                    status + ".",
                            "TASK",
                            "/employee/tasks"
                    );
                }
            }

            return updatedTask;
        }

        return null;
    }

    @Override
    public List<Task> getTasksByManagerId(Long managerId) {
        return repo.findByProject_ManagerId(managerId);
    }

    private void updateProjectProgress(Project project) {
        if (project == null || project.getProjectId() == null) {
            return;
        }

        Long projectId = project.getProjectId();

        long totalTasks = repo.countByProject_ProjectId(projectId);
        long completedTasks = repo.countByProject_ProjectIdAndStatus(projectId, "COMPLETED");

        int progress = 0;

        if (totalTasks > 0) {
            progress = (int) Math.round((completedTasks * 100.0) / totalTasks);
        }

        project.setProgress(progress);

        if (progress == 100 && totalTasks > 0) {
            project.setStatus("COMPLETED");
        } else if (progress > 0 && progress < 100) {
            project.setStatus("IN_PROGRESS");
        } else if (progress == 0 && totalTasks > 0 && "COMPLETED".equals(project.getStatus())) {
            project.setStatus("PLANNED");
        }

        projectRepository.save(project);
    }
}