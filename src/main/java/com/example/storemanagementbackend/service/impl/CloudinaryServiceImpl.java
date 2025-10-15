package com.example.storemanagementbackend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

interface CloudinaryService {
    String uploadPdf(byte[] pdfBytes, String publicId);
}

@Service
public class CloudinaryServiceImpl implements CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryServiceImpl(
        @Value("${cloudinary.cloud_name}") String cloudName,
        @Value("${cloudinary.api_key}") String apiKey,
        @Value("${cloudinary.api_secret}") String apiSecret) {
        
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
            "cloud_name", cloudName,
            "api_key", apiKey,
            "api_secret", apiSecret,
            "secure", true 
        ));
    }

    @Override
    public String uploadPdf(byte[] pdfBytes, String publicId) {
        if (pdfBytes == null || pdfBytes.length == 0) {
            System.err.println("Cloudinary Service: Error - Empty PDF bytes provided.");
            return "ERROR_EMPTY_BYTES"; 
        }

        // CRITICAL: Clean up publicId and append desired extension for download URL clarity
        // publicId is formatted as "employeeId/month-year" (e.g., EMPTATA56/10-2025)
        String basePublicId = publicId.replace("/", "_");

        try {
            // 1. PERFORM UPLOAD: Use 'raw' resource type for PDFs.
            Map uploadResult = this.cloudinary.uploader().upload(
                pdfBytes,
                ObjectUtils.asMap(
                    "resource_type", "raw",  // Critical for non-image files
                    "public_id", basePublicId, // Use the base ID without the folder structure
                    "overwrite", true,
                    "folder", "payslips",
                    // OPTIONAL: Forces the browser to handle the file correctly
                    "format", "pdf" 
                )
            );

            // 2. RETRIEVE URL: Get the secure URL. We append the .pdf format parameter 
            // for absolute certainty in the browser download behavior.
            String baseUrl = (String) uploadResult.get("secure_url");
            
            // Cloudinary's secure_url usually includes the raw/upload/vXX/public_id.ext
            // We ensure it ends with the format parameter: .pdf
            if (!baseUrl.toLowerCase().endsWith(".pdf")) {
                // If it doesn't end in .pdf (due to 'raw' type), manually append the extension for clarity
                baseUrl += ".pdf"; 
            }
            
            // To ensure the download is a PDF and has the correct filename:
            // We check the 'url' property, which is often cleaner.
            String finalUrl = (String) uploadResult.get("url");

            // Append the PDF extension if needed for older browsers or specific file types
            if (!finalUrl.toLowerCase().endsWith(".pdf")) {
                 finalUrl += ".pdf";
            }
            
            System.out.println("Cloudinary Upload SUCCESS. Saved URL: " + finalUrl);
            return finalUrl;

        } catch (IOException e) {
            System.err.println("Cloudinary Service: FAILED TO PERFORM NETWORK UPLOAD. Error: " + e.getMessage());
            e.printStackTrace();
            return "ERROR_UPLOAD_FAILED:" + e.getMessage(); 
        }
    }
}