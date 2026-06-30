package com.prms.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.prms.entity.Task;
import com.prms.repository.TaskRepository;
import com.prms.service.ITaskService;

@Service
public class TaskServiceImpl implements ITaskService {

    @Autowired
    private TaskRepository repo;

    @Override
    public Task saveTask(Task task) {
        return repo.save(task);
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
            existing.setProject(task.getProject());
            existing.setProjectDocument(task.getProjectDocument());
            existing.setEmployeeId(task.getEmployeeId());
            existing.setTitle(task.getTitle());
            existing.setDescription(task.getDescription());
            existing.setPriority(task.getPriority());
            existing.setStatus(task.getStatus());
            existing.setStartDate(task.getStartDate());
            existing.setDueDate(task.getDueDate());

            return repo.save(existing);
        }

        return null;
    }

    @Override
    public void deleteTask(Long id) {
        repo.deleteById(id);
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
            existing.setStatus(status);
            return repo.save(existing);
        }

        return null;
    }
}