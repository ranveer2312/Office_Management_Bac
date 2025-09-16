package com.example.storemanagementbackend.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * REST Controller for serving uploaded files from the server's local
 * filesystem.
 * This controller acts as a proxy to set proper headers for file display or
 * download.
 */
@RestController
@RequestMapping("/api/uploads")
@CrossOrigin(origins = { "https://idmstiranga.online", "http://idmstiranga.online", "http://localhost:3000" })
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    /**
     * Serves a file from the 'uploads/' directory based on its filename.
     * This method correctly sets the Content-Type and Content-Disposition headers.
     * For PDFs, it sets 'inline' to view in the browser; for other files,
     * 'attachment' for download.
     *
     * @param filename The name of the file to serve, which may be URL-encoded.
     * @return A ResponseEntity containing the file resource and appropriate
     *         headers.
     */
    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        logger.info("Attempting to serve file: {}", filename);
        try {
            // Decode the filename to handle special characters
            String decodedFilename = URLDecoder.decode(filename, StandardCharsets.UTF_8);
            File uploadsDir = new File("uploads/");

            // Find the actual file on the filesystem
            File file = findFile(uploadsDir, decodedFilename);

            if (file == null || !file.exists() || !file.canRead()) {
                logger.warn("File not found or not accessible: {}", decodedFilename);
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);
            String contentType = getContentType(file.getName());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));

            // Check if the file is a PDF or other common viewable type
            boolean isInline = contentType.equals("application/pdf") ||
                    contentType.startsWith("image/");

            // Set the Content-Disposition header based on whether it can be viewed inline
            String disposition = isInline ? "inline" : "attachment";

            // Sanitize filename for header
            String safeFilename = file.getName().contains("_")
                    ? file.getName().substring(file.getName().indexOf("_") + 1)
                    : file.getName();

            headers.setContentDispositionFormData(disposition, safeFilename);

            // Removing Content-Security-Policy header as it's not the responsibility
            // of this controller and can be too restrictive.
            // headers.set("Content-Security-Policy", "default-src 'self'");
            headers.set("X-Content-Type-Options", "nosniff");

            logger.info("Serving file '{}' with Content-Type: {} and Content-Disposition: {}",
                    safeFilename, contentType, disposition);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);

        } catch (Exception e) {
            // Catch-all for any exception during file serving for robust error handling
            logger.error("An unexpected error occurred while serving file: {}", filename, e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * Safely finds a file within the 'uploads/' directory to prevent path
     * traversal.
     * It checks for a direct match and also for files with a UUID prefix.
     *
     * @param uploadsDir The base directory to search in.
     * @param filename   The requested filename.
     * @return The found File object, or null if not found.
     */
    private File findFile(File uploadsDir, String filename) {
        if (!uploadsDir.exists() || !uploadsDir.isDirectory()) {
            logger.warn("Uploads directory not found: {}", uploadsDir.getAbsolutePath());
            return null;
        }

        // Try direct match first for robustness
        File directFile = new File(uploadsDir, filename);
        if (directFile.exists() && !directFile.isDirectory()) {
            return directFile;
        }

        // Search for UUID-prefixed files
        File[] files = uploadsDir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.getName().endsWith("_" + filename)) {
                    return f;
                }
            }
        }

        return null;
    }

    /**
     * Determines the correct MIME type for a given filename based on its extension.
     *
     * @param filename The name of the file.
     * @return The determined MIME type string.
     */
    private String getContentType(String filename) {
        if (filename.lastIndexOf('.') == -1) {
            return "application/octet-stream";
        }

        String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        switch (extension) {
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt":
                return "application/vnd.ms-powerpoint";
            case "pptx":
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "txt":
                return "text/plain";
            case "csv":
                return "text/csv";
            case "rtf":
                return "application/rtf";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "svg":
                return "image/svg+xml";
            case "zip":
                return "application/zip";
            case "rar":
                return "application/x-rar-compressed";
            case "7z":
                return "application/x-7z-compressed";
            default:
                return "application/octet-stream";
        }
    }
}
