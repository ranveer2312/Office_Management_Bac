package com.example.storemanagementbackend.repository;

import java.util.List; // 👈 Import List
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.storemanagementbackend.model.Employee;
import com.example.storemanagementbackend.model.Payroll;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    // 1. Returns a list of all payroll records for a given employee ID
    List<Payroll> findByEmployeeEmployeeId(String employeeId);

    // 2. Finds a single, specific payslip based on the Employee object, month, and year
    Optional<Payroll> findByEmployeeAndPayslipMonthAndPayslipYear(
            Employee employee,
            int payslipMonth,
            int payslipYear);
}