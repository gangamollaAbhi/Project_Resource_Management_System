package com.prms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.prms.entity.ResourceAllocation;

public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, Long> {

    @Query("SELECT ra.employeeId, SUM(ra.allocationPercentage) FROM ResourceAllocation ra GROUP BY ra.employeeId")
    List<Object[]> sumAllocationByEmployee();
}
