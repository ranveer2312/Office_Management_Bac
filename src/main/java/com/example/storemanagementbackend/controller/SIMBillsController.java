package com.example.storemanagementbackend.controller;

import com.example.storemanagementbackend.dto.SIMBillsDTO;
import com.example.storemanagementbackend.service.FileStorageService;
import com.example.storemanagementbackend.service.SIMBillsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sim-bills")
@CrossOrigin(origins = { "https://idmstiranga.online", "http://idmstiranga.online", "http://localhost:3000" })
public class SIMBillsController {

    private final SIMBillsService simBillsService;
    private final FileStorageService fileStorageService;

    @Autowired
    public SIMBillsController(SIMBillsService simBillsService, FileStorageService fileStorageService) {
        this.simBillsService = simBillsService;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String documentUrl = fileStorageService.storeFile(file);
            return ResponseEntity.ok(Map.of("documentUrl", documentUrl));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid file provided", "message", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(Map.of("error", "File upload failed", "message", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<SIMBillsDTO> createSIMBillExpense(@RequestBody SIMBillsDTO simBillsDTO) {
        return ResponseEntity.ok(simBillsService.createSIMBill(simBillsDTO));
    }

    @GetMapping
    public ResponseEntity<List<SIMBillsDTO>> getSIMBillExpenses() {
        return ResponseEntity.ok(simBillsService.getAllSIMBills());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SIMBillsDTO> updateSIMBillExpense(@PathVariable Long id,
            @RequestBody SIMBillsDTO simBillsDTO) {
        return ResponseEntity.ok(simBillsService.updateSIMBill(id, simBillsDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSIMBillExpense(@PathVariable Long id) {
        simBillsService.deleteSIMBill(id);
        return ResponseEntity.ok().build();
    }
}