package com.prms.service;

import java.util.List;

import com.prms.entity.Timesheet;

public interface ITimesheetService {
	   
	  List<Timesheet> getTimesheetsByEmployee(Long employeeId);
	  List<Timesheet> getEmployeeTimesheets(Long employeeId);
	  void saveTimesheet(Timesheet timesheet);

	  Double getEmployeeHours(Long employeeId);

	  Long getPendingCount(Long employeeId);

	  Long getApprovedCount(Long employeeId);

	  Long getRejectedCount(Long employeeId);
}
