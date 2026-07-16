package com.prms.controller;

import java.util.List;
import com.prms.service.ITaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.prms.entity.Task;
import com.prms.service.ITaskService;

@RestController
@RequestMapping("/tasks")
public class TaskController {
	
	@Autowired
	private ITaskService taskService;

    @Autowired
    private ITaskService service;

    @PostMapping
    public Task saveTask(@RequestBody Task task) { return service.saveTask(task); }

    @GetMapping
    public List<Task> getAllTasks() { return service.getAllTasks(); }

    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) { return service.getTaskById(id); }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @RequestBody Task task) { return service.updateTask(id, task); }

    @DeleteMapping("/{id}")
    public String deleteTask(@PathVariable Long id) {
        service.deleteTask(id);
        return "Task Deleted Successfully";
    }

    //@GetMapping("/project/{projectId}")
    //public List<Task> getTasksByProject(@PathVariable Long projectId) { return service.getTasksByProjectId(projectId); }

    @GetMapping("/employee/{employeeId}")
    public List<Task> getTasksByEmployee(@PathVariable Long employeeId) { return service.getTasksByEmployeeId(employeeId); }

    @GetMapping("/status/{status}")
    public List<Task> getTasksByStatus(@PathVariable String status) { return service.getTasksByStatus(status); }

    @GetMapping("/priority/{priority}")
    public List<Task> getTasksByPriority(@PathVariable String priority) { return service.getTasksByPriority(priority); }

    @PatchMapping("/{id}/status")
    public Task updateTaskStatus(@PathVariable Long id, @RequestParam String status) { return service.updateTaskStatus(id, status); }
}
