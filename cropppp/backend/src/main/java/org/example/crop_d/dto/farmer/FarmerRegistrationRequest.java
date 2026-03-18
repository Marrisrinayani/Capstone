package org.example.crop_d.dto.farmer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Farmer Registration Request DTO
 * Used when an agent onboards a farmer
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FarmerRegistrationRequest {
    private String email;
    private String password;
    private String fullName;
    private String phone;
    private String aadhaarNumber;
    private String address;
    private BigDecimal landSizeAcres;
}
