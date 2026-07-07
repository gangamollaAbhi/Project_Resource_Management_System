package com.prms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prms.entity.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    long countByStatus(String status);

    List<Project> findByStatus(String status);

    List<Project> findByProjectNameContainingIgnoreCaseOrStatusContainingIgnoreCase(
            String projectName,
            String status);

    List<Project> findByManagerId(Long managerId);

    long countByManagerId(Long managerId);

    long countByManagerIdAndStatus(Long managerId, String status);
    
    List<Project> findByManagerIdOrderByStartDateDesc(Long managerId);
    
    List<Project> findByManagerIdOrderByProjectNameAsc(Long managerId);
}