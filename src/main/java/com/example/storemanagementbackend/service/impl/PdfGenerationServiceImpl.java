package com.example.storemanagementbackend.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import com.example.storemanagementbackend.dto.PayslipData;
import com.example.storemanagementbackend.dto.PayslipData.Employee;
import com.example.storemanagementbackend.service.PdfGenerationService;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.http.MediaType; // Import necessary for clarity on JSON

@Service
public class PdfGenerationServiceImpl implements PdfGenerationService {

    // IMPORTANT: Define the base URL of your running Next.js frontend application.
    private static final String FRONTEND_BASE_URL = "http://localhost:3000";

    // IMPORTANT: This is the dedicated Next.js API route that must accept the PayslipData POST body.
    private static final String PDF_API_ENDPOINT = "/api/generate-payslip-pdf";

    // Helper method to safely extract an ID
    private String safelyExtractEmployeeId(Employee employee) {
        if (employee == null)
            return "ID_NOT_FOUND";

        // This list of getters is based on the Employee DTO you provided (which has
        // 'id')
        String[] possibleGetters = { "getId", "getEmployeeId", "getEmployeeNo" };

        for (String getterName : possibleGetters) {
            try {
                Method getter = employee.getClass().getMethod(getterName);
                Object idValue = getter.invoke(employee);

                if (idValue != null) {
                    return idValue.toString();
                }
            } catch (NoSuchMethodException ignored) {
                // Method not found, try the next one
            } catch (Exception e) {
                // Catches InvocationTargetException, IllegalAccessException, etc.
                System.err.println("Warning: Reflection failed for " + getterName + ": " + e.getMessage());
            }
        }
        return "ID_NOT_FOUND";
    }

    @Override
    public byte[] generatePayslipPdf(PayslipData data) {
        if (data == null || data.getEmployee() == null || data.getCompany() == null || data.getMonth() == null) {
            throw new IllegalArgumentException(
                    "Payslip data is incomplete (missing data, employee, company or month). Cannot request PDF from frontend.");
        }

        // We only need the endpoint URL, as the data is now sent in the POST body.
        String pdfGenerationUrl = FRONTEND_BASE_URL + PDF_API_ENDPOINT; 

        // Verbose Logging
        System.out.println("--- Starting PDF Fetch (POST) ---");
        System.out.println("Sending data for: " + data.getEmployee().getName() + " (" + data.getMonth() + ")");
        System.out.println("Endpoint URL: " + pdfGenerationUrl);
        System.out.println("---------------------------------");

        // Use Spring RestTemplate for better compatibility
        RestTemplate restTemplate = new RestTemplate();

        try {
            System.out.println("Testing frontend connectivity...");
            ResponseEntity<String> testResponse = restTemplate.getForEntity(FRONTEND_BASE_URL, String.class);
            System.out.println("Frontend connectivity test - Status: " + testResponse.getStatusCode());
            System.out.println("Frontend service is reachable at: " + FRONTEND_BASE_URL);
            
        } catch (Exception e) {
            System.err.println("Frontend connectivity test failed: " + e.getMessage());
            throw new RuntimeException(
                    "Frontend service is not running at: " + FRONTEND_BASE_URL + 
                    ". Please start your Next.js application with 'npm run dev'. Error: " + e.getMessage(), e);
        }

        try {
            System.out.println("Sending POST request to: " + pdfGenerationUrl);
            long startTime = System.currentTimeMillis();

            // 1. Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.set("Accept", "application/pdf");
            headers.set("User-Agent", "Java-Backend-Service");
            // Explicitly set content type to JSON (although RestTemplate often infers this)
            headers.setContentType(MediaType.APPLICATION_JSON); 

            // 2. Create HttpEntity with the PayslipData object as the body
            HttpEntity<PayslipData> entity = new HttpEntity<>(data, headers);

            // 3. Use POST method to send the data object
            ResponseEntity<byte[]> response = restTemplate.exchange(
                pdfGenerationUrl, 
                HttpMethod.POST, // THIS IS CORRECT
                entity, 
                byte[].class
            );
            
            long endTime = System.currentTimeMillis();
            System.out.println("Request completed in: " + (endTime - startTime) + "ms");
            System.out.println("Response status: " + response.getStatusCode());

            if (!response.getStatusCode().is2xxSuccessful()) {
                // If the Next.js server fails (e.g., error 405), throw a detailed exception
                throw new IOException("Frontend PDF generation failed (HTTP " + response.getStatusCode() + ")");
            }

            byte[] pdfBytes = response.getBody();
            if (pdfBytes == null || pdfBytes.length == 0) {
                throw new IOException("Received empty PDF response from frontend service");
            }
            
            System.out.println("Successfully received PDF of size: " + pdfBytes.length + " bytes");
            return pdfBytes;

        } catch (RestClientException e) {
            System.err.println("RestClient error: " + e.getMessage());
            throw new RuntimeException("Failed to fetch PDF from frontend service. Error: " + e.getMessage(), e);
        } catch (Exception e) {
            System.err.println("Error details: " + e.getMessage());
            throw new RuntimeException("Failed to fetch PDF from frontend service. Error: " + e.getMessage(), e);
        }
    }
}