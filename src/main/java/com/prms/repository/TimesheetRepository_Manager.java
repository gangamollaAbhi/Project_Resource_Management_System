package com.prms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.prms.entity.Timesheet;

interface TimesheetRepository_Manager extends JpaRepository<Timesheet, Long>  {

	
}
