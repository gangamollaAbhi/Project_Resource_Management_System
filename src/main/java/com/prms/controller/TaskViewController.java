package com.prms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prms.entity.Project;
import com.prms.entity.Task;
import com.prms.repository.ProjectRepository;
import com.prms.service.ITaskService;

@Controller
@RequestMapping("/view/tasks")
public class TaskViewController {

    @Autowired
    private ITaskService taskService;

    @Autowired
    private ProjectRepository projectRepository;

    @GetMapping
    public String listTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            Model model) {

        if (status != null && !status.isBlank()) {
            model.addAttribute("tasks", taskService.getTasksByStatus(status));
            model.addAttribute("filterStatus", status);
        } else if (priority != null && !priority.isBlank()) {
            model.addAttribute("tasks", taskService.getTasksByPriority(priority));
            model.addAttribute("filterPriority", priority);
        } else {
            model.addAttribute("tasks", taskService.getAllTasks());
        }

        return "tasks/task-list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("projects", projectRepository.findAll());
        return "tasks/task-form";
    }

    @PostMapping("/save")
    public String saveTask(
            @ModelAttribute Task task,
            @RequestParam(value = "projectId", required = false) Long projectId,
            RedirectAttributes redirectAttributes) {

        if (projectId != null) {
            Project project = projectRepository.findById(projectId).orElse(null);
            task.setProject(project);

            if (project != null) {
                task.setProjectDocument(project.getProjectDocument());
            }
        }

        taskService.saveTask(task);

        redirectAttributes.addFlashAttribute("successMessage", "Task created successfully!");
        return "redirect:/view/tasks";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Task task = taskService.getTaskById(id);

        if (task == null) {
            return "redirect:/view/tasks";
        }

        model.addAttribute("task", task);
        model.addAttribute("projects", projectRepository.findAll());
        return "tasks/task-form";
    }

    @PostMapping("/update/{id}")
    public String updateTask(
            @PathVariable Long id,
            @ModelAttribute Task task,
            @RequestParam(value = "projectId", required = false) Long projectId,
            RedirectAttributes redirectAttributes) {

        if (projectId != null) {
            Project project = projectRepository.findById(projectId).orElse(null);
            task.setProject(project);

            if (project != null) {
                task.setProjectDocument(project.getProjectDocument());
            }
        }

        taskService.updateTask(id, task);

        redirectAttributes.addFlashAttribute("successMessage", "Task updated successfully!");
        return "redirect:/view/tasks";
    }

    @GetMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        taskService.deleteTask(id);
        redirectAttributes.addFlashAttribute("successMessage", "Task deleted successfully!");
        return "redirect:/view/tasks";
    }
}