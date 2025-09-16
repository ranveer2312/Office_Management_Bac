package com.example.storemanagementbackend.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface FileStorageService {
    String storeFile(MultipartFile file);

    void deleteFile(String fileUrl);
}