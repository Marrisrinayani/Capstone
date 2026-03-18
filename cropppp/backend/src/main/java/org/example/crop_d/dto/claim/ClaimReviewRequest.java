package org.example.crop_d.dto.claim;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Claim Review Request DTO
 * Used when a claims officer reviews a claim
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimReviewRequest {
    private String action; // APPROVE or REJECT
    private BigDecimal approvedAmount;
    private String reviewNotes;
    private String rejectionReason;
}
