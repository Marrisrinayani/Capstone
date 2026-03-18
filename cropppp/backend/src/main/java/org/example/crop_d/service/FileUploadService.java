package org.example.crop_d.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * File Upload Service
 * Handles file uploads for claims and other documents
 */
@Service
@Slf4j
public class FileUploadService {

    @Value("${app.upload.dir:./www/uploads}")
    private String uploadDir;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".pdf", ".doc", ".docx"};

    /**
     * Upload a file for a claim
     */
    public String uploadClaimDocument(MultipartFile file, Long claimId) throws IOException {
        validateFile(file);
        
        // Create directory structure: uploads/claims/YYYY/MM/
        LocalDateTime now = LocalDateTime.now();
        String yearMonth = now.format(DateTimeFormatter.ofPattern("yyyy/MM"));
        Path claimDir = Paths.get(uploadDir, "claims", yearMonth);
        Files.createDirectories(claimDir);
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String uniqueFilename = String.format("claim_%d_%s_%s%s", 
            claimId, 
            now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")),
            UUID.randomUUID().toString().substring(0, 8),
            extension
        );
        
        // Save file
        Path filePath = claimDir.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Return relative path for storage in database
        String relativePath = String.format("claims/%s/%s", yearMonth, uniqueFilename);
        log.info("Uploaded claim document: {} (size: {} bytes)", relativePath, file.getSize());
        
        return relativePath;
    }

    /**
     * Get the full file path for serving files
     */
    public Path getFilePath(String relativePath) {
        return Paths.get(uploadDir, relativePath);
    }

    /**
     * Check if file exists
     */
    public boolean fileExists(String relativePath) {
        return Files.exists(getFilePath(relativePath));
    }

    /**
     * Delete a file
     */
    public boolean deleteFile(String relativePath) {
        try {
            Path filePath = getFilePath(relativePath);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("Error deleting file: {}", relativePath, e);
            return false;
        }
    }

    /**
     * Validate uploaded file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum limit of 10MB");
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null || filename.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid filename");
        }
        
        String extension = getFileExtension(filename).toLowerCase();
        boolean isAllowed = false;
        for (String allowedExt : ALLOWED_EXTENSIONS) {
            if (extension.equals(allowedExt)) {
                isAllowed = true;
                break;
            }
        }
        
        if (!isAllowed) {
            throw new IllegalArgumentException("File type not allowed. Allowed types: jpg, jpeg, png, pdf, doc, docx");
        }
    }

    /**
     * Get file extension from filename
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf('.') == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.'));
    }
}