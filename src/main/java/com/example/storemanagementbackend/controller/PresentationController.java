package com.example.storemanagementbackend.controller;

import com.example.storemanagementbackend.dto.PresentationDTO;
import com.example.storemanagementbackend.service.PresentationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/presentations")
@CrossOrigin(origins = "https://idmstiranga.online")
public class PresentationController {

    @Autowired
    private PresentationService presentationService;

    @GetMapping
    public List<PresentationDTO> getAllPresentations() {
        return presentationService.getAllPresentations();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PresentationDTO> getPresentationById(@PathVariable Long id) {
        PresentationDTO dto = presentationService.getPresentationById(id);
        return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
    }

    @PostMapping("/upload")
    public ResponseEntity<PresentationDTO> uploadPresentation(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("file") MultipartFile file) {
        try {
            PresentationDTO dto = presentationService.uploadPresentation(title, description, file);
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // This method is now obsolete. The frontend should use the direct Cloudinary
    // URL
    // stored in the database to download or view the presentation.
    // @GetMapping("/download/{fileName:.+}")
    // public ResponseEntity<Resource> downloadPresentation(...) { ... }

    @PutMapping("/{id}")
    public ResponseEntity<PresentationDTO> updatePresentation(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        PresentationDTO updated = presentationService.updatePresentation(id, title, description, file);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePresentation(@PathVariable Long id) {
        presentationService.deletePresentation(id);
        return ResponseEntity.noContent().build();
    }
}