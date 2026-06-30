package com.prms.service;

import java.util.List;

import com.prms.entity.Timesheet;

public interface ITimesheetService {
	   
	    Timesheet saveTimesheet(Timesheet timesheet);

	    List<Timesheet> getEmployeeTimesheets(Long employeeId);

}
