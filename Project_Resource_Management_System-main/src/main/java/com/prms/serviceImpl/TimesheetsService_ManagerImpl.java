package com.prms.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.prms.entity.Timesheet;
import com.prms.repository.TimesheetRepository_Manager;
import com.prms.service.ITimesheetService_Manager;

@Service
public class TimesheetsService_ManagerImpl implements ITimesheetService_Manager {
	
	@Autowired
	private TimesheetRepository_Manager timesheetRepository_manager;

	

	@Override
	public List<Timesheet> getAllTimesheets() {
		// TODO Auto-generated method stub
		return timesheetRepository_manager.findAll();
	}

	@Override
	public long getTotalTimesheets() {
		// TODO Auto-generated method stub
		return timesheetRepository_manager.count() ;
	}

	@Override
	public long getPendingTimesheets() {
		// TODO Auto-generated method stub
		return timesheetRepository_manager.countByStatus("PENDING");
	}

	@Override
	public long getApprovedTimesheets() {
		// TODO Auto-generated method stub
		return timesheetRepository_manager.countByStatus("APPROVED");
	}

	@Override
	public long getRejectedTimesheets() {
		// TODO Auto-generated method stub
		return timesheetRepository_manager.countByStatus("REJECTED");
	}

	@Override
	public void approveTimesheet(Long id) {
		// TODO Auto-generated method stub
		Timesheet timesheet = timesheetRepository_manager.findById(id)
				.orElseThrow(()-> new RuntimeException("Timesheet not found"));
		
		         timesheet.setStatus("APPROVED");
		         timesheetRepository_manager.save(timesheet);
	}

	@Override
	public void rejectTimesheet(Long id) {
		Timesheet timesheet = timesheetRepository_manager.findById(id)
				.orElseThrow(()->new RuntimeException("Timesheet not found"));
		
		           timesheet.setStatus("REJECTED");
		           
		           timesheetRepository_manager.save(timesheet);
		
	}

}
