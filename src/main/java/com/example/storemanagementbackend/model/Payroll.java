package com.example.storemanagementbackend.model;

import java.time.LocalDate;
import java.time.LocalDateTime; // Added for generatedAt timestamp
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "payrolls")
@Data
public class Payroll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Employee Association ---
    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    // --- Payslip Period Details ---
    @Column(nullable = false)
    private int payslipMonth; // Stores the month number (e.g., 1 for January)

    @Column(nullable = false)
    private int payslipYear; // Stores the year (e.g., 2024)

    // --- Attendance Details (From Payslip Docs) ---
    private int effectiveWorkDays;
    private int lopDays; // Renamed from 'LOP' for clarity in the model

    // --- Earnings Components (From Payslip Docs & Logic) ---
    @Column(nullable = false)
    private double basicSalary;
    
    @Column(nullable = false)
    private double hra; // House Rent Allowance
    
    @Column(nullable = false)
    private double specialAllowance;
    
    // Note: grossPay is often the sum of the above earnings, but kept for clarity
    private double grossPay; 

    // --- Deduction Components (From Payslip Docs & Logic) ---
    private double pfDeduction; // Provident Fund
    private double professionalTax; // Professional Tax Deduction

    private double totalDeductions;
    private double netPay; // Gross Pay - Total Deductions

    // --- Payment Date and Archive Details ---
    private LocalDate payDate;
    
    // 1. Storage Location: Stores the URL of the generated PDF
    @Column(nullable = true) 
    private String payslipCloudinaryUrl; 

    // 2. Audit/Generation Timestamp
    @Column(columnDefinition = "DATETIME")
    private LocalDateTime generatedAt;

    // 3. Raw Data: Use if you need to store the detailed breakdown JSON
    @Column(columnDefinition = "TEXT")
    private String payslipDataJson;
}