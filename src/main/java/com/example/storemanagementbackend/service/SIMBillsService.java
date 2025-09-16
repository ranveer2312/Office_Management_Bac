package com.example.storemanagementbackend.service;

import com.example.storemanagementbackend.dto.SIMBillsDTO;
import java.util.List;

public interface SIMBillsService {
    SIMBillsDTO createSIMBill(SIMBillsDTO dto);

    List<SIMBillsDTO> getAllSIMBills();

    SIMBillsDTO updateSIMBill(Long id, SIMBillsDTO dto);

    void deleteSIMBill(Long id);
}