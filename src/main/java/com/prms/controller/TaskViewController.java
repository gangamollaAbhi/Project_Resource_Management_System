package com.prms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.prms.entity.Task;
import com.prms.service.ITaskService;

@Controller
@RequestMapping("/view/tasks")
public class TaskViewController {

    @Autowired
    private ITaskService taskService;

    @GetMapping
    public String listTasks(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            Model model) {
        if (status != null && !status.isEmpty()) {
            model.addAttribute("tasks", taskService.getTasksByStatus(status));
            model.addAttribute("filterStatus", status);
        } else if (priority != null && !priority.isEmpty()) {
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
        return "tasks/task-form";
    }

    @PostMapping("/save")
    public String saveTask(@ModelAttribute Task task, RedirectAttributes redirectAttributes) {
        taskService.saveTask(task);
        redirectAttributes.addFlashAttribute("successMessage", "Task '" + task.getTitle() + "' created successfully!");
        return "redirect:/view/tasks";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Task task = taskService.getTaskById(id);
        if (task == null) return "redirect:/view/tasks";
        model.addAttribute("task", task);
        return "tasks/task-form";
    }

    @PostMapping("/update/{id}")
    public String updateTask(@PathVariable Long id, @ModelAttribute Task task, RedirectAttributes redirectAttributes) {
        taskService.updateTask(id, task);
        redirectAttributes.addFlashAttribute("successMessage", "Task '" + task.getTitle() + "' updated successfully!");
        return "redirect:/view/tasks";
    }

    @GetMapping("/delete/{id}")
    public String deleteTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Task task = taskService.getTaskById(id);
        if (task != null) {
            taskService.deleteTask(id);
            redirectAttributes.addFlashAttribute("successMessage", "Task deleted successfully!");
        }
        return "redirect:/view/tasks";
    }
}
