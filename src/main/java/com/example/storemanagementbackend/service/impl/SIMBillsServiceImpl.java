package com.example.storemanagementbackend.service.impl;

import com.example.storemanagementbackend.dto.SIMBillsDTO;
import com.example.storemanagementbackend.model.SIMBills;
import com.example.storemanagementbackend.repository.SIMBillsRepository;
import com.example.storemanagementbackend.service.SIMBillsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SIMBillsServiceImpl implements SIMBillsService {
    private final SIMBillsRepository simBillsRepository;

    @Autowired
    public SIMBillsServiceImpl(SIMBillsRepository simBillsRepository) {
        this.simBillsRepository = simBillsRepository;
    }

    @Override
    public SIMBillsDTO createSIMBill(SIMBillsDTO dto) {
        SIMBills simBill = new SIMBills();
        simBill.setAccountNo(dto.getAccountNo());
        simBill.setPaymentDate(dto.getPaymentDate());
        simBill.setPaymentMode(dto.getPaymentMode());
        simBill.setMonth(dto.getMonth());
        simBill.setAmount(dto.getPayment());
        simBill.setPayment(dto.getPayment());
        simBill.setRemarks(dto.getRemarks());
        simBill.setDocumentUrl(dto.getDocumentUrl()); // Use the correct DTO field
        simBill.setDate(dto.getDate());
        return convertToDTO(simBillsRepository.save(simBill));
    }

    @Override
    public List<SIMBillsDTO> getAllSIMBills() {
        return simBillsRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SIMBillsDTO updateSIMBill(Long id, SIMBillsDTO dto) {
        SIMBills simBill = simBillsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SIM Bill not found"));
        simBill.setAccountNo(dto.getAccountNo());
        simBill.setPaymentDate(dto.getPaymentDate());
        simBill.setPaymentMode(dto.getPaymentMode());
        simBill.setMonth(dto.getMonth());
        simBill.setAmount(dto.getPayment());
        simBill.setPayment(dto.getPayment());
        simBill.setRemarks(dto.getRemarks());
        simBill.setDocumentUrl(dto.getDocumentUrl()); // Use the correct DTO field
        simBill.setDate(dto.getDate());
        return convertToDTO(simBillsRepository.save(simBill));
    }

    @Override
    public void deleteSIMBill(Long id) {
        simBillsRepository.deleteById(id);
    }

    private SIMBillsDTO convertToDTO(SIMBills simBill) {
        SIMBillsDTO dto = new SIMBillsDTO();
        dto.setId(simBill.getId());
        dto.setAccountNo(simBill.getAccountNo());
        dto.setPaymentDate(simBill.getPaymentDate());
        dto.setPaymentMode(simBill.getPaymentMode());
        dto.setMonth(simBill.getMonth());
        dto.setPayment(simBill.getPayment());
        dto.setRemarks(simBill.getRemarks());
        dto.setDocumentUrl(simBill.getDocumentUrl()); // Use the correct model field
        dto.setDate(simBill.getDate());
        return dto;
    }
}



//  package com.example.storemanagementbackend.service.impl;

// import com.example.storemanagementbackend.dto.SalariesDTO;
// import com.example.storemanagementbackend.model.Salaries;
// import com.example.storemanagementbackend.repository.SalariesRepository;
// import com.example.storemanagementbackend.service.SalariesService;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.data.domain.Page;
// import org.springframework.data.domain.Pageable;
// import org.springframework.stereotype.Service;
// import java.util.Optional;

// @Service
// public class SalariesServiceImpl implements SalariesService {

//     private final SalariesRepository salariesRepository;

//     @Autowired
//     public SalariesServiceImpl(SalariesRepository salariesRepository) {
//         this.salariesRepository = salariesRepository;
//     }

//     @Override
//     public SalariesDTO createSalary(SalariesDTO dto) {
//         Salaries salary = new Salaries();
//         salary.setEmpName(dto.getEmpName());
//         salary.setEmpId(dto.getEmpId());
//         salary.setReimbursement(dto.getReimbursement());
//         salary.setAmount(dto.getAmount());
//         salary.setDate(dto.getDate());
//         salary.setRemarks(dto.getRemarks());
//         salary.setDocumentPath(dto.getDocumentPath());
//         return convertToDTO(salariesRepository.save(salary));
//     }

//     @Override
//     public Page<SalariesDTO> getAllSalaries(Pageable pageable) {
//         Page<Salaries> salariesPage = salariesRepository.findAll(pageable);
//         return salariesPage.map(this::convertToDTO);
//     }

//     // New method added to fix the compilation error
//     @Override
//     public SalariesDTO getSalaryById(Long id) {
//         Optional<Salaries> salaryOptional = salariesRepository.findById(id);
//         if (salaryOptional.isPresent()) {
//             return convertToDTO(salaryOptional.get());
//         } else {
//             throw new RuntimeException("Salary not found with ID: " + id);
//         }
//     }

//     @Override
//     public SalariesDTO updateSalary(Long id, SalariesDTO dto) {
//         Salaries salary = salariesRepository.findById(id)
//                 .orElseThrow(() -> new RuntimeException("Salary not found with ID: " + id));
//         salary.setEmpName(dto.getEmpName());
//         salary.setEmpId(dto.getEmpId());
//         salary.setReimbursement(dto.getReimbursement());
//         salary.setAmount(dto.getAmount());
//         salary.setDate(dto.getDate());
//         salary.setRemarks(dto.getRemarks());
//         salary.setDocumentPath(dto.getDocumentPath());
//         return convertToDTO(salariesRepository.save(salary));
//     }

//     @Override
//     public void deleteSalary(Long id) {
//         salariesRepository.deleteById(id);
//     }

//     private SalariesDTO convertToDTO(Salaries salary) {
//         SalariesDTO dto = new SalariesDTO();
//         dto.setId(salary.getId());
//         dto.setEmpName(salary.getEmpName());
//         dto.setEmpId(salary.getEmpId());
//         dto.setReimbursement(salary.getReimbursement());
//         dto.setAmount(salary.getAmount());
//         dto.setDate(salary.getDate());
//         dto.setRemarks(salary.getRemarks());
//         dto.setDocumentPath(salary.getDocumentPath());
//         return dto;
//     }
// }