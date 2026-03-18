package org.example.crop_d.dto.claim;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.crop_d.enums.DamageType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Claim File Request DTO
 * Used when an agent files a claim on behalf of a farmer
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimFileRequest {
    private Long subscriptionId;
    private BigDecimal claimAmount;
    private DamageType damageType;
    private String damageDescription;
    private LocalDate damageDate;
    private String incidentLocation;
}
