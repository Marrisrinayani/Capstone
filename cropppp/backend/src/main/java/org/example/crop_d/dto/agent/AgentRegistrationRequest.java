package org.example.crop_d.dto.agent;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Agent Registration Request DTO
 * Used when an agent applies to work with the company
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgentRegistrationRequest {
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private String aadhaarNumber;
    private String address;
    private String territory;
    private Integer experienceYears;
}
