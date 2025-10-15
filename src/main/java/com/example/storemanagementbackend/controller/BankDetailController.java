package com.example.storemanagementbackend.controller;

import com.example.storemanagementbackend.dto.BankDetailRequestDTO;
import com.example.storemanagementbackend.model.BankDetail;
import com.example.storemanagementbackend.service.BankDetailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bankdetails")
public class BankDetailController {

    @Autowired
    private BankDetailService bankDetailService;

    @GetMapping
    public ResponseEntity<List<BankDetail>> getAllBankDetails() {
        List<BankDetail> bankDetails = bankDetailService.getAllBankDetails();
        return ResponseEntity.ok(bankDetails);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BankDetail> getBankDetailById(@PathVariable Long id) {
        BankDetail bankDetail = bankDetailService.getBankDetailById(id);
        return bankDetail != null ? ResponseEntity.ok(bankDetail) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<BankDetail> createBankDetail(@Valid @RequestBody BankDetailRequestDTO dto) {
        BankDetail createdBankDetail = bankDetailService.createBankDetail(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBankDetail);
    }

    @PutMapping("/{id}")
    // ⭐️ FIX: Change @RequestBody to accept DTO for easier frontend data submission
    public ResponseEntity<BankDetail> updateBankDetail(@PathVariable Long id,
            @Valid @RequestBody BankDetailRequestDTO dto) { 
        BankDetail updatedBankDetail = bankDetailService.updateBankDetail(id, dto);
        return updatedBankDetail != null ? ResponseEntity.ok(updatedBankDetail) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBankDetail(@PathVariable Long id) {
        bankDetailService.deleteBankDetail(id);
        return ResponseEntity.noContent().build();
    }
}