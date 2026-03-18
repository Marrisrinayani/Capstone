package org.example.crop_d.dto.policy;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Subscription Response DTO
 * Returned when querying subscription information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionResponse {
    private Long subscriptionId;
    private Long farmerId;
    private String farmerName;
    private Long policyId;
    private String policyName;
    private String policyCode;
    private String cropType;
    private java.math.BigDecimal landSize;
    private BigDecimal coverageAmount;
    private Long agentId;
    private String agentName;
    private LocalDate subscriptionDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal premiumPaid;
    private BigDecimal totalPremium;
    private Integer numberOfInstallments;
    private String installmentType;
    private String paymentStatus;
    private String status;
    
    // Installment-specific fields
    private Integer paidInstallments;
    private BigDecimal nextInstallmentAmount;
    private LocalDate nextInstallmentDueDate;
    private boolean allInstallmentsPaid;
    private BigDecimal installmentAmount;
}
