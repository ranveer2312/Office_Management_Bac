package com.example.storemanagementbackend.service;

import com.example.storemanagementbackend.dto.PayslipData;
import java.time.LocalDate;

public interface PayrollService {
    /**
     * Generates a new payslip for a given employee and period.
     * This method should calculate earnings, deductions, and net pay based on
     * employee data,
     * attendance, and salary information. It should also persist the generated
     * payslip securely.
     *
     * @param employeeId The ID of the employee.
     * @param month      The month for the payslip (1-12).
     * @param year       The year for the payslip.
     * @return A PayslipDTO object containing the payslip data.
     */
    PayslipData generatePayslip(Long employeeId, int month, int year);

    /**
     * Retrieves an existing payslip for a specific employee and period.
     * This method should fetch the stored payslip data, decrypt it if necessary,
     * and return it as a DTO.
     *
     * @param employeeId The ID of the employee.
     * @param month      The month of the payslip (1-12).
     * @param year       The year of the payslip.
     * @return A PayslipDTO object containing the payslip data.
     */
    PayslipData getPayslipForEmployee(Long employeeId, int month, int year);
}