package com.example.storemanagementbackend.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.storemanagementbackend.dto.PayslipData;
import com.example.storemanagementbackend.dto.PayslipData.PayItem;
import com.example.storemanagementbackend.dto.PayslipMetadata;
import com.example.storemanagementbackend.exception.EmployeeNotFoundException;
import com.example.storemanagementbackend.model.BankDetail;
import com.example.storemanagementbackend.model.Employee;
import com.example.storemanagementbackend.model.Payroll;
import com.example.storemanagementbackend.repository.EmployeeRepository;
import com.example.storemanagementbackend.repository.PayrollRepository;
import com.example.storemanagementbackend.service.PdfGenerationService;
import com.example.storemanagementbackend.service.PayslipGenerationService;
// import com.example.storemanagementbackend.service.EmailService; // Removed unused import

@Service
public class PayslipGenerationServiceImpl implements PayslipGenerationService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private PdfGenerationService pdfGenerationService;

    // EmailService is commented out/removed in your provided logic, so we remove
    // the
    // injection and import for cleanup.
    // @Autowired
    // private EmailService emailService;

    @Autowired
    private CloudinaryService cloudinaryService; // Assuming this service exists and handles file uploads

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    // Suppressing unchecked warning here since the List.of is safe for PayItem
    @SuppressWarnings("unchecked")
    private PayslipData.PayItem createPayItem(String label, double amount) {
        PayslipData.PayItem item = new PayslipData.PayItem();
        item.setLabel(label);
        item.setAmount(amount);
        return item;
    }

    // Helper method to safely get Gross Monthly Salary (GMS)
    private double getEmployeeGMS(Employee employeeEntity) {
        try {
            double salary = employeeEntity.getGrossMonthlySalary();
            if (salary > 0) {
                return salary;
            }
        } catch (Exception e) {
             System.err.println("Warning: GrossMonthlySalary retrieval failed for employee " + employeeEntity.getEmployeeId() + ". Using default.");
        }
        return 17000.0; // Default GMS if DB fetch fails
    }

    // --------------------------------------------------------
    // CHECK EMPLOYEE EXISTS
    // --------------------------------------------------------
    @Override
    public boolean checkEmployeeExists(String employeeId) {
        return employeeRepository.findByEmployeeId(employeeId).isPresent();
    }

    // --------------------------------------------------------
    // GET PAYSLIP METADATA LIST
    // --------------------------------------------------------
    @Override
    public List<PayslipMetadata> getPayslipMetadataList(String employeeId) {
        if (!checkEmployeeExists(employeeId)) {
            throw new EmployeeNotFoundException("Employee not found for ID: " + employeeId);
        }

        List<Payroll> payrolls = payrollRepository.findByEmployeeEmployeeId(employeeId);

        return payrolls.stream()
                .map(payroll -> {
                    PayslipMetadata metadata = new PayslipMetadata();
                    metadata.setYear(payroll.getPayslipYear());
                    metadata.setMonth(payroll.getPayslipMonth());
                    metadata.setMonthName(Month.of(payroll.getPayslipMonth()).toString());
                    metadata.setNetPay(payroll.getNetPay());
                    metadata.setPayslipUrl(payroll.getPayslipCloudinaryUrl());
                    return metadata;
                })
                .collect(Collectors.toList());
    }

    // --------------------------------------------------------
    // CORE LOGIC: GENERATE DTO (FETCHES FROM DB IF ARCHIVED)
    // --------------------------------------------------------
    @Override
    public PayslipData generatePayslipData(String employeeId, int year, int month) {
        Employee employeeEntity = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found for ID: " + employeeId));

        // Get the Bank/Statutory Details entity (BankDetail should be EAGER fetched from Employee)
        BankDetail bankDetails = employeeEntity.getBankDetail();
        String na = "N/A";

        PayslipData payslip = new PayslipData();
        PayslipData.Employee employee = new PayslipData.Employee();

        // --- 1. Mapping Employee Entity to DTO ---

        // Basic Info & Organization Details (All pulled from Employee entity)
        employee.setName(employeeEntity.getEmployeeName() != null ? employeeEntity.getEmployeeName() : na);
        employee.setId(employeeEntity.getEmployeeId()); // Employee No.
        employee.setDepartment(employeeEntity.getDepartment() != null ? employeeEntity.getDepartment() : na);
        employee.setDesignation(employeeEntity.getDesignation() != null ? employeeEntity.getDesignation() : na);
        
        // **START OF CHANGE: Set Location with default "Bangalore"**
        String employeeLocation = employeeEntity.getLocation() != null ? employeeEntity.getLocation() : na;
        if (employeeLocation.equalsIgnoreCase(na)) {
            employeeLocation = "Bangalore";
        }
        employee.setLocation(employeeLocation);
        // **END OF CHANGE**

        // Joining Date (FIXED FORMATTING)
        if (employeeEntity.getJoiningDate() != null) {
            employee.setJoiningDate(employeeEntity.getJoiningDate().format(DATE_FORMATTER));
        } else {
            employee.setJoiningDate(na);
        }

        // 2. Statutory/Bank Details
        if (bankDetails != null) {
            // These getters should now work reliably due to EAGER fetch and correct model
            employee.setBank(bankDetails.getBankName() != null ? bankDetails.getBankName() : na);
            employee.setAccountNo(bankDetails.getAccountNumber() != null ? bankDetails.getAccountNumber() : na);
            employee.setBankHolderName(bankDetails.getAccountHolderName() != null ? bankDetails.getAccountHolderName() : na);
            employee.setBankBranch(bankDetails.getBankBranch() != null ? bankDetails.getBankBranch() : na);
            employee.setIfscCode(bankDetails.getIfscCode() != null ? bankDetails.getIfscCode() : na);
            employee.setPf(bankDetails.getPfNumber() != null ? bankDetails.getPfNumber() : na);
            employee.setUan(bankDetails.getUan() != null ? bankDetails.getUan() : na);
            employee.setPan(bankDetails.getPan() != null ? bankDetails.getPan() : na);
        } else {
            // Set all bank/statutory fields to N/A if the BankDetail entity is null
            employee.setBank(na);
            employee.setAccountNo(na);
            employee.setBankHolderName(na);
            employee.setBankBranch(na);
            employee.setIfscCode(na);
            employee.setPf(na);
            employee.setUan(na);
            employee.setPan(na);
        }

        // 4. Calculated Work Days (MOCK LOP)
        double effectiveWorkDays = 26;
        employee.setWorkDays((int) Math.round(effectiveWorkDays));
        employee.setLop(0);

        payslip.setEmployee(employee);

        // --- Pay Data (CALCULATIONS OR FETCH FROM ARCHIVE) ---
        PayslipData.Company company = new PayslipData.Company();
        company.setName("Tiranga Aerospace");
        
        // Set the company address here
        company.setAddress("2nd floor Hillside Meadows Layout, Adityanagar, Vidyaranyapura, Bengaluru - 560097");
        
        payslip.setCompany(company);

        double grossMonthlySalary;
        double basicSalary;
        double hra;
        double specialAllowance;
        double pfDeduction;
        double professionalTax;

        Optional<Payroll> existingPayrollRecord = payrollRepository.findByEmployeeAndPayslipMonthAndPayslipYear(
            employeeEntity, month, year); // Define variable here

        if (existingPayrollRecord.isPresent()) {
             // Case 1: Data already archived (Download/View use case)
             Payroll payrollRecord = existingPayrollRecord.get();

             // Fetch components from ARCHIVED RECORD
             grossMonthlySalary = payrollRecord.getGrossPay();
             basicSalary = payrollRecord.getBasicSalary();
             hra = payrollRecord.getHra();
             specialAllowance = payrollRecord.getSpecialAllowance();
             pfDeduction = payrollRecord.getPfDeduction();
             professionalTax = payrollRecord.getProfessionalTax();

             // Update DTO totals from archived record
             payslip.setTotalEarnings(payrollRecord.getGrossPay());
             payslip.setTotalDeductions(payrollRecord.getTotalDeductions());
             payslip.setNetPay(payrollRecord.getNetPay());

        } else {
             // Case 2: No archive yet (Generation/Archive use case - Calculates fresh data)

             // **Fetch Gross Monthly Salary from Employee Entity**
             grossMonthlySalary = getEmployeeGMS(employeeEntity);

             // Rule 1: Basic Salary = 50% of Gross Monthly Salary
             basicSalary = grossMonthlySalary * 0.50;

             // Rule 2: HRA = 40% of Basic Salary
             hra = basicSalary * 0.50;

             // Rule 3: Special Allowance = Remaining amount
             specialAllowance = grossMonthlySalary - basicSalary - hra;

             // Deductions
             // PF (Assuming 0% of Basic, standard practice)
             pfDeduction = basicSalary * 0;

             // Professional Tax (PT) Calculation
             professionalTax = 0.0;
             // Rule: Deduct 200 if Total Earnings (Gross) is >= 25000.0 (Using 25000.0 as the common threshold)
             if (grossMonthlySalary >= 25000.0) {
                 professionalTax = 200.0;
             }

             // Calculate Totals for the DTO
             double totalEarnings = basicSalary + hra + specialAllowance;
             double totalDeductions = pfDeduction + professionalTax;
             double netPay = totalEarnings - totalDeductions;

             payslip.setTotalEarnings(totalEarnings);
             payslip.setTotalDeductions(totalDeductions);
             payslip.setNetPay(netPay);
        }

        // Populate Earnings and Deductions Lists using the calculated/archived figures
        @SuppressWarnings("unchecked")
        List<PayItem> earnings = new ArrayList(Arrays.asList(
            createPayItem("Basic Salary", basicSalary),
            createPayItem("HRA", hra),
            createPayItem("Special Allowance", specialAllowance)
        ));

        @SuppressWarnings("unchecked")
        List<PayItem> deductions = new ArrayList(List.of(
            createPayItem("PF", pfDeduction),
            createPayItem("Professional Tax", professionalTax)
        ));

        payslip.setEarnings(earnings);
        payslip.setDeductions(deductions);

        // Finalize Dates
        payslip.setMonth(LocalDate.of(year, month, 1).format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        payslip.setPrintDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy, hh:mm:ss a")));

        return payslip;
    }

    // --------------------------------------------------------
    // INDIVIDUAL GENERATION AND ARCHIVING (UPDATED FOR DB FIRST)
    // --------------------------------------------------------
    @Override
    public void generateAndArchivePayslip(String employeeId, int year, int month) {
        // 1. Generate DTO, which calculates the figures (since no archive exists yet)
        PayslipData data = generatePayslipData(employeeId, year, month);

        // 2. Recalculate totals from the DTO to ensure consistency
        double totalEarnings = data.getTotalEarnings();
        double totalDeductions = data.getTotalDeductions();
        double netPay = data.getNetPay();

        Employee employeeEntity = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found for ID: " + employeeId));

        Optional<Payroll> existingPayrollRecord = payrollRepository.findByEmployeeAndPayslipMonthAndPayslipYear(
                employeeEntity, month, year);

        Payroll payrollRecord = existingPayrollRecord.orElseGet(Payroll::new);

        // 3. Update Payroll Record with DETAILED PAY DATA before saving (DB-FIRST)
        payrollRecord.setEmployee(employeeEntity);
        payrollRecord.setPayslipMonth(month);
        payrollRecord.setPayslipYear(year);

        // Map detailed salary components from DTO back to Payroll entity
        payrollRecord.setBasicSalary(data.getEarnings().stream().filter(i -> i.getLabel().equals("Basic Salary")).findFirst().get().getAmount());
        payrollRecord.setHra(data.getEarnings().stream().filter(i -> i.getLabel().equals("HRA")).findFirst().get().getAmount());
        payrollRecord.setSpecialAllowance(data.getEarnings().stream().filter(i -> i.getLabel().equals("Special Allowance")).findFirst().get().getAmount());
        payrollRecord.setPfDeduction(data.getDeductions().stream().filter(i -> i.getLabel().equals("PF")).findFirst().get().getAmount());
        payrollRecord.setProfessionalTax(data.getDeductions().stream().filter(i -> i.getLabel().equals("Professional Tax")).findFirst().get().getAmount());

        // Map totals and metadata
        payrollRecord.setGrossPay(totalEarnings);
        payrollRecord.setTotalDeductions(totalDeductions);
        payrollRecord.setNetPay(netPay);
        payrollRecord.setEffectiveWorkDays(data.getEmployee().getWorkDays());
        payrollRecord.setLopDays(data.getEmployee().getLop());

        // 4. Save the Payroll Record (Archives the data in the DB)
        // This ensures the numbers are stored and locked down before the PDF is created.
        payrollRepository.save(payrollRecord);

        // 5. Generate PDF and upload
        byte[] pdfBytes = pdfGenerationService.generatePayslipPdf(data);
        String publicId = String.format("%s/%d-%d", employeeId, month, year);
        String payslipUrl = cloudinaryService.uploadPdf(pdfBytes, publicId);

        // 6. Update the Payroll Record with the Cloudinary URL and timestamp
        payrollRecord.setPayslipCloudinaryUrl(payslipUrl);
        payrollRecord.setGeneratedAt(LocalDateTime.now());

        payrollRepository.save(payrollRecord);
    }

    // --------------------------------------------------------
    // BULK GENERATION AND ARCHIVING (EMAIL REMOVED)
    // --------------------------------------------------------
    @Override
    public void generateAndArchiveAllPayslips(int year, int month) {
        List<Employee> employees = employeeRepository.findAll();

        for (Employee employee : employees) {
            try {
                // Call the new archiving-only method
                generateAndArchivePayslip(employee.getEmployeeId(), year, month);
            } catch (Exception e) {
                // Better to use a logging framework (e.g., SLF4J/Logback) instead of System.err
                // But for now, keeping System.err as per previous logs
                System.err.println(
                        "Failed to generate/archive payslip for employee " + employee.getEmployeeId() + ": "
                                + e.getMessage());
            }
        }
    }
}