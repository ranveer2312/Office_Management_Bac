package com.example.storemanagementbackend.controller;

import com.example.storemanagementbackend.dto.SalariesDTO;
import com.example.storemanagementbackend.service.FileStorageService;
import com.example.storemanagementbackend.service.SalariesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/salaries")
@CrossOrigin(origins = { "https://idmstiranga.online", "http://idmstiranga.online", "http://localhost:3000" })
public class SalariesController {

    private static final Logger logger = LoggerFactory.getLogger(SalariesController.class);

    private final SalariesService salariesService;
    private final FileStorageService fileStorageService;

    @Autowired
    public SalariesController(SalariesService salariesService, FileStorageService fileStorageService) {
        this.salariesService = salariesService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("Attempting to upload file: {}", file.getOriginalFilename());

            if (file.isEmpty()) {
                response.put("error", "File is empty");
                return ResponseEntity.badRequest().body(response);
            }

            String documentUrl = fileStorageService.storeFile(file);
            response.put("documentUrl", documentUrl);
            response.put("message", "File uploaded successfully");

            logger.info("File uploaded successfully: {}", documentUrl);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            logger.error("Invalid file provided: {}", e.getMessage());
            response.put("error", "Invalid file provided");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);

        } catch (RuntimeException e) {
            logger.error("File upload failed: {}", e.getMessage());
            response.put("error", "File upload failed");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createSalary(@RequestBody SalariesDTO salariesDTO) {
        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("Creating new salary record for employee: {}", salariesDTO.getEmpName());

            SalariesDTO created = salariesService.createSalary(salariesDTO);
            response.put("data", created);
            response.put("message", "Salary record created successfully");

            logger.info("Salary record created successfully with ID: {}", created.getId());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Failed to create salary record: {}", e.getMessage());
            response.put("error", "Failed to create salary record");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<Page<SalariesDTO>> getAllSalaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        try {
            logger.info("Fetching salaries - page: {}, size: {}, sortBy: {}, sortDir: {}", page, size, sortBy, sortDir);

            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
            Sort sort = Sort.by(direction, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<SalariesDTO> result = salariesService.getAllSalaries(pageable);

            logger.info("Successfully fetched {} salaries out of {} total", result.getNumberOfElements(),
                    result.getTotalElements());
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            logger.error("Failed to fetch salaries: {}", e.getMessage());
            // Return empty page in case of error to prevent frontend crashes
            Page<SalariesDTO> emptyPage = Page.empty();
            return ResponseEntity.ok(emptyPage);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSalaryById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("Fetching salary record with ID: {}", id);

            SalariesDTO salary = salariesService.getSalaryById(id);
            response.put("data", salary);
            response.put("message", "Salary record fetched successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            logger.error("Salary record not found with ID: {}", id);
            response.put("error", "Salary record not found");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateSalary(@PathVariable Long id,
            @RequestBody SalariesDTO salariesDTO) {
        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("Updating salary record with ID: {}", id);

            SalariesDTO updated = salariesService.updateSalary(id, salariesDTO);
            response.put("data", updated);
            response.put("message", "Salary record updated successfully");

            logger.info("Salary record updated successfully with ID: {}", id);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            logger.error("Failed to update salary record with ID: {} - {}", id, e.getMessage());
            response.put("error", "Failed to update salary record");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteSalary(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            logger.info("Deleting salary record with ID: {}", id);

            salariesService.deleteSalary(id);
            response.put("message", "Salary record deleted successfully");

            logger.info("Salary record deleted successfully with ID: {}", id);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            logger.error("Failed to delete salary record with ID: {} - {}", id, e.getMessage());
            response.put("error", "Failed to delete salary record");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "OK");
        response.put("service", "Salaries API");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}