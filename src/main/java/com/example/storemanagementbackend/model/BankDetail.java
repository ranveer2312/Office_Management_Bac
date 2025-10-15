package com.example.storemanagementbackend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "employee_bank_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BankDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ⭐️ CRUCIAL FIX: Add CascadeType.REMOVE to instruct Hibernate to handle
    // removal logic, which often includes deleting the foreign key reference
    // before attempting to delete the main entity, or converting the deletion
    // into a database-level action if ddl-auto is set to update/create.
    @OneToOne(cascade = CascadeType.REMOVE) // <--- ADDED CASCADE TYPE
    @JoinColumn(name = "employee_fk_id", nullable = false, unique = true)
    @JsonIgnore
    private Employee employee;

    @Column(name = "employee_id", nullable = false) 
    private String employeeId; 

    @Column(name = "employee_name", nullable = false)
    private String employeeName; 
    // -----------------------------------------------------------------

    // ... rest of the fields ...
    
    @Column(nullable = true)
    private String bankName;

    @Column(name = "account_number", nullable = true)
    private String accountNumber; 
    // ... rest of the Bank/Statutory fields ...
    @Column(name = "account_holder_name", nullable = true)
    private String accountHolderName; 

    @Column(name = "bank_branch", nullable = true)
    private String bankBranch;

    @Column(name = "ifsc_code", nullable = true)
    private String ifscCode;
    
    @Column(unique = true, nullable = true)
    private String pfNumber;

    @Column(unique = true, nullable = true)
    private String uan;
    
    @Column(name = "pan_number_detail", unique = true, nullable = true) 
    private String pan; 
}