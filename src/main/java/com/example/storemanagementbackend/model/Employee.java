package com.example.storemanagementbackend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // These three are required, and you are sending them via CSV/Postman
    @Column(unique = true, nullable = false)
    private String employeeId;

    @Column(nullable = false)
    private String employeeName;

    @Column(unique = true, nullable = false)
    private String email;

    // The fields below are now explicitly set to nullable=true or are inherently
    // nullable.

    @Column(nullable = true) // Explicitly allow null
    private String phoneNumber;

    @Column(nullable = true) // Explicitly allow null
    private String bloodGroup;

    @Column(nullable = true) // Explicitly allow null
    private String profilePhotoUrl;

    @Column(nullable = true) // Explicitly allow null
    private String profilePhotoPublicId;

    @Column(columnDefinition = "TEXT", nullable = true) // Explicitly allow null
    private String currentAddress;

    @Column(columnDefinition = "TEXT", nullable = true) // Explicitly allow null
    private String permanentAddress;

    @Column(nullable = true) // Explicitly allow null (if password hashing is done, this can't be null)
    private String password;

    @Column(nullable = true) // Explicitly allow null
    private String position;

    @Column(nullable = true) // **CRITICAL: This often causes silent failures.**
    private String department;

    @Column(nullable = true) // CRITICAL: Allows saving if DOJ is blank in the CSV (sent as null)
    private LocalDate joiningDate;

    @Column(nullable = true)
    private LocalDate relievingDate;

    @Column(nullable = true) // Explicitly allow null
    private String status;
}