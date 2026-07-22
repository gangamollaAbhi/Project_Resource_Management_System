package com.prms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.prms.entity.Employee;
import com.prms.service.IEmployeeService;
import com.prms.service.ITaskService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.prms.service.IAdminNotificationService;
@Controller
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private IEmployeeService employeeService;


    @Autowired
    private ITaskService taskService;
    
    @Autowired
    private IAdminNotificationService adminNotificationService;

    @GetMapping("/tasks")
    public String myTasks(Model model) {

        model.addAttribute(
                "tasks",
                taskService.getAllTasks());

        return "tasks/task-list";
    }
    
    @PostMapping("/task/status")
    public String updateTaskStatus(
            @RequestParam Long taskId,
            @RequestParam String status) {

        taskService.updateTaskStatus(taskId, status);

        return "redirect:/employees/tasks";
    }


    @GetMapping
    public String viewEmployees(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            Model model) {

        // Get employees
        List<Employee> employeeList = employeeService.getAllEmployees(keyword, department);

        // Send employee list
        model.addAttribute("employees", employeeList);

        // Active Employees Count
        long activeEmployees = employeeList.stream()
                .filter(emp -> "ACTIVE".equalsIgnoreCase(emp.getStatus()))
                .count();

        model.addAttribute("activeEmployees", activeEmployees);

        // Search values
        model.addAttribute("selectedKeyword", keyword);
        model.addAttribute("selectedDept", department);

        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "recentNotifications",
                adminNotificationService.getRecentNotifications());
        return "employees/employee-list";
    }

    @GetMapping("/add")
    public String addEmployeeForm(Model model) {

        model.addAttribute("employee", new Employee());
        model.addAttribute(
                "unreadCount",
                adminNotificationService.getUnreadCount());

        model.addAttribute(
                "recentNotifications",
                adminNotificationService.getRecentNotifications());


        return "employees/employee-form";
    }

    @PostMapping("/save")
    public String saveEmployee(
            @ModelAttribute Employee employee,
            RedirectAttributes redirectAttributes) {

        boolean isUpdate = employee.getEmployeeId() != null;

        employeeService.saveEmployee(employee);

        String employeeName = employee.getEmployeeName();

        if (isUpdate) {

            adminNotificationService.createNotification(
                    "Employee Updated",
                    employeeName + " employee details were updated successfully.",
                    "EMPLOYEE",
                    employee.getEmployeeId(),
                    "/employees/profile/" + employee.getEmployeeId()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Employee Updated Successfully");

        } else {

            adminNotificationService.createNotification(
                    "New Employee Added",
                    employeeName + " was added to the organization.",
                    "EMPLOYEE",
                    employee.getEmployeeId(),
                    "/employees/profile/" + employee.getEmployeeId()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Employee Added Successfully");
        }

        return "redirect:/employees";
    }

    @GetMapping("/edit/{id}")
    public String editEmployee(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "employee",
                employeeService.getEmployeeById(id));

        return "employees/employee-form";
    }
    
    


    
    @GetMapping("/delete/{id}")
    public String deleteEmployee(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        try {

            Employee employee = employeeService.getEmployeeById(id);

            String employeeName = employee != null
                    ? employee.getEmployeeName()
                    : "Employee";

            employeeService.deleteEmployeeById(id);

            adminNotificationService.createNotification(
                    "Employee Deleted",
                    employeeName + " was removed from the system.",
                    "EMPLOYEE",
                    id,
                    "/employees"
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Employee deleted successfully!");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Error deleting employee: " + e.getMessage());
        }

        return "redirect:/employees";
    }
    
    @GetMapping("/employees")
    public String listEmployees(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "department", required = false) String department,
            Model model) {

        List<Employee> employeeList = employeeService.getAllEmployees(keyword, department);

        model.addAttribute("employees", employeeList);

        long activeEmployees = employeeList.stream()
                .filter(emp -> "ACTIVE".equalsIgnoreCase(emp.getStatus()))
                .count();

        model.addAttribute("activeEmployees", activeEmployees);

        model.addAttribute("selectedKeyword", keyword);
        model.addAttribute("selectedDept", department);

        return "employees/employee-list";
    }
    
    @GetMapping("/deactivate/{id}")
    public String deactivateEmployee(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Employee employee = employeeService.getEmployeeById(id);

        employeeService.changeStatus(id, "INACTIVE");

        String employeeName = employee != null
                ? employee.getEmployeeName()
                : "Employee";

        adminNotificationService.createNotification(
                "Employee Deactivated",
                employeeName + " was deactivated.",
                "EMPLOYEE",
                id,
                "/employees/profile/" + id
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Employee Deactivated Successfully");

        return "redirect:/employees";
    }
    
    @GetMapping("/activate/{id}")
    public String activateEmployee(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Employee employee = employeeService.getEmployeeById(id);

        employeeService.changeStatus(id, "ACTIVE");

        String employeeName = employee != null
                ? employee.getEmployeeName()
                : "Employee";

        adminNotificationService.createNotification(
                "Employee Reactivated",
                employeeName + " was reactivated successfully.",
                "EMPLOYEE",
                id,
                "/employees/profile/" + id
        );

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Employee Reactivated Successfully");

        return "redirect:/employees";
    }
    
 // Remove the extra "/employees" from this string mapping
    @GetMapping("/profile/{id}") 
    public String viewProfile(@PathVariable("id") Long id, Model model) {
        Employee employee = employeeService.getEmployeeProfileById(id);
        model.addAttribute("employee", employee);
        
        System.out.println("--> Controller method successfully hit!");
        
        // This points to src/main/resources/Templates/employee-profile.html
        return "employees/employee-profile"; 
    }
}