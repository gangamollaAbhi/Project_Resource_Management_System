package com.prms.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.prms.entity.Timesheet;
import com.prms.repository.TimesheetRepository;
import com.prms.service.ITimesheetService;

@Service
public class TimesheetServiceImpl implements ITimesheetService {

    @Autowired
    private TimesheetRepository timesheetRepository;

    @Override
    public List<Timesheet> getTimesheetsByEmployee(Long employeeId) {
        return timesheetRepository.findByEmployeeEmployeeId(employeeId);
    }

    @Override
    public Double getEmployeeHours(Long employeeId) {
        return timesheetRepository.getEmployeeHours(employeeId);
    }

    @Override
    public Long getPendingCount(Long employeeId) {
        return timesheetRepository
                .countByEmployeeEmployeeIdAndStatus(employeeId, "PENDING");
    }

    @Override
    public Long getApprovedCount(Long employeeId) {
        return timesheetRepository
                .countByEmployeeEmployeeIdAndStatus(employeeId, "APPROVED");
    }

    @Override
    public Long getRejectedCount(Long employeeId) {
        return timesheetRepository
                .countByEmployeeEmployeeIdAndStatus(employeeId, "REJECTED");
    }
    
    @Override
    public List<Timesheet> getEmployeeTimesheets(Long employeeId) {

        return timesheetRepository
                .findByEmployeeEmployeeId(employeeId);
    }

	
	 @Override
	    public void saveTimesheet(Timesheet timesheet) {
	        timesheetRepository.save(timesheet);
	    }
}