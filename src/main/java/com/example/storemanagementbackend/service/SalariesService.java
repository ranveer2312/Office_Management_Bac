package com.example.storemanagementbackend.service;

import com.example.storemanagementbackend.dto.SalariesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SalariesService {
    SalariesDTO createSalary(SalariesDTO dto);

    Page<SalariesDTO> getAllSalaries(Pageable pageable);

    SalariesDTO getSalaryById(Long id); // Add this method

    SalariesDTO updateSalary(Long id, SalariesDTO dto);

    void deleteSalary(Long id);
}