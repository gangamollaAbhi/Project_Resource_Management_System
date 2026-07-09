package com.prms.service;

import java.util.List;

import com.prms.entity.Task;

public interface ITaskService {

    Task saveTask(Task task);

    List<Task> getAllTasks();

    Task getTaskById(Long id);

    Task updateTask(Long id, Task task);

    void deleteTask(Long id);

    List<Task> getTasksByEmployeeId(Long employeeId);

    List<Task> getTasksByStatus(String status);

    List<Task> getTasksByPriority(String priority);

    Task updateTaskStatus(Long id, String status);

    List<Task> getTasksByManagerId(Long managerId);
}