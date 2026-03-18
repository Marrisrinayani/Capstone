package org.example.crop_d.dto.policy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Policy Request DTO
 * Used for creating and updating policies
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PolicyRequest {
    private String policyCode;
    private String policyName;
    private String cropType;
    private BigDecimal coverageAmount;
    private BigDecimal premiumPercentage;
    private String description;
    private String termsConditions;
}
