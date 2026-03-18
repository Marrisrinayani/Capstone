package org.example.crop_d.dto.claim;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Claim Response DTO
 * Returned when querying claim information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimResponse {
    private Long claimId;
    private String claimNumber;
    private Long subscriptionId;
    private String policyName;
    private Long farmerId;
    private String farmerName;
    private Long filedByAgentId;
    private String filedByAgentName;
    private BigDecimal claimAmount;
    private String damageType;
    private String damageDescription;
    private LocalDate damageDate;
    private String incidentLocation;
    private LocalDateTime filedDate;
    private String status;
    private String reviewedBy;
    private LocalDateTime reviewedDate;
    private String reviewNotes;
    private String rejectionReason;
    private BigDecimal approvedAmount;
    private LocalDate paymentDate;
    private String paymentReference;
    private Long assignedOfficerId;
    private String assignedOfficerName;
    private List<ClaimDocumentResponse> documents;
    private int documentCount;
}
