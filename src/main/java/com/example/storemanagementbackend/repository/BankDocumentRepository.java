package com.example.storemanagementbackend.repository;

import com.example.storemanagementbackend.model.BankDetail;
import com.example.storemanagementbackend.model.Employee; // Import Employee
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // Import Optional

@Repository
public interface BankDocumentRepository extends JpaRepository<BankDetail, Long> {
    // New method: Find BankDetail by Employee (used to enforce one-to-one constraint)
    Optional<BankDetail> findByEmployee(Employee employee);
}