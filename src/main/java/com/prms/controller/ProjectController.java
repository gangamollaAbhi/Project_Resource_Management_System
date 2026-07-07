package com.prms.controller;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.prms.entity.Project;
import com.prms.entity.ProjectMember;
import com.prms.entity.User;
import com.prms.enums.Role;
import com.prms.repository.ProjectMemberRepository;
import com.prms.repository.UserRepository;
import com.prms.service.IProjectService;
import com.prms.repository.TaskRepository;

@Controller
@RequestMapping("/admin/projects")
public class ProjectController {

    private final IProjectService projectService;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;

    private static final String UPLOAD_DIR = "uploads";
    private final TaskRepository taskRepository;
    
    public ProjectController(IProjectService projectService,
    		UserRepository userRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository) {
    	this.projectService = projectService;
    	this.userRepository = userRepository;
    	this.projectMemberRepository = projectMemberRepository;
    	this.taskRepository = taskRepository;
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
        model.addAttribute("projectManagers", userRepository.findByRole(Role.PROJECT_MANAGER));
        model.addAttribute("employees", userRepository.findByRole(Role.EMPLOYEE));
        model.addAttribute("selectedMemberIds", List.of());
        return "projects/project-form";
    }

    @PostMapping("/save")
    @Transactional
    public String saveProject(@ModelAttribute Project project,
                              @RequestParam(value = "projectFile", required = false) MultipartFile projectFile,
                              @RequestParam(value = "memberIds", required = false) List<Long> memberIds) throws IOException {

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

        Project savedProject = projectService.saveProject(project);

        projectMemberRepository.deleteByProject_ProjectId(savedProject.getProjectId());

        if (memberIds != null && !memberIds.isEmpty()) {
            for (Long userId : memberIds) {
                User user = userRepository.findById(userId).orElse(null);

                if (user != null && user.getRole() == Role.EMPLOYEE) {
                    ProjectMember member = new ProjectMember();
                    member.setProject(savedProject);
                    member.setUser(user);
                    projectMemberRepository.save(member);
                }
            }
        }

        return "redirect:/admin/projects";
    }

    @GetMapping("/edit/{id}")
    public String editProjectForm(@PathVariable("id") Long id, Model model) {
        Project project = projectService.getProjectById(id);

        if (project == null) {
            return "redirect:/admin/projects";
        }

        List<Long> selectedMemberIds = projectMemberRepository.findByProject_ProjectId(id)
                .stream()
                .map(member -> member.getUser().getId())
                .collect(Collectors.toList());

        model.addAttribute("project", project);
        model.addAttribute("projectManagers", userRepository.findByRole(Role.PROJECT_MANAGER));
        model.addAttribute("employees", userRepository.findByRole(Role.EMPLOYEE));
        model.addAttribute("selectedMemberIds", selectedMemberIds);

        return "projects/project-form";
    }

    @GetMapping("/delete/{id}")
    @Transactional
    public String deleteProject(@PathVariable("id") Long id) {
        projectMemberRepository.deleteByProject_ProjectId(id);
        taskRepository.deleteByProject_ProjectId(id);
        projectService.deleteProject(id);
        return "redirect:/admin/projects";
    }
}