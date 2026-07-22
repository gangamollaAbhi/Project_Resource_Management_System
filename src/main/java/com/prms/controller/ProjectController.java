package com.prms.controller;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.prms.entity.Project;
import com.prms.entity.ProjectMember;
import com.prms.entity.Task;
import com.prms.entity.User;
import com.prms.enums.Role;
import com.prms.repository.ProjectMemberRepository;
import com.prms.repository.TaskRepository;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.UserRepository;
import com.prms.service.IProjectService;
import com.prms.service.IAdminNotificationService;
import com.prms.service.IEmployeeNotificationService;
@Controller
@RequestMapping("/admin/projects")
public class ProjectController {

    private final IProjectService projectService;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final IAdminNotificationService adminNotificationService;

    private static final String UPLOAD_DIR = "uploads";
    
    @Autowired
    private IEmployeeNotificationService employeeNotificationService;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    

    public ProjectController(
            IProjectService projectService,
            UserRepository userRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository,
            IAdminNotificationService adminNotificationService) {

        this.projectService = projectService;
        this.userRepository = userRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.adminNotificationService = adminNotificationService;
    }
    
    

    @GetMapping
    public String viewProjects(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Project> projects = projectService.searchProjects(keyword);

        Map<Long, String> managerNames = new HashMap<>();

        for (Project project : projects) {
            if (project.getManagerId() != null) {
                userRepository.findById(project.getManagerId()).ifPresent(manager -> {
                    String name = manager.getFullName() != null && !manager.getFullName().isBlank()
                            ? manager.getFullName()
                            : manager.getUsername();

                    managerNames.put(project.getProjectId(), name);
                });
            }
        }

        model.addAttribute("projects", projects);
        model.addAttribute("managerNames", managerNames);
        model.addAttribute("keyword", keyword);
        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "recentNotifications",
                adminNotificationService.getRecentNotifications());

        return "projects/project-list";
    }

    @GetMapping("/add")
    public String addProjectForm(Model model) {
        model.addAttribute("project", new Project());
        model.addAttribute("projectManagers", userRepository.findByRole(Role.PROJECT_MANAGER));
        model.addAttribute("employees", userRepository.findByRole(Role.EMPLOYEE));
        model.addAttribute("selectedMemberIds", List.of());

        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "recentNotifications",
                adminNotificationService.getRecentNotifications());


        return "projects/project-form";
    }

    @PostMapping("/save")
    @Transactional
    public String saveProject(@ModelAttribute Project project,
                              @RequestParam(value = "projectFile", required = false) MultipartFile projectFile,
                              @RequestParam(value = "memberIds", required = false) List<Long> memberIds) throws IOException {

    	boolean isUpdate = project.getProjectId() != null;
    	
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

                    employeeRepository.findByEmail(user.getEmail())
                            .ifPresent(employee -> {

                                employeeNotificationService.createNotification(

                                        employee.getEmployeeId(),

                                        "Project Assigned",

                                        "You have been assigned to project \"" +
                                                savedProject.getProjectName() + "\".",

                                        "PROJECT",

                                        "/employee/projects"
                                );

                            });
                }
            }
        }
        
        
        if (isUpdate) {

            adminNotificationService.createNotification(
                    "Project Updated",
                    "Project \"" + savedProject.getProjectName()
                            + "\" was updated successfully.",
                    "PROJECT",
                    savedProject.getProjectId(),
                    "/admin/projects/details/" + savedProject.getProjectId()
            );

        } else {

            adminNotificationService.createNotification(
                    "New Project Created",
                    "Project \"" + savedProject.getProjectName()
                            + "\" was created successfully.",
                    "PROJECT",
                    savedProject.getProjectId(),
                    "/admin/projects/details/" + savedProject.getProjectId()
            );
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

        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "recentNotifications",
                adminNotificationService.getRecentNotifications());


        return "projects/project-form";
    }

    @GetMapping("/details/{id}")
    public String projectDetails(@PathVariable("id") Long id, Model model) {
        Project project = projectService.getProjectById(id);

        if (project == null) {
            return "redirect:/admin/projects";
        }

        String managerName = "-";

        if (project.getManagerId() != null) {
            managerName = userRepository.findById(project.getManagerId())
                    .map(user -> user.getFullName() != null && !user.getFullName().isBlank()
                            ? user.getFullName()
                            : user.getUsername())
                    .orElse("-");
        }

        List<ProjectMember> members = projectMemberRepository.findByProject_ProjectId(id);
        List<Task> tasks = taskRepository.findByProject_ProjectId(id);

        model.addAttribute("project", project);
        model.addAttribute("managerName", managerName);
        model.addAttribute("members", members);
        model.addAttribute("tasks", tasks);

        return "projects/project-details";
    }

    @GetMapping("/delete/{id}")
    @Transactional
    public String deleteProject(@PathVariable("id") Long id) {

        Project project = projectService.getProjectById(id);

        String projectName = project != null
                ? project.getProjectName()
                : "Project";

        projectMemberRepository.deleteByProject_ProjectId(id);
        taskRepository.deleteByProject_ProjectId(id);
        projectService.deleteProject(id);

        adminNotificationService.createNotification(
                "Project Deleted",
                "Project \"" + projectName
                        + "\" was deleted from the system.",
                "PROJECT",
                id,
                "/admin/projects"
        );

        return "redirect:/admin/projects";
    }
}