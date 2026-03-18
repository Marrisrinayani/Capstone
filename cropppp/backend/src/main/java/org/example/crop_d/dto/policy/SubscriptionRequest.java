package org.example.crop_d.dto.policy;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Subscription Request DTO
 * Used when an agent sells a policy to a farmer
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequest {
    private Long farmerId;
    private Long policyId;
    private java.math.BigDecimal landArea;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer numberOfInstallments;
    private String installmentType;
}
