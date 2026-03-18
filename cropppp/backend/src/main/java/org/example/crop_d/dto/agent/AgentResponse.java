package org.example.crop_d.dto.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Agent Response DTO
 * Returned when querying agent information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentResponse {
    private Long userId;
    private String email;
    private String fullName;
    private String phone;
    private String status;
    private String aadhaarNumber;
    private String address;
    private String territory;
    private Integer experienceYears;
    private LocalDate approvalDate;
    private String approvedByName;
}
