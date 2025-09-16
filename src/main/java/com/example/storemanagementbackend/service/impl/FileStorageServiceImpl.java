package com.example.storemanagementbackend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.storemanagementbackend.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageServiceImpl.class);

    private final Cloudinary cloudinary;

    @Autowired
    public FileStorageServiceImpl(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public String storeFile(MultipartFile file) {
        if (file.isEmpty()) {
            logger.warn("Attempted to store an empty file.");
            throw new IllegalArgumentException("Cannot store an empty file.");
        }

        try {
            String folder = "salary-reimbursements";
            Map<String, Object> uploadOptions = ObjectUtils.asMap("folder", folder, "resource_type", "auto");
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadOptions);
            String finalUrl = (String) uploadResult.get("secure_url");
            logger.info("File uploaded successfully. Final URL: {}", finalUrl);
            return finalUrl;
        } catch (IOException e) {
            logger.error("Failed to store file on Cloudinary: ", e);
            throw new RuntimeException("Failed to store file on Cloudinary.", e);
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            logger.warn("Attempted to delete a null or empty file URL.");
            return;
        }

        try {
            String publicId = extractPublicId(fileUrl);
            if (publicId != null) {
                logger.info("Deleting file with public ID: {}", publicId);
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                logger.info("Cloudinary deletion successful for {}.", publicId);
            } else {
                logger.error("Could not extract public ID from URL: {}", fileUrl);
            }
        } catch (IOException e) {
            logger.error("Failed to delete file from Cloudinary: ", e);
            throw new RuntimeException("Failed to delete file from Cloudinary.", e);
        }
    }

    private String extractPublicId(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        // This regex is more robust for extracting the public ID
        // It captures everything after 'v' (version) and a slash, up to the file
        // extension
        Pattern pattern = Pattern.compile("upload/v\\d+/(.*)\\..*");
        Matcher matcher = pattern.matcher(url);

        if (matcher.find()) {
            return matcher.group(1);
        }
        logger.error("Could not extract public ID from URL: {}", url);
        return null;
    }
}