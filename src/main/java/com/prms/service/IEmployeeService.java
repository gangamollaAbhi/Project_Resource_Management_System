package com.prms.service;

import java.util.List;

import com.prms.entity.Employee;

public interface IEmployeeService {

    Employee saveEmployee(Employee employee);

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);
    
    

    Employee updateEmployee(Employee employee);

    void deactivateEmployee(Long id);

    List<Employee> searchEmployees(String keyword);

    long getActiveEmployeeCount();

	void deleteEmployeeById(Long id);
// add new code 
	void changeStatus(Long id, String string);
	List<Employee> getAllEmployees(String keyword, String department);
	Employee getEmployeeProfileById(Long id);
    
    
}