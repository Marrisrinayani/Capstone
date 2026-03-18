package org.example.crop_d.dto.policy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Policy Response DTO
 * Returned when querying policy information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyResponse {
    private Long policyId;
    private String policyCode;
    private String policyName;
    private String cropType;
    private BigDecimal coverageAmount;
    private BigDecimal premiumPercentage;
    private String description;
    private String termsConditions;
    private Boolean isActive;
}
