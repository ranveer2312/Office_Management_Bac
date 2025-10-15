package com.example.storemanagementbackend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.storemanagementbackend.dto.PayslipData;
import com.example.storemanagementbackend.dto.PayslipMetadata;
import com.example.storemanagementbackend.exception.EmployeeNotFoundException;
import com.example.storemanagementbackend.repository.EmployeeRepository;
import com.example.storemanagementbackend.service.PayslipGenerationService;
import com.example.storemanagementbackend.service.PdfGenerationService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    @Autowired
    private PayslipGenerationService payslipGenerationService;

    @Autowired
    private PdfGenerationService pdfGenerationService;

    @Autowired
    private EmployeeRepository employeeRepository;

    // ------------------------------------------------------------------------
    // ENDPOINT: PDF VIEW/DOWNLOAD (Retrieves or generates on the fly)
    // ------------------------------------------------------------------------
    @GetMapping("/generate-pdf")
    public ResponseEntity<byte[]> generatePayslipPdf(
            @RequestParam("employeeId") String employeeId,
            @RequestParam("month") int month,
            @RequestParam("year") int year) {

        try {
            // 1. Fetch PayslipData DTO (This will use the archived data if available)
            PayslipData data = payslipGenerationService.generatePayslipData(employeeId, year, month);

            // 2. Generate PDF bytes using the service
            byte[] pdfBytes = pdfGenerationService.generatePayslipPdf(data);

            // 3. Return PDF with correct headers (inline suggests viewing in browser)
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"Payslip_" + employeeId + "_" + year + "_" + month + ".pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (EmployeeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(("Employee not found: " + employeeId).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.err.println("PDF generation failed for " + employeeId + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(("Server error during PDF generation: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
        }
    }
    // ------------------------------------------------------------------------

    @GetMapping("/payslips/metadata")
    public ResponseEntity<List<PayslipMetadata>> getPayslipMetadata(
            @RequestParam String employeeId) {

        try {
            List<PayslipMetadata> metadataList = payslipGenerationService.getPayslipMetadataList(employeeId);
            return ResponseEntity.ok(metadataList);

        } catch (EmployeeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<PayslipData> generatePayslip(
            @RequestParam String employeeId,
            @RequestParam int month,
            @RequestParam int year) {

        PayslipData payslip = payslipGenerationService.generatePayslipData(employeeId, year, month);
        return ResponseEntity.ok(payslip);
    }

    // ------------------------------------------------------------------------
    // MODIFIED ENDPOINT: Renamed function and updated description (Archiving)
    // ------------------------------------------------------------------------
    @PostMapping("/generate-archive") // This action stores the data in DB and uploads the PDF
    public ResponseEntity<String> generateAndArchivePayslips(
            @RequestParam(required = false) String employeeId,
            @RequestParam int month,
            @RequestParam int year) {

        try {
            if (employeeId != null) {
                // Call the service method (generates, saves data to DB, creates PDF, archives URL)
                payslipGenerationService.generateAndArchivePayslip(employeeId, year, month);
                return ResponseEntity
                        .ok("Payslip data calculated, stored in DB, PDF created, and archived for employee ID: " + employeeId);
            } else {
                // Call the modified bulk service method 
                payslipGenerationService.generateAndArchiveAllPayslips(year, month);
                return ResponseEntity.ok("Bulk payslip generation, data storage, and archiving initiated.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Payslip generation and archiving failed: " + e.getMessage());
        }
    }
    // ------------------------------------------------------------------------

    // Keeping /payslip for view compatibility
    @GetMapping("/payslip")
    public ResponseEntity<PayslipData> getPayslipForView(
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam String employeeId) {

        try {
            if (!payslipGenerationService.checkEmployeeExists(employeeId)) {
                throw new EmployeeNotFoundException("Employee record not found for ID: " + employeeId);
            }

            // Calls the method that fetches archived data first
            PayslipData payslip = payslipGenerationService.generatePayslipData(employeeId, year, month);
            return ResponseEntity.ok(payslip);
        } catch (EmployeeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
}