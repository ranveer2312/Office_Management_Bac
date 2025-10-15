package com.example.storemanagementbackend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType; // Import FetchType

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String employeeId;

    @Column(nullable = false)
    private String employeeName;

    @Column(unique = true, nullable = false)
    private String email;

    // --- Organizational Details ---
    @Column(nullable = true)
    private String position;

    @Column(nullable = true)
    private String department;

    @Column(nullable = true)
    private String designation; // Restored Designation field

    @Column(nullable = true)
    private LocalDate joiningDate;

    @Column(nullable = true)
    private String location; // Restored Location field

    // --- NEW: PAYSLIP BASE SALARY (Gross Monthly Salary) ---
    // Required for payslip calculation logic (50% Basic, 40% HRA)
    @Column(name = "gross_monthly_salary", nullable = false)
    private double grossMonthlySalary;

    // --- NEW: PAN Number (Often stored on Employee entity) ---
    @Column(name = "pan", unique = true, nullable = true)
    private String pan; 

    // --- Relationship to BankDetail (Inverse Side) ---
    // CRITICAL FIX: Changed FetchType to EAGER to ensure bank details are loaded
    // whenever the Employee entity is fetched for payslip generation.
    @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.EAGER) 
    @JsonIgnore
    private BankDetail bankDetail;

    // --- General Employee Fields ---
    @Column(nullable = true)
    private String phoneNumber;

    @Column(nullable = true)
    private LocalDate dateOfBirth; // Restored Date of Birth field

    @Column(nullable = true)
    private String bloodGroup;

    @Column(nullable = true)
    private String profilePhotoUrl;

    @Column(nullable = true)
    private String profilePhotoPublicId;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String currentAddress;

    @Column(columnDefinition = "TEXT", nullable = true)
    private String permanentAddress;

    @Column(nullable = true)
    private String password;

    @Column(nullable = true)
    private LocalDate relievingDate;

    @Column(nullable = true)
    private String status;
}
