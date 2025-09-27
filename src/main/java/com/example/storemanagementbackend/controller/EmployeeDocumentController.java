package com.example.storemanagementbackend.controller;

import com.example.storemanagementbackend.dto.EmployeeDocumentDTO;
import com.example.storemanagementbackend.model.EmployeeDocument;
import com.example.storemanagementbackend.repository.EmployeeDocumentRepository;
import com.example.storemanagementbackend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/hr")
@CrossOrigin(origins = "https://idmstiranga.online")
public class EmployeeDocumentController {

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EmployeeDocumentRepository documentRepository;

    // Get all documents
    @GetMapping("/documents")
    public ResponseEntity<List<EmployeeDocumentDTO>> getAllDocuments() {
        List<EmployeeDocument> documents = documentRepository.findAll();
        List<EmployeeDocumentDTO> documentDTOs = documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(documentDTOs, HttpStatus.OK);
    }

    // Get documents by employee ID
    @GetMapping("/documents/employee/{employeeId}")
    public ResponseEntity<List<EmployeeDocumentDTO>> getDocumentsByEmployeeId(@PathVariable String employeeId) {
        List<EmployeeDocument> documents = documentRepository.findByEmployeeId(employeeId);
        List<EmployeeDocumentDTO> documentDTOs = documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(documentDTOs, HttpStatus.OK);
    }

    // Get documents by document type
    @GetMapping("/documents/type/{documentType}")
    public ResponseEntity<List<EmployeeDocumentDTO>> getDocumentsByType(@PathVariable String documentType) {
        List<EmployeeDocument> documents = documentRepository.findByDocumentType(documentType.toUpperCase());
        List<EmployeeDocumentDTO> documentDTOs = documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new ResponseEntity<>(documentDTOs, HttpStatus.OK);
    }

    // Get document by ID
    @GetMapping("/documents/{id}")
    public ResponseEntity<EmployeeDocumentDTO> getDocumentById(@PathVariable Long id) {
        Optional<EmployeeDocument> document = documentRepository.findById(id);
        return document.map(doc -> new ResponseEntity<>(convertToDTO(doc), HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // Upload or update a single document
    @RequestMapping(value = "/upload/{docType}/{employeeId}", method = { RequestMethod.POST, RequestMethod.PUT })
    public ResponseEntity<EmployeeDocumentDTO> uploadOrUpdateDocument(
            @PathVariable String docType,
            @PathVariable String employeeId,
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        String fileDownloadUri = fileStorageService.storeFile(file);
        String originalFileName = file.getOriginalFilename();

        List<EmployeeDocument> docs = documentRepository.findByEmployeeIdAndDocumentType(employeeId,
                docType.toUpperCase());
        EmployeeDocument document;

        if (!docs.isEmpty()) {
            document = docs.get(0);
            if (document.getFileDownloadUri() != null && !document.getFileDownloadUri().isEmpty()) {
                fileStorageService.deleteFile(document.getFileDownloadUri());
            }
            document.setFileDownloadUri(fileDownloadUri);
            document.setOriginalFileName(originalFileName);
            document.setFileType(file.getContentType());
            document.setSize(file.getSize());
            document.setFileName(originalFileName); // This is the corrected line
        } else {
            document = new EmployeeDocument();
            document.setEmployeeId(employeeId);
            document.setDocumentType(docType.toUpperCase());
            document.setOriginalFileName(originalFileName);
            document.setFileType(file.getContentType());
            document.setSize(file.getSize());
            document.setFileDownloadUri(fileDownloadUri);
            document.setFileName(originalFileName); // This is the corrected line
        }

        document = documentRepository.save(document);

        return ResponseEntity.ok(convertToDTO(document));
    }

    // Delete document
    @DeleteMapping("/documents/{id}")
    public ResponseEntity<HttpStatus> deleteDocument(@PathVariable Long id) {
        Optional<EmployeeDocument> document = documentRepository.findById(id);
        if (document.isPresent()) {
            fileStorageService.deleteFile(document.get().getFileDownloadUri());
            documentRepository.deleteById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/upload/photo/{employeeId}")
    public ResponseEntity<EmployeeDocumentDTO> uploadEmployeePhoto(
            @PathVariable String employeeId,
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        try {
            String fileDownloadUri = fileStorageService.storeFile(file);
            String originalFileName = file.getOriginalFilename();

            List<EmployeeDocument> existingDocs = documentRepository.findByEmployeeIdAndDocumentType(employeeId,
                    "PHOTO");
            EmployeeDocument document;
            if (!existingDocs.isEmpty()) {
                document = existingDocs.get(0);
                if (document.getFileDownloadUri() != null && !document.getFileDownloadUri().isEmpty()) {
                    fileStorageService.deleteFile(document.getFileDownloadUri());
                }
            } else {
                document = new EmployeeDocument();
                document.setEmployeeId(employeeId);
                document.setDocumentType("PHOTO");
            }
            document.setFileName(originalFileName); // This is the corrected line
            document.setOriginalFileName(originalFileName);
            document.setFileType(file.getContentType());
            document.setSize(file.getSize());
            document.setFileDownloadUri(fileDownloadUri);

            document = documentRepository.save(document);
            return ResponseEntity.ok(convertToDTO(document));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // This method seems to be for testing purposes and can be removed in production
    @PostMapping("/create-profile/{employeeId}")
    public ResponseEntity<String> createProfileDocument(@PathVariable String employeeId) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("This endpoint is for testing only. Please use file upload endpoints.");
    }

    // Upload multiple documents
    @RequestMapping(value = "/upload-multi/{docType}/{employeeId}", method = { RequestMethod.POST, RequestMethod.PUT })
    public ResponseEntity<List<EmployeeDocumentDTO>> uploadMultipleDocuments(
            @PathVariable String docType,
            @PathVariable String employeeId,
            @RequestParam("files") List<MultipartFile> files) {

        List<EmployeeDocumentDTO> dtos = new ArrayList<>();

        for (MultipartFile file : files) {
            String fileDownloadUri = fileStorageService.storeFile(file);
            String originalFileName = file.getOriginalFilename();

            EmployeeDocument document = new EmployeeDocument();
            document.setEmployeeId(employeeId);
            document.setDocumentType(docType.toUpperCase());
            document.setOriginalFileName(originalFileName);
            document.setFileName(originalFileName); // This is the corrected line
            document.setFileType(file.getContentType());
            document.setSize(file.getSize());
            document.setFileDownloadUri(fileDownloadUri);

            document = documentRepository.save(document);
            dtos.add(convertToDTO(document));
        }

        return ResponseEntity.ok(dtos);
    }

    private EmployeeDocumentDTO convertToDTO(EmployeeDocument doc) {
        return new EmployeeDocumentDTO(
                doc.getId(),
                doc.getEmployeeId(),
                doc.getDocumentType(),
                doc.getFileName(),
                doc.getOriginalFileName(),
                doc.getFileDownloadUri(),
                doc.getFileType(),
                doc.getSize());
    }
}