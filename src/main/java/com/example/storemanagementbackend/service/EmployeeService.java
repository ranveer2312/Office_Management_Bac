package com.example.storemanagementbackend.service;

import com.example.storemanagementbackend.model.Employee;
import com.example.storemanagementbackend.dto.EmployeePayrollDTO;
import java.util.List;

public interface EmployeeService {
    // CRUD Methods
    Employee createEmployee(Employee employee);

    Employee updateEmployee(Long id, Employee employee);

    void deleteEmployee(Long id);

    // Retrieval Methods
    Employee getEmployeeById(Long id);

    Employee getEmployeeByEmployeeId(String employeeId);

    List<Employee> getAllEmployees();
    
    // Payroll-related Method
    /** Returns a list of employees with simplified data for the payroll UI. */
    List<EmployeePayrollDTO> getEmployeePayrollDetails(); // Corrected signature: takes no args
    
    // Utility Methods
    Employee updateEmployeeStatus(Long id, String status);

    void deleteEmployeeProfilePhoto(Employee employee);
}