package com.example.storemanagementbackend.service.impl;

import com.example.storemanagementbackend.dto.BankDetailRequestDTO;
import com.example.storemanagementbackend.model.BankDetail;
import com.example.storemanagementbackend.model.Employee;
import com.example.storemanagementbackend.repository.BankDocumentRepository;
import com.example.storemanagementbackend.repository.EmployeeRepository;
import com.example.storemanagementbackend.service.BankDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional; // ⭐ ADDED IMPORT

import java.util.List;
import java.util.NoSuchElementException; 

@Service
public class BankDetailServiceImpl implements BankDetailService { 

    @Autowired
    private BankDocumentRepository bankDocumentRepository; 

    @Autowired
    private EmployeeRepository employeeRepository;

    // Helper method for finding Employee
    private Employee findEmployeeById(String employeeId) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID is mandatory");
        }
        // Assuming findByEmployeeId returns Optional<Employee>
        return employeeRepository.findByEmployeeId(employeeId) 
                .orElseThrow(() -> new NoSuchElementException("Employee not found for ID: " + employeeId));
    }

    @Override
    public List<BankDetail> getAllBankDetails() {
        return bankDocumentRepository.findAll();
    }

    @Override
    public BankDetail getBankDetailById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return bankDocumentRepository.findById(id).orElse(null);
    }

    @Override
    @Transactional // Good practice for write operations
    public BankDetail createBankDetail(BankDetailRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Bank detail data is required");
        }

        // 1. Fetch Employee to establish relationship
        Employee employee = findEmployeeById(dto.getEmployeeId());

        // 2. Check if bank details already exist for this employee
        if (bankDocumentRepository.findByEmployee(employee).isPresent()) {
            throw new IllegalStateException("Bank details already exist for employee ID: " + dto.getEmployeeId());
        }

        BankDetail bankDetail = new BankDetail();
        
        // FIX: Map the mandatory, redundant columns
        bankDetail.setEmployeeId(dto.getEmployeeId());
        bankDetail.setEmployeeName(dto.getEmployeeName());
        
        // Map Bank Details
        bankDetail.setBankName(dto.getBankName());
        bankDetail.setAccountNumber(dto.getAccountNumber()); 
        bankDetail.setAccountHolderName(dto.getAccountHolderName()); 
        bankDetail.setBankBranch(dto.getBankBranch()); 
        bankDetail.setIfscCode(dto.getIfscCode()); 
        bankDetail.setPfNumber(dto.getPfNumber());
        bankDetail.setUan(dto.getUan());
        bankDetail.setPan(dto.getPan());
        
        // Set Employee relationship
        bankDetail.setEmployee(employee);

        return bankDocumentRepository.save(bankDetail);
    }

    @Override
    @Transactional // Good practice for write operations
    public BankDetail updateBankDetail(Long id, BankDetailRequestDTO dto) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (dto == null) {
            throw new IllegalArgumentException("Bank detail data is required");
        }

        return bankDocumentRepository.findById(id)
                .map(bankDetail -> {
                    // Update only mutable fields (bank and statutory details) from the DTO
                    bankDetail.setBankName(dto.getBankName());
                    bankDetail.setAccountNumber(dto.getAccountNumber());
                    bankDetail.setAccountHolderName(dto.getAccountHolderName());
                    bankDetail.setBankBranch(dto.getBankBranch());
                    bankDetail.setIfscCode(dto.getIfscCode());
                    bankDetail.setPan(dto.getPan()); 
                    bankDetail.setPfNumber(dto.getPfNumber());
                    bankDetail.setUan(dto.getUan());
                    
                    return bankDocumentRepository.save(bankDetail);
                })
                .orElse(null);
    }

    @Override
    @Transactional // ⭐ CRUCIAL FIX: Ensures the DELETE operation is performed atomically
    public void deleteBankDetail(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        
        // 1. Find the entity first.
        BankDetail bankDetailToDelete = bankDocumentRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Bank detail record not found with ID: " + id));

        try {
            // 2. Delete the loaded entity.
            bankDocumentRepository.delete(bankDetailToDelete);
            
        } catch (DataIntegrityViolationException e) {
            // If the database blocks the deletion due to a foreign key constraint.
            throw new IllegalStateException("Cannot delete bank details due to data integrity constraints. Please check if this record is referenced elsewhere or consult a database administrator.", e);
        }
    }
}