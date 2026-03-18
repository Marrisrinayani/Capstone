package org.example.crop_d.dto.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Farmer Response DTO
 * Returned when querying farmer information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerResponse {
    private Long userId;
    private String email;
    private String fullName;
    private String phone;
    private String aadhaarNumber;
    private String address;
    private BigDecimal landSizeAcres;
    private Long assignedAgentId;
    private String assignedAgentName;
    private LocalDate onboardedDate;
    private String onboardedByName;
    private Integer activePolicyCount;
    private BigDecimal totalPremium;
}
