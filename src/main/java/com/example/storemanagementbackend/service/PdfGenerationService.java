package com.example.storemanagementbackend.service;

import com.example.storemanagementbackend.dto.PayslipData;

public interface PdfGenerationService {
    /**
     * Generates the PDF document based on the payslip data DTO.
     * In a real app, this would use a library (like Puppeteer or wkhtmltopdf) to
     * render
     * the HTML.
     * * @param data The fully populated PayslipData DTO.
     * 
     * @return The byte array representing the PDF file content.
     */
    byte[] generatePayslipPdf(PayslipData data);
}