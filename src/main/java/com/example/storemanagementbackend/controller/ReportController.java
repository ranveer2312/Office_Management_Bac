package com.example.storemanagementbackend.controller;

import com.cloudinary.Cloudinary;
import com.example.storemanagementbackend.dto.ReportWithEmployeeDTO;
import com.example.storemanagementbackend.model.Employee;
import com.example.storemanagementbackend.model.Report;
import com.example.storemanagementbackend.repository.EmployeeRepository;
import com.example.storemanagementbackend.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = { "https://idmstiranga.online", "http://localhost:3000" })
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private Cloudinary cloudinary;

    private static final List<String> ALLOWED_FILE_TYPES = Arrays.asList(
            "pdf", "doc", "docx", "xls", "xlsx");

    @GetMapping
    public ResponseEntity<List<ReportWithEmployeeDTO>> getAllReports(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String subtype) {

        List<Report> reports;
        if (type != null && !type.equalsIgnoreCase("all")) {
            if (type.equalsIgnoreCase("employee") && subtype != null && !subtype.equalsIgnoreCase("all")) {
                reports = reportService.getReportsByTypeAndSubtype(type, subtype);
            } else {
                reports = reportService.getReportsByType(type);
            }
        } else {
            reports = reportService.getAllReports();
        }
        List<ReportWithEmployeeDTO> result = reports.stream().map(report -> {
            ReportWithEmployeeDTO dto = new ReportWithEmployeeDTO();
            dto.setId(report.getId());
            dto.setType(report.getType());
            dto.setSubtype(report.getSubtype());
            dto.setTitle(report.getTitle());
            dto.setContent(report.getContent());
            dto.setDate(report.getDate());
            dto.setSubmittedBy(report.getSubmittedBy());
            dto.setCustomerName(report.getCustomerName());
            dto.setDesignation(report.getDesignation());
            dto.setLandlineOrMobile(report.getLandlineOrMobile());
            dto.setEmailId(report.getEmailId());
            dto.setRemarks(report.getRemarks());
            dto.setProductOrRequirements(report.getProductOrRequirements());
            dto.setCompany(report.getCompany());
            dto.setDivision(report.getDivision());
            dto.setSlNo(report.getSlNo());
            dto.setItemDescription(report.getItemDescription());
            dto.setCompetitor(report.getCompetitor());
            dto.setModelNumber(report.getModelNumber());
            dto.setUnitPrice(report.getUnitPrice());
            dto.setPoNumber(report.getPoNumber());
            dto.setOrderDate(report.getOrderDate());
            dto.setItem(report.getItem());
            dto.setPartNumber(report.getPartNumber());
            dto.setXmwPrice(report.getXmwPrice());
            dto.setUnitTotalOrderValue(report.getUnitTotalOrderValue());
            dto.setTotalPoValue(report.getTotalPoValue());
            dto.setXmwInvoiceRef(report.getXmwInvoiceRef());
            dto.setXmwInvoiceDate(report.getXmwInvoiceDate());
            dto.setNre(report.getNre());
            dto.setQuoteDate(report.getQuoteDate());
            dto.setQuantity(report.getQuantity());
            dto.setQuotationNumber(report.getQuotationNumber());
            dto.setProductDescription(report.getProductDescription());
            dto.setXmwValue(report.getXmwValue());
            dto.setAttachments(report.getAttachments());
            if (report.getSubmittedBy() != null) {
                Employee emp = employeeRepository.findByEmployeeId(report.getSubmittedBy()).orElse(null);
                if (emp != null) {
                    dto.setEmployeeName(emp.getEmployeeName());
                    dto.setEmployeeId(emp.getEmployeeId());
                    if ("employee".equalsIgnoreCase(report.getType())) {
                        dto.setDivision(emp.getDepartment());
                    }
                } else {
                    dto.setEmployeeId(report.getSubmittedBy());
                }
            }
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Report> getReportById(@PathVariable Long id) {
        Optional<Report> report = reportService.getReportById(id);
        return report.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<ReportWithEmployeeDTO>> getReportsByEmployeeId(@PathVariable String employeeId) {
        List<Report> reports = reportService.getReportsByEmployeeId(employeeId);
        List<ReportWithEmployeeDTO> result = reports.stream().map(report -> {
            ReportWithEmployeeDTO dto = new ReportWithEmployeeDTO();
            dto.setId(report.getId());
            dto.setType(report.getType());
            dto.setSubtype(report.getSubtype());
            dto.setTitle(report.getTitle());
            dto.setContent(report.getContent());
            dto.setDate(report.getDate());
            dto.setSubmittedBy(report.getSubmittedBy());
            dto.setCustomerName(report.getCustomerName());
            dto.setDesignation(report.getDesignation());
            dto.setLandlineOrMobile(report.getLandlineOrMobile());
            dto.setEmailId(report.getEmailId());
            dto.setRemarks(report.getRemarks());
            dto.setProductOrRequirements(report.getProductOrRequirements());
            dto.setCompany(report.getCompany());
            dto.setDivision(report.getDivision());
            dto.setSlNo(report.getSlNo());
            dto.setItemDescription(report.getItemDescription());
            dto.setCompetitor(report.getCompetitor());
            dto.setModelNumber(report.getModelNumber());
            dto.setUnitPrice(report.getUnitPrice());
            dto.setPoNumber(report.getPoNumber());
            dto.setOrderDate(report.getOrderDate());
            dto.setItem(report.getItem());
            dto.setPartNumber(report.getPartNumber());
            dto.setXmwPrice(report.getXmwPrice());
            dto.setUnitTotalOrderValue(report.getUnitTotalOrderValue());
            dto.setTotalPoValue(report.getTotalPoValue());
            dto.setXmwInvoiceRef(report.getXmwInvoiceRef());
            dto.setXmwInvoiceDate(report.getXmwInvoiceDate());
            dto.setNre(report.getNre());
            dto.setQuoteDate(report.getQuoteDate());
            dto.setQuantity(report.getQuantity());
            dto.setQuotationNumber(report.getQuotationNumber());
            dto.setProductDescription(report.getProductDescription());
            dto.setXmwValue(report.getXmwValue());
            dto.setAttachments(report.getAttachments());
            if (report.getSubmittedBy() != null) {
                Employee emp = employeeRepository.findByEmployeeId(report.getSubmittedBy()).orElse(null);
                if (emp != null) {
                    dto.setEmployeeName(emp.getEmployeeName());
                    dto.setEmployeeId(emp.getEmployeeId());
                    if ("employee".equalsIgnoreCase(report.getType())) {
                        dto.setDivision(emp.getDepartment());
                    }
                } else {
                    dto.setEmployeeId(report.getSubmittedBy());
                }
            }
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/customer-divisions")
    public ResponseEntity<List<String>> getCustomerDivisions() {
        List<String> divisions = reportService.getReportsByType("customer").stream()
                .map(Report::getDivision)
                .filter(div -> div != null && !div.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
        return ResponseEntity.ok(divisions);
    }

    @GetMapping("/customer-companies")
    public ResponseEntity<List<String>> getCustomerCompanies() {
        List<String> companies = reportService.getReportsByType("customer").stream()
                .map(Report::getCompany)
                .filter(company -> company != null && !company.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
        return ResponseEntity.ok(companies);
    }

    @PostMapping
    public ResponseEntity<Report> createReport(@RequestBody Report report) {
        if (report.getDate() == null) {
            report.setDate(LocalDate.now());
        }
        if (report.getStatus() == null || report.getStatus().isEmpty()) {
            report.setStatus("submitted");
        }

        // This is where you would need to get the original file name.
        // The most robust way is for the front end to send it along with the report
        // data.
        // For now, let's assume the front end sends it as part of the Report object.

        Report createdReport = reportService.createReport(report);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @PostMapping(value = "/with-files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Report> createReportWithFiles(
            @RequestParam("type") String type,
            @RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("submittedBy") String submittedBy,
            @RequestParam(value = "attachments", required = false) List<String> attachments,
            @RequestParam(value = "originalFileName", required = false) String originalFileName) {

        Report report = new Report();
        report.setType(type);
        report.setTitle(title);
        report.setContent(content);
        report.setSubmittedBy(submittedBy);
        report.setDate(LocalDate.now());
        report.setStatus("submitted");
        report.setAttachments(attachments);
        report.setOriginalFileName(originalFileName); // Set the original filename here

        Report createdReport = reportService.createReport(report);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable Long id, @RequestBody Report reportDetails) {
        try {
            Report updatedReport = reportService.updateReport(id, reportDetails);
            return ResponseEntity.ok(updatedReport);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        try {
            reportService.deleteReport(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/view")
    public ResponseEntity<Resource> viewReport(@PathVariable Long id) {
        try {
            System.out.println("=== VIEW REPORT DEBUG ===");
            System.out.println("Requested report ID: " + id);

            Optional<Report> reportOpt = reportService.getReportById(id);
            System.out.println("Report found: " + reportOpt.isPresent());

            if (reportOpt.isPresent()) {
                Report report = reportOpt.get();
                System.out.println("Report attachments: " + report.getAttachments());
                System.out.println("Attachments null: " + (report.getAttachments() == null));
                System.out.println(
                        "Attachments empty: " + (report.getAttachments() != null && report.getAttachments().isEmpty()));

                if (report.getAttachments() != null && !report.getAttachments().isEmpty()) {
                    String cloudinaryUrl = report.getAttachments().get(0);
                    System.out.println("Cloudinary URL: " + cloudinaryUrl);

                    String fileName;
                    String fileExtension;

                    if (report.getOriginalFileName() != null) {
                        fileName = report.getOriginalFileName();
                        fileExtension = getFileExtensionFromFilename(fileName);
                        System.out.println("Using original filename from report model: " + fileName);
                    } else {
                        System.out.println("Original filename not found, defaulting to generic PDF");
                        fileName = "document.pdf";
                        fileExtension = "pdf";
                    }

                    if (!ALLOWED_FILE_TYPES.contains(fileExtension.toLowerCase())) {
                        System.out.println("ERROR: File type not allowed: " + fileExtension);
                        return ResponseEntity.badRequest().build();
                    }

                    URL url = new URL(cloudinaryUrl);
                    InputStream inputStream = url.openStream();
                    Resource resource = new InputStreamResource(inputStream);

                    MediaType mediaType = getMediaTypeForExtension(fileExtension);
                    System.out.println("Media type: " + mediaType);

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(mediaType);
                    headers.setContentDispositionFormData("inline", fileName);

                    System.out.println("SUCCESS: Returning resource");
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(resource);
                } else {
                    System.out.println("ERROR: No attachments found - returning 404");
                    return ResponseEntity.notFound().build();
                }
            } else {
                System.out.println("ERROR: Report not found - returning 404");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.out.println("EXCEPTION in viewReport: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadReport(@PathVariable Long id) {
        try {
            System.out.println("=== DOWNLOAD REPORT DEBUG ===");
            System.out.println("Requested report ID for download: " + id);

            Optional<Report> reportOpt = reportService.getReportById(id);
            System.out.println("Report found: " + reportOpt.isPresent());

            if (reportOpt.isPresent()) {
                Report report = reportOpt.get();
                System.out.println("Report attachments: " + report.getAttachments());

                if (report.getAttachments() != null && !report.getAttachments().isEmpty()) {
                    String cloudinaryUrl = report.getAttachments().get(0);
                    System.out.println("Cloudinary URL: " + cloudinaryUrl);

                    String fileName;
                    String fileExtension;

                    if (report.getOriginalFileName() != null) {
                        fileName = report.getOriginalFileName();
                        fileExtension = getFileExtensionFromFilename(fileName);
                        System.out.println("Using original filename from report model: " + fileName);
                    } else {
                        fileName = "document.pdf";
                        fileExtension = "pdf";
                        System.out.println("Original filename not found, defaulting to generic PDF");
                    }

                    if (!ALLOWED_FILE_TYPES.contains(fileExtension.toLowerCase())) {
                        System.out.println("ERROR: File type not allowed for download - returning 400");
                        return ResponseEntity.badRequest().build();
                    }

                    URL url = new URL(cloudinaryUrl);
                    InputStream inputStream = url.openStream();
                    Resource resource = new InputStreamResource(inputStream);

                    MediaType mediaType = getMediaTypeForExtension(fileExtension);

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(mediaType);
                    headers.setContentDispositionFormData("attachment", fileName);
                    headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
                    headers.add("Pragma", "no-cache");
                    headers.add("Expires", "0");

                    System.out.println("SUCCESS: Returning download resource");
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(resource);
                } else {
                    System.out.println("ERROR: No attachments found for download - returning 404");
                    return ResponseEntity.notFound().build();
                }
            } else {
                System.out.println("ERROR: Report not found for download - returning 404");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.out.println("EXCEPTION in downloadReport: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<List<String>> uploadFiles(@RequestParam("files") MultipartFile[] files) {
        try {
            System.out.println("=== FILE UPLOAD DEBUG ===");
            System.out.println("Number of files received: " + files.length);

            List<String> uploadedUrls = new ArrayList<>();
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    String originalFilename = file.getOriginalFilename();
                    System.out.println("Processing file: " + originalFilename);

                    // Validate file type
                    String fileExtension = getFileExtensionFromFilename(originalFilename);
                    System.out.println("File extension: " + fileExtension);

                    if (!ALLOWED_FILE_TYPES.contains(fileExtension.toLowerCase())) {
                        System.out.println("ERROR: File type not allowed: " + fileExtension);
                        return ResponseEntity.badRequest()
                                .body(Arrays.asList("Error: Only PDF, DOC, DOCX, XLS, XLSX files are allowed"));
                    }

                    // Validate file size (10MB limit)
                    System.out.println("File size: " + file.getSize() + " bytes");
                    if (file.getSize() > 10 * 1024 * 1024) {
                        System.out.println("ERROR: File too large");
                        return ResponseEntity.badRequest()
                                .body(Arrays.asList("Error: File size must be less than 10MB"));
                    }

                    Map<String, Object> options = Map.of(
                            "resource_type", "raw",
                            "access_mode", "public",
                            "use_filename", true,
                            "unique_filename", true,
                            "overwrite", false,
                            "folder", "reports");

                    System.out.println("Uploading to Cloudinary...");
                    Map uploadResult = cloudinary.uploader().upload(file.getBytes(), options);
                    String secureUrl = (String) uploadResult.get("secure_url");
                    System.out.println("Upload successful. URL: " + secureUrl);
                    uploadedUrls.add(secureUrl);
                }
            }
            System.out.println("All files uploaded successfully. Total URLs: " + uploadedUrls.size());
            return ResponseEntity.ok(uploadedUrls);
        } catch (IOException e) {
            System.out.println("ERROR in file upload: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Arrays.asList("Error uploading files: " + e.getMessage()));
        }
    }

    private String getFileExtensionFromFilename(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }

    private MediaType getMediaTypeForExtension(String extension) {
        if (extension == null || extension.isEmpty()) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }

        switch (extension.toLowerCase()) {
            case "pdf":
                return MediaType.APPLICATION_PDF;
            case "doc":
                return MediaType.valueOf("application/msword");
            case "docx":
                return MediaType.valueOf("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            case "xls":
            case "xlsx":
                return MediaType.valueOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            default:
                return MediaType.APPLICATION_OCTET_STREAM;
        }
    }
}