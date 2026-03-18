package org.example.crop_d.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.claim.ClaimDocumentResponse;
import org.example.crop_d.dto.claim.ClaimFileRequest;
import org.example.crop_d.dto.claim.ClaimResponse;
import org.example.crop_d.dto.claim.ClaimReviewRequest;
import org.example.crop_d.enums.ClaimStatus;
import org.example.crop_d.enums.DocumentType;
import org.example.crop_d.security.SecurityUtils;
import org.example.crop_d.service.ClaimService;
import org.example.crop_d.service.FileUploadService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Claim Controller
 * Unified controller for all claim operations with role-based method access
 */
@RestController
@RequestMapping("/api/v1/claims")
@RequiredArgsConstructor
@Tag(name = "Claims", description = "Claim management endpoints for all roles")
@SecurityRequirement(name = "Bearer Authentication")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class ClaimController {

    private final ClaimService claimService;
    private final SecurityUtils securityUtils;
    private final FileUploadService fileUploadService;

    // ==================== CLAIM FILING (AGENT) ====================

    @PostMapping
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER')")
    @Operation(summary = "File claim", description = "File insurance claim for farmer (Agent/Farmer)")
    public ResponseEntity<ClaimResponse> fileClaim(@RequestBody ClaimFileRequest request) {
        Long initiatorId = securityUtils.getCurrentUserId();
        ClaimResponse response = claimService.fileClaim(request, initiatorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/agent")
    @PreAuthorize("hasRole('AGENT')")
    @Operation(summary = "Get agent's claims", description = "Get all claims filed by logged-in agent (Agent only)")
    public ResponseEntity<List<ClaimResponse>> getAgentClaims() {
        Long agentId = securityUtils.getCurrentUserId();
        List<ClaimResponse> claims = claimService.getAgentClaims(agentId);
        return ResponseEntity.ok(claims);
    }

    // ==================== CLAIM REVIEW (CLAIM OFFICER) ====================

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('CLAIM_OFFICER', 'ADMIN')")
    @Operation(summary = "Get pending claims", description = "Get claims pending review (Claim Officer specific / Admin all)")
    public ResponseEntity<List<ClaimResponse>> getPendingClaims() {
        Long initiatorId = securityUtils.getCurrentUserId();
        List<ClaimResponse> claims = claimService.getPendingClaims(initiatorId);
        return ResponseEntity.ok(claims);
    }

    @PutMapping("/{claimId}/review")
    @PreAuthorize("hasRole('CLAIM_OFFICER')")
    @Operation(summary = "Review claim", description = "Mark claim as under review (Claim Officer only)")
    public ResponseEntity<ClaimResponse> reviewClaim(
            @PathVariable Long claimId,
            @RequestBody ClaimReviewRequest request) {
        Long officerId = securityUtils.getCurrentUserId();
        ClaimResponse response = claimService.reviewClaim(claimId, request, officerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{claimId}/approve")
    @PreAuthorize("hasRole('CLAIM_OFFICER')")
    @Operation(summary = "Approve claim", description = "Approve claim and process payment (Claim Officer only)")
    public ResponseEntity<ClaimResponse> approveClaim(
            @PathVariable Long claimId,
            @RequestBody ClaimReviewRequest request) {
        Long officerId = securityUtils.getCurrentUserId();
        ClaimResponse response = claimService.approveClaim(claimId, request, officerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{claimId}/reject")
    @PreAuthorize("hasRole('CLAIM_OFFICER')")
    @Operation(summary = "Reject claim", description = "Reject claim with reason (Claim Officer only)")
    public ResponseEntity<ClaimResponse> rejectClaim(
            @PathVariable Long claimId,
            @RequestBody ClaimReviewRequest request) {
        Long officerId = securityUtils.getCurrentUserId();
        ClaimResponse response = claimService.rejectClaim(claimId, request, officerId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{claimId}/assign/{officerId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign claim", description = "Assign claim to a specific officer (Admin only)")
    public ResponseEntity<ClaimResponse> assignClaim(
            @PathVariable Long claimId,
            @PathVariable Long officerId) {
        Long adminId = securityUtils.getCurrentUserId();
        ClaimResponse response = claimService.assignClaim(claimId, officerId, adminId);
        return ResponseEntity.ok(response);
    }

    // ==================== CLAIM QUERIES (MULTIPLE ROLES) ====================

    @GetMapping("/{claimId}")
    @PreAuthorize("hasAnyRole('CLAIM_OFFICER', 'ADMIN', 'AGENT')")
    @Operation(summary = "Get claim by ID", description = "Get detailed claim information (Claim Officer/Admin/Agent)")
    public ResponseEntity<ClaimResponse> getClaimById(@PathVariable Long claimId) {
        ClaimResponse claim = claimService.getClaimById(claimId);
        return ResponseEntity.ok(claim);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('CLAIM_OFFICER', 'ADMIN')")
    @Operation(summary = "Get claims by status", description = "Get claims filtered by status (Claim Officer/Admin)")
    public ResponseEntity<List<ClaimResponse>> getClaimsByStatus(@PathVariable ClaimStatus status) {
        Long initiatorId = securityUtils.getCurrentUserId();
        List<ClaimResponse> claims = claimService.getClaimsByStatus(status, initiatorId);
        return ResponseEntity.ok(claims);
    }

    @GetMapping("/farmer/{farmerId}")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN', 'CLAIM_OFFICER', 'FARMER')")
    @Operation(summary = "Get farmer's claims", description = "Get all claims for a specific farmer (Agent/Admin/Claim Officer/Farmer)")
    public ResponseEntity<List<ClaimResponse>> getFarmerClaims(@PathVariable Long farmerId) {
        List<ClaimResponse> claims = claimService.getFarmerClaims(farmerId);
        return ResponseEntity.ok(claims);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLAIM_OFFICER')")
    @Operation(summary = "Get all claims", description = "Get all claims in the system (Admin/Claim Officer)")
    public ResponseEntity<List<ClaimResponse>> getAllClaims() {
        Long initiatorId = securityUtils.getCurrentUserId();
        List<ClaimResponse> claims = claimService.getClaimsByStatus(null, initiatorId);
        return ResponseEntity.ok(claims);
    }

    // ==================== DOCUMENT UPLOAD ENDPOINTS ====================

    @PostMapping("/with-documents")
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER')")
    @Operation(summary = "File claim with documents", description = "File insurance claim with supporting documents")
    public ResponseEntity<ClaimResponse> fileClaimWithDocuments(
            @RequestPart("claim") ClaimFileRequest request,
            @RequestPart(value = "documents", required = false) List<MultipartFile> documents,
            @RequestParam(value = "documentTypes", required = false) List<DocumentType> documentTypes) {
        Long initiatorId = securityUtils.getCurrentUserId();
        ClaimResponse response = claimService.fileClaimWithDocuments(request, initiatorId, documents, documentTypes);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{claimId}/documents")
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER', 'CLAIM_OFFICER')")
    @Operation(summary = "Upload documents to existing claim", description = "Upload additional documents to an existing claim")
    public ResponseEntity<List<ClaimDocumentResponse>> uploadClaimDocuments(
            @PathVariable Long claimId,
            @RequestPart("documents") List<MultipartFile> documents,
            @RequestParam(value = "documentTypes", required = false) List<DocumentType> documentTypes) {
        Long uploaderId = securityUtils.getCurrentUserId();
        List<ClaimDocumentResponse> uploadedDocuments = claimService.uploadClaimDocuments(claimId, documents, documentTypes, uploaderId);
        return ResponseEntity.status(HttpStatus.CREATED).body(uploadedDocuments);
    }

    @GetMapping("/{claimId}/documents")
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER', 'CLAIM_OFFICER', 'ADMIN')")
    @Operation(summary = "Get claim documents", description = "Get all documents for a specific claim")
    public ResponseEntity<List<ClaimDocumentResponse>> getClaimDocuments(@PathVariable Long claimId) {
        List<ClaimDocumentResponse> documents = claimService.getClaimDocuments(claimId);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/documents/{documentId}/download")
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER', 'CLAIM_OFFICER', 'ADMIN')")
    @Operation(summary = "Download claim document", description = "Download a specific claim document")
    public ResponseEntity<Resource> downloadClaimDocument(@PathVariable Long documentId) {
        try {
            // Get document info directly from service
            ClaimDocumentResponse document = claimService.getDocumentById(documentId);

            // Get file path
            Path filePath = fileUploadService.getFilePath(document.getDocumentUrl());
            
            if (!fileUploadService.fileExists(document.getDocumentUrl())) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            
            // Determine content type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getDocumentName() + "\"")
                    .body(resource);
                    
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/documents/{documentId}/view")
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER', 'CLAIM_OFFICER', 'ADMIN')")
    @Operation(summary = "View claim document", description = "View a specific claim document inline")
    public ResponseEntity<Resource> viewClaimDocument(@PathVariable Long documentId) {
        try {
            // Get document info directly from service
            ClaimDocumentResponse document = claimService.getDocumentById(documentId);

            // Get file path
            Path filePath = fileUploadService.getFilePath(document.getDocumentUrl());
            
            if (!fileUploadService.fileExists(document.getDocumentUrl())) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            
            // Determine content type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getDocumentName() + "\"")
                    .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                    .header(HttpHeaders.PRAGMA, "no-cache")
                    .header(HttpHeaders.EXPIRES, "0")
                    .body(resource);
                    
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
