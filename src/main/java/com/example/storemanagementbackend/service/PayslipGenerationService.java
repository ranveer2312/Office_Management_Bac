package com.example.storemanagementbackend.service;

import com.example.storemanagementbackend.dto.PayslipData;
import com.example.storemanagementbackend.dto.PayslipMetadata;
import java.util.List;

public interface PayslipGenerationService {

    // FIX 1: Updated the core method for detailed payslip data
    PayslipData generatePayslipData(String employeeId, int year, int month);

    // MODIFIED: Changed method name and comment (Archiving only)
    /** Generates, creates PDF, and archives the payslip for a single employee. */
    void generateAndArchivePayslip(String employeeId, int year, int month);

    // MODIFIED: Changed method name and comment (Archiving only)
    /** Generates, creates PDF, and archives payslips for all employees. */
    void generateAndArchiveAllPayslips(int year, int month);

    // REQUIRED ADDITION FOR NEW FRONTEND LIST VIEW:
    /**
     * Retrieves a list of generated payslip metadata (month, year, netPay) for an
     * employee.
     */
    List<PayslipMetadata> getPayslipMetadataList(String employeeId);

    // REQUIRED ADDITION: Method to check employee existence
    /** Checks if an employee with the given String ID exists. */
    boolean checkEmployeeExists(String employeeId);
}