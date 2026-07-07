package com.prms.service;

import java.util.List;

import com.prms.entity.Timesheet;

public interface ITimesheetService_Manager {

	List<Timesheet> getAllTimesheets();

    long getTotalTimesheets();

    long getPendingTimesheets();

    long getApprovedTimesheets();

    long getRejectedTimesheets();
    
    void approveTimesheet(Long id);

    void rejectTimesheet(Long id);
	

}
