package com.example.storemanagementbackend.dto;

import java.time.LocalDate;
import java.util.List;

// Main DTO used for the detailed payslip view
public class PayslipData {

    // Nested classes for structured data
    public static class Company {
        private String name;
        private String address;
        private String email;
        private String phone;

        // Standard Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAddress() {
            return address;
        }

        // CORRECTED: Removed the duplicate setAddress method
        public void setAddress(String address) {
            this.address = address;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }
    }

    public static class Employee {
        private String name;
        private String id; // Employee business ID (String)
        private String department;
        private String designation;

        // CRITICAL FIX: Change type to String, matching the frontend's requirement for
        // a formatted date.
        // The service layer must format the LocalDate before assignment.
        private String joiningDate;

        private String location;
        
        // --- EXISTING BANK/STATUTORY DETAILS ---
        private String bank; // Bank Name
        private String accountNo; // Bank Account Number
        private String pf; // PF Number
        private String uan;
        private String pan; // PAN Number
        
        // --- NEW FIELDS ADDED HERE ---
        private String bankHolderName; // New field for Bank Holder Name
        private String bankBranch;     // New field for Bank Branch
        private String ifscCode;       // New field for IFSC Code
        // --- END NEW FIELDS ---
        
        private int workDays;
        private Integer lop; // Loss of Pay days

        // Standard Getters and Setters
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public String getDesignation() {
            return designation;
        }

        public void setDesignation(String designation) {
            this.designation = designation;
        }

        public String getJoiningDate() {
            return joiningDate;
        }

        public void setJoiningDate(String joiningDate) {
            this.joiningDate = joiningDate;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String getBank() {
            return bank;
        }

        public void setBank(String bank) {
            this.bank = bank;
        }
        
        public String getAccountNo() {
            return accountNo;
        }

        public void setAccountNo(String accountNo) {
            this.accountNo = accountNo;
        }

        public String getPf() {
            return pf;
        }

        public void setPf(String pf) {
            this.pf = pf;
        }

        public String getUan() {
            return uan;
        }

        public void setUan(String uan) {
            this.uan = uan;
        }
        
        public String getPan() {
            return pan;
        }

        public void setPan(String pan) {
            this.pan = pan;
        }
        
        // --- New Getters and Setters for Bank Details ---
        public String getBankHolderName() {
            return bankHolderName;
        }

        public void setBankHolderName(String bankHolderName) {
            this.bankHolderName = bankHolderName;
        }

        public String getBankBranch() {
            return bankBranch;
        }

        public void setBankBranch(String bankBranch) {
            this.bankBranch = bankBranch;
        }

        public String getIfscCode() {
            return ifscCode;
        }

        public void setIfscCode(String ifscCode) {
            this.ifscCode = ifscCode;
        }
        // --- End New Getters and Setters ---

        public int getWorkDays() {
            return workDays;
        }

        public void setWorkDays(int workDays) {
            this.workDays = workDays;
        }

        public Integer getLop() {
            return lop;
        }

        public void setLop(Integer lop) {
            this.lop = lop;
        }
    }

    public static class PayItem {
        private String label;
        private double amount;
        
        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }
    }

    private Company company;
    private String month;
    private Employee employee;
    private List<PayItem> earnings;
    private List<PayItem> deductions;
    private String printDate;

    // --- FIELDS FOR TOTALS ---
    private double totalEarnings;
    private double totalDeductions;
    private double netPay;
    // --- END FIELDS FOR TOTALS ---

    // Main getters and setters for the DTO
    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public List<PayItem> getEarnings() {
        return earnings;
    }

    public void setEarnings(List<PayItem> earnings) {
        this.earnings = earnings;
    }

    public List<PayItem> getDeductions() {
        return deductions;
    }

    public void setDeductions(List<PayItem> deductions) {
        this.deductions = deductions;
    }

    public String getPrintDate() {
        return printDate;
    }

    public void setPrintDate(String printDate) {
        this.printDate = printDate;
    }

    // --- Getters and Setters for Totals ---
    public double getTotalEarnings() {
        return totalEarnings;
    }

    public void setTotalEarnings(double totalEarnings) {
        this.totalEarnings = totalEarnings;
    }

    public double getTotalDeductions() {
        return totalDeductions;
    }

    public void setTotalDeductions(double totalDeductions) {
        this.totalDeductions = totalDeductions;
    }

    public double getNetPay() {
        return netPay;
    }

    public void setNetPay(double netPay) {
        this.netPay = netPay;
    }
    // --- End Getters and Setters for Totals ---
}