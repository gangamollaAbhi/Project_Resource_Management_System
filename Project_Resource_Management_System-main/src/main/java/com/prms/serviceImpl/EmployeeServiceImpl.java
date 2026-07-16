package com.prms.serviceImpl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.prms.entity.Employee;
import com.prms.entity.User;
import com.prms.enums.Role;
import com.prms.repository.EmployeeRepository;
import com.prms.repository.UserRepository;
import com.prms.service.EmailService;
import com.prms.service.IEmployeeService;

import jakarta.transaction.Transactional;

@Service
public class EmployeeServiceImpl implements IEmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Override
    public Employee saveEmployee(Employee employee) {

        boolean isNewEmployee =
                employee.getEmployeeId() == null;

        Employee savedEmployee =
                employeeRepository.save(employee);

        if (isNewEmployee) {

            String generatedPassword =
                    "Emp@" + (System.currentTimeMillis() % 10000);

            User user = new User();

            user.setFullName(
                    employee.getEmployeeName());

            user.setEmail(
                    employee.getEmail());

            user.setUsername(
                    employee.getEmail());

            user.setPhone(
                    employee.getPhone());

            user.setRole(
                    Role.EMPLOYEE);

            user.setStatus(
                    "ACTIVE");

            user.setPassword(
                    passwordEncoder.encode(
                            generatedPassword));

            userRepository.save(user);
            
            
            System.out.println("Sending email to: " + employee.getEmail());

            emailService.sendEmployeeCredentials(
                    employee.getEmail(),
                    employee.getEmployeeName(),
                    generatedPassword);
        }

        return savedEmployee;
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee getEmployeeById(Long id) {

        return employeeRepository
                .findById(id)
                .orElseThrow();
    }

    @Override
    public Employee updateEmployee(Employee employee) {

        return employeeRepository.save(employee);
    }

    @Override
    public void deactivateEmployee(Long id) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElse(null);

        if (employee != null) {

            employee.setStatus("INACTIVE");

            employeeRepository.save(employee);
        }
    }

    @Override
    public List<Employee> searchEmployees(String keyword) {

        return employeeRepository
                .findByEmployeeNameContainingIgnoreCase(keyword);
    }

    @Override
    public long getActiveEmployeeCount() {

        return employeeRepository.countByStatus("ACTIVE");
    }

	@Override
	@Transactional
    public void deleteEmployeeById(Long id) {
        // Optional check: Ensure employee exists before attempting deletion
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
        } else {
            throw new RuntimeException("Employee not found with id: " + id);
        }
    }

	@Override
	@Transactional // Ensures the database transaction commits successfully
	public void changeStatus(Long id, String status) {
	   
	    Employee employee = employeeRepository.findById(id)
	        .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
	    
	    employee.setStatus(status);
	    
	    
	    employeeRepository.save(employee);
	}

	@Override
	public List<Employee> getAllEmployees(String keyword, String department) {
	    String cleanKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
	    String cleanDepartment = (department != null && !department.trim().isEmpty()) ? department.trim() : null;
	    
	    return employeeRepository.searchEmployees(cleanKeyword, cleanDepartment);
	}

	@Override
	public Employee getEmployeeProfileById(Long id) {
	    // Fetch the employee entity directly from the database using your repository
	    return employeeRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
	}
}