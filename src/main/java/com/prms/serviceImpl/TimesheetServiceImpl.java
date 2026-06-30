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
    public Timesheet saveTimesheet(Timesheet timesheet) {
        return timesheetRepository.save(timesheet);
    }

    @Override
    public List<Timesheet> getEmployeeTimesheets(Long employeeId) {
        return timesheetRepository.findByEmployeeEmployeeId(employeeId);
    }
}
