package com.example.storemanagementbackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
// import validation annotations if necessary

@Data // Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor
@AllArgsConstructor
public class BankDetailRequestDTO {

    // --- Employee & Statutory Identifiers ---
    private String employeeId;
    private String employeeName;
    private String pfNumber;
    private String uan;
    
    // FIX/CLARIFICATION: PAN is explicitly included on the DTO
    private String pan; 

    // --- Bank Details ---
    private String bankName;
    private String accountNumber;
    private String accountHolderName;
    private String bankBranch;
    private String ifscCode;
}