package com.example.storemanagementbackend.controller;

import com.example.storemanagementbackend.dto.RentDTO;
import com.example.storemanagementbackend.service.RentService;
import com.example.storemanagementbackend.service.FileStorageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rent")
public class RentController {

    private final RentService rentService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ObjectMapper objectMapper;

    public RentController(RentService rentService) {
        this.rentService = rentService;
    }

    // Create rent without file
    @PostMapping
    public ResponseEntity<?> createRent(@RequestBody RentDTO rentDTO) {
        try {
            return ResponseEntity.ok(rentService.createRent(rentDTO));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invoice number already exists"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    // Create rent with file upload
    @PostMapping("/upload")
    public ResponseEntity<?> createRentWithFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("rentData") String rentDataJson) {
        try {
            RentDTO rentDTO = parseRentData(rentDataJson);
            processFileUpload(file, rentDTO);
            return ResponseEntity.ok(rentService.createRent(rentDTO));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invoice number already exists"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Update rent with file upload
    @PostMapping("/upload/{id}")
    public ResponseEntity<?> updateRentWithFile(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam("rentData") String rentDataJson) {
        try {
            RentDTO rentDTO = parseRentData(rentDataJson);
            processFileUpload(file, rentDTO);
            return ResponseEntity.ok(rentService.updateRent(id, rentDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Get all rents
    @GetMapping
    public ResponseEntity<List<RentDTO>> getAllRents() {
        return ResponseEntity.ok(rentService.getAllRents());
    }

    // Get rent by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getRentById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(rentService.getRentById(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Update rent without file
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRent(@PathVariable Long id, @RequestBody RentDTO rentDTO) {
        try {
            return ResponseEntity.ok(rentService.updateRent(id, rentDTO));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invoice number already exists"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    // Delete rent
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRent(@PathVariable Long id) {
        rentService.deleteRent(id);
        return ResponseEntity.ok().build();
    }

    // ----------------- Helper Methods -----------------

    private RentDTO parseRentData(String rentDataJson) throws Exception {
        return objectMapper.readValue(rentDataJson, RentDTO.class);
    }

    private void processFileUpload(MultipartFile file, RentDTO rentDTO) {
        if (file != null && !file.isEmpty()) {
            String documentUrl = fileStorageService.storeFile(file);
            rentDTO.setDocumentPath(documentUrl);
        }
    }
}
