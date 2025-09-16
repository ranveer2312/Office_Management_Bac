package com.example.storemanagementbackend.service.impl;

import com.example.storemanagementbackend.dto.SalariesDTO;
import com.example.storemanagementbackend.model.Salaries;
import com.example.storemanagementbackend.repository.SalariesRepository;
import com.example.storemanagementbackend.service.SalariesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class SalariesServiceImpl implements SalariesService {

    private final SalariesRepository salariesRepository;

    @Autowired
    public SalariesServiceImpl(SalariesRepository salariesRepository) {
        this.salariesRepository = salariesRepository;
    }

    @Override
    public SalariesDTO createSalary(SalariesDTO dto) {
        Salaries salary = new Salaries();
        salary.setEmpName(dto.getEmpName());
        salary.setEmpId(dto.getEmpId());
        salary.setReimbursement(dto.getReimbursement());
        salary.setAmount(dto.getAmount());
        salary.setDate(dto.getDate());
        salary.setRemarks(dto.getRemarks());
        salary.setDocumentPath(dto.getDocumentPath());
        return convertToDTO(salariesRepository.save(salary));
    }

    @Override
    public SalariesDTO getSalaryById(Long id) {
        Salaries salary = salariesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary not found with ID: " + id));
        return convertToDTO(salary);
    }

    @Override
    public Page<SalariesDTO> getAllSalaries(Pageable pageable) {
        Page<Salaries> salariesPage = salariesRepository.findAll(pageable);
        return salariesPage.map(this::convertToDTO);
    }

    @Override
    public SalariesDTO updateSalary(Long id, SalariesDTO dto) {
        Salaries salary = salariesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary not found with ID: " + id));
        salary.setEmpName(dto.getEmpName());
        salary.setEmpId(dto.getEmpId());
        salary.setReimbursement(dto.getReimbursement());
        salary.setAmount(dto.getAmount());
        salary.setDate(dto.getDate());
        salary.setRemarks(dto.getRemarks());
        salary.setDocumentPath(dto.getDocumentPath());
        return convertToDTO(salariesRepository.save(salary));
    }

    @Override
    public void deleteSalary(Long id) {
        salariesRepository.deleteById(id);
    }

    private SalariesDTO convertToDTO(Salaries salary) {
        SalariesDTO dto = new SalariesDTO();
        dto.setId(salary.getId());
        dto.setEmpName(salary.getEmpName());
        dto.setEmpId(salary.getEmpId());
        dto.setReimbursement(salary.getReimbursement());
        dto.setAmount(salary.getAmount());
        dto.setDate(salary.getDate());
        dto.setRemarks(salary.getRemarks());
        dto.setDocumentPath(salary.getDocumentPath());
        return dto;
    }
}