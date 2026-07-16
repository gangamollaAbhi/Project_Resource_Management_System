package com.prms.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.prms.entity.Project;
import com.prms.repository.ProjectRepository;
import com.prms.service.IProjectService;

@Service
public class ProjectServiceImpl implements IProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public List<Project> searchProjects(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return projectRepository.findAll();
        }

        String searchKeyword = keyword.trim();

        return projectRepository.findByProjectNameContainingIgnoreCaseOrStatusContainingIgnoreCase(
                searchKeyword,
                searchKeyword);
    }

    @Override
    public Project getProjectById(Long projectId) {
        return projectRepository.findById(projectId).orElse(null);
    }

    @Override
    public Project saveProject(Project project) {
        if (project.getStatus() == null || project.getStatus().trim().isEmpty()) {
            project.setStatus("PLANNED");
        }

        if (project.getProgress() == null) {
            project.setProgress(0);
        }

        if (project.getProgress() < 0) {
            project.setProgress(0);
        }

        if (project.getProgress() > 100) {
            project.setProgress(100);
        }

        return projectRepository.save(project);
    }

    @Override
    public void deleteProject(Long projectId) {
        projectRepository.deleteById(projectId);
    }
}