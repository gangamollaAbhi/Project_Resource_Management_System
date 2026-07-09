package com.prms.repository;

import java.util.List;



import org.springframework.data.jpa.repository.JpaRepository;

import com.prms.entity.ProjectMember;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    List<ProjectMember> findByProject_ProjectId(Long projectId);

    List<ProjectMember> findByUser_Id(Long userId);

    void deleteByProject_ProjectId(Long projectId);


    long countByProject_ManagerId(Long managerId);

    List<ProjectMember> findByProject_ManagerId(Long managerId);
    
    


}