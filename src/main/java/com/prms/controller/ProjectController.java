package com.prms.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.prms.entity.Project;
import com.prms.service.IProjectService;

@Controller
@RequestMapping("/admin/projects")
public class ProjectController {

    private final IProjectService projectService;
    private static final String UPLOAD_DIR = "uploads";

    public ProjectController(IProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String viewProjects(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("projects", projectService.searchProjects(keyword));
        model.addAttribute("keyword", keyword);
        return "projects/project-list";
    }

    @GetMapping("/add")
    public String addProjectForm(Model model) {
        model.addAttribute("project", new Project());
        return "projects/project-form";
    }

    @PostMapping("/save")
    public String saveProject(@ModelAttribute Project project,
                              @RequestParam(value = "projectFile", required = false) MultipartFile projectFile) throws IOException {

        if (project.getProjectId() != null) {
            Project existingProject = projectService.getProjectById(project.getProjectId());
            if (existingProject != null && (projectFile == null || projectFile.isEmpty())) {
                project.setProjectDocument(existingProject.getProjectDocument());
            }
        }

        if (projectFile != null && !projectFile.isEmpty()) {
            Path uploadPath = Paths.get(UPLOAD_DIR);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String fileName = System.currentTimeMillis() + "_" + projectFile.getOriginalFilename();

            Files.copy(
                    projectFile.getInputStream(),
                    uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING
            );

            project.setProjectDocument(fileName);
        }

        projectService.saveProject(project);
        return "redirect:/admin/projects";
    }

    @GetMapping("/edit/{id}")
    public String editProjectForm(@PathVariable("id") Long id, Model model) {
        Project project = projectService.getProjectById(id);

        if (project == null) {
            return "redirect:/admin/projects";
        }

        model.addAttribute("project", project);
        return "projects/project-form";
    }

    @GetMapping("/delete/{id}")
    public String deleteProject(@PathVariable("id") Long id) {
        projectService.deleteProject(id);
        return "redirect:/admin/projects";
    }
}