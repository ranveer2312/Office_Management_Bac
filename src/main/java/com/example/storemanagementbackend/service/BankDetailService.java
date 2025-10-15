package com.example.storemanagementbackend.service;

import com.example.storemanagementbackend.dto.BankDetailRequestDTO;
import com.example.storemanagementbackend.model.BankDetail;
import java.util.List;

public interface BankDetailService { 

    List<BankDetail> getAllBankDetails();

    BankDetail getBankDetailById(Long id);

    BankDetail createBankDetail(BankDetailRequestDTO dto);

    // ⭐️ FIX: Change parameter type to DTO
    BankDetail updateBankDetail(Long id, BankDetailRequestDTO dto); 

    void deleteBankDetail(Long id);
}