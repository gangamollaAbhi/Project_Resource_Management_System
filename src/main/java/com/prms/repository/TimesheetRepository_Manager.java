package com.prms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.prms.entity.Timesheet;

@Repository
public interface TimesheetRepository_Manager extends JpaRepository<Timesheet, Long>  {
	    long countByStatus(String status);

	   
	
}
