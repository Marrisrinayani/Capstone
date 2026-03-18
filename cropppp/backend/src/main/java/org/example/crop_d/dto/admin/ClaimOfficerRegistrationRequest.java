package org.example.crop_d.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Claim Officer Registration Request DTO
 * Used by admin to register new claim officers
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClaimOfficerRegistrationRequest {
    private String email;
    private String password;
    private String fullName;
    private String phone;
}
