package com.example.storemanagementbackend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeePayrollDTO {
    // Basic Employee Info
    private Long id;
    private String employeeName;
    private String employeeId;
    private String email;
    private String position;
    private String department;

    // Bank/Statutory Details (from BankDetail entity)
    private String bankName;
    private String pfNumber;
    private String uan;
    private String accountNo;

    // Payroll Status Info (from Payroll records)
    private String lastPayslipMonth;
    private String lastPayslipStatus; 
    private Integer effectiveWorkDays;
}