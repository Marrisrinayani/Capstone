package org.example.crop_d.dto.claim;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.crop_d.enums.DocumentType;

import java.time.LocalDateTime;

/**
 * Claim Document Response DTO
 * Used to return claim document information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimDocumentResponse {
    private Long documentId;
    private Long claimId;
    private DocumentType documentType;
    private String documentName;
    private String documentUrl;
    private Long fileSize;
    private String uploadedByName;
    private LocalDateTime uploadedAt;
    private String downloadUrl;
}