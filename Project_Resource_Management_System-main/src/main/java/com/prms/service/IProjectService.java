package com.prms.service;

import java.util.List;

import com.prms.entity.Project;

public interface IProjectService {

    List<Project> getAllProjects();

    List<Project> searchProjects(String keyword);

    Project getProjectById(Long projectId);

    Project saveProject(Project project);

    void deleteProject(Long projectId);
}