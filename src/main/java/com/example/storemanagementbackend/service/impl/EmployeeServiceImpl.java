package com.example.storemanagementbackend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.storemanagementbackend.model.Employee;
import com.example.storemanagementbackend.repository.EmployeeRepository;
import com.example.storemanagementbackend.service.EmployeeService;
import com.example.storemanagementbackend.dto.EmployeePayrollDTO;
import com.example.storemanagementbackend.model.BankDetail;
import com.example.storemanagementbackend.repository.PayrollRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PayrollRepository payrollRepository; 
    private final Cloudinary cloudinary;

    @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository, PayrollRepository payrollRepository, Cloudinary cloudinary) {
        this.employeeRepository = employeeRepository;
        this.payrollRepository = payrollRepository; 
        this.cloudinary = cloudinary;
    }

    @Override
    @Transactional
    public Employee createEmployee(Employee employee) {
        if (employee.getJoiningDate() == null) {
            employee.setJoiningDate(LocalDate.now());
        }
        if (employee.getStatus() == null || employee.getStatus().isEmpty()) {
            employee.setStatus("Active");
        }
        return employeeRepository.save(employee);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Employee not found with id: " + id));
    }

    @Override
    public Employee getEmployeeByEmployeeId(String employeeId) {
        return employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new NoSuchElementException("Employee not found with employee ID: " + employeeId));
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // ------------------------------------------------------------------------
    // [NEW METHOD] Implementation of EmployeeService.getEmployeePayrollDetails()
    // ------------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true) // Added for performance
    public List<EmployeePayrollDTO> getEmployeePayrollDetails() {
        // Fetch all employees to build the list
        List<Employee> employees = employeeRepository.findAll();

        return employees.stream().map(employee -> {
            EmployeePayrollDTO dto = new EmployeePayrollDTO();

            // 1. Map Basic Employee Details
            dto.setId(employee.getId());
            dto.setEmployeeName(employee.getEmployeeName());
            dto.setEmployeeId(employee.getEmployeeId());
            dto.setEmail(employee.getEmail());
            dto.setPosition(employee.getPosition());
            dto.setDepartment(employee.getDepartment());

            // 2. Map Bank/Statutory Details (Safely handling potential nulls)
            // Assuming employee.getBankDetail() fetches the BankDetail entity
            BankDetail bankDetail = employee.getBankDetail(); 
            String na = "N/A";
            if (bankDetail != null) {
                dto.setBankName(bankDetail.getBankName() != null ? bankDetail.getBankName() : na);
                dto.setPfNumber(bankDetail.getPfNumber() != null ? bankDetail.getPfNumber() : na);
                dto.setUan(bankDetail.getUan() != null ? bankDetail.getUan() : na);
                dto.setAccountNo(bankDetail.getAccountNumber() != null ? bankDetail.getAccountNumber() : na);
            } else {
                dto.setBankName(na);
                dto.setPfNumber(na);
                dto.setUan(na);
                dto.setAccountNo(na);
            }

            // 3. Map Last Payslip Info (Find the latest payroll record)
            // Note: This logic assumes PayrollRepository method exists and works.
            payrollRepository.findByEmployeeEmployeeId(employee.getEmployeeId()).stream()
                .max((p1, p2) -> {
                    // Compare by year first, then by month
                    if (p1.getPayslipYear() != p2.getPayslipYear()) {
                        return Integer.compare(p1.getPayslipYear(), p2.getPayslipYear());
                    }
                    return Integer.compare(p1.getPayslipMonth(), p2.getPayslipMonth());
                })
                .ifPresentOrElse(latestPayroll -> {
                    dto.setLastPayslipMonth(latestPayroll.getPayslipMonth() + "/" + latestPayroll.getPayslipYear());
                    // Status check: if a URL exists, assume generated
                    dto.setLastPayslipStatus(latestPayroll.getPayslipCloudinaryUrl() != null ? "Generated" : "Pending");
                }, () -> {
                    dto.setLastPayslipMonth("N/A");
                    dto.setLastPayslipStatus("Pending");
                });

            // 4. Mock Effective Work Days (Should be replaced with attendance logic)
            dto.setEffectiveWorkDays(22);

            return dto;
        }).collect(Collectors.toList());
    }
    // ------------------------------------------------------------------------

    @Override
    @Transactional
    public Employee updateEmployee(Long id, Employee employeeDetails) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Employee not found with id: " + id));

        // --- Core Employee Fields Update ---
        existingEmployee.setEmployeeName(employeeDetails.getEmployeeName());
        existingEmployee.setEmail(employeeDetails.getEmail());
        existingEmployee.setPhoneNumber(employeeDetails.getPhoneNumber());
        existingEmployee.setBloodGroup(employeeDetails.getBloodGroup());
        existingEmployee.setProfilePhotoUrl(employeeDetails.getProfilePhotoUrl());
        existingEmployee.setProfilePhotoPublicId(employeeDetails.getProfilePhotoPublicId());
        existingEmployee.setCurrentAddress(employeeDetails.getCurrentAddress());
        existingEmployee.setPermanentAddress(employeeDetails.getPermanentAddress());
        
        // **CRITICAL FIXES: Mapping missing Organizational and Payroll fields**
        existingEmployee.setDesignation(employeeDetails.getDesignation()); 
        existingEmployee.setLocation(employeeDetails.getLocation()); 
        existingEmployee.setDateOfBirth(employeeDetails.getDateOfBirth()); 
        existingEmployee.setPosition(employeeDetails.getPosition()); 
        existingEmployee.setGrossMonthlySalary(employeeDetails.getGrossMonthlySalary()); 

        if (employeeDetails.getPassword() != null && !employeeDetails.getPassword().isEmpty()) {
            existingEmployee.setPassword(employeeDetails.getPassword());
        }

        // --- Organizational Details Update ---
        existingEmployee.setDepartment(employeeDetails.getDepartment());
        existingEmployee.setJoiningDate(employeeDetails.getJoiningDate());
        existingEmployee.setRelievingDate(employeeDetails.getRelievingDate());
        existingEmployee.setStatus(employeeDetails.getStatus());

        return employeeRepository.save(existingEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Employee not found with id: " + id));

        // delete photo from Cloudinary if exists
        deleteEmployeeProfilePhoto(employee);

        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Employee updateEmployeeStatus(Long id, String status) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Employee not found with id: " + id));
        employee.setStatus(status);
        return employeeRepository.save(employee);
    }

    @Override
    public void deleteEmployeeProfilePhoto(Employee employee) {
        try {
            if (employee.getProfilePhotoPublicId() != null) {
                cloudinary.uploader().destroy(employee.getProfilePhotoPublicId(), ObjectUtils.emptyMap());
            }
        } catch (Exception e) {
            System.err.println("Failed to delete profile photo from Cloudinary: " + e.getMessage());
        }
    }
}