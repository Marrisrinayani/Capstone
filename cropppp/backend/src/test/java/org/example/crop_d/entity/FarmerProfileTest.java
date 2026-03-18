package org.example.crop_d.entity;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FarmerProfileTest {

    @Test
    void testFarmerProfileBuilderAndGetters() {
        User user = new User();
        user.setUserId(1L);
        
        User agent = new User();
        agent.setUserId(2L);

        FarmerProfile profile = FarmerProfile.builder()
                .farmerProfileId(10L)
                .user(user)
                .aadhaarNumber("123456789012")
                .address("123 Farm Lane")
                .landSizeAcres(BigDecimal.valueOf(5.5))
                .agent(agent)
                .onboardedDate(LocalDate.of(2023, 1, 1))
                .build();

        assertNotNull(profile);
        assertEquals(10L, profile.getFarmerProfileId());
        assertEquals(user, profile.getUser());
        assertEquals("123456789012", profile.getAadhaarNumber());
        assertEquals("123 Farm Lane", profile.getAddress());
        assertEquals(BigDecimal.valueOf(5.5), profile.getLandSizeAcres());
        assertEquals(agent, profile.getAgent());
        assertEquals(LocalDate.of(2023, 1, 1), profile.getOnboardedDate());
    }

    @Test
    void testFarmerProfileSetters() {
        FarmerProfile profile = new FarmerProfile();
        profile.setAadhaarNumber("098765432109");
        profile.setAddress("456 Village");

        assertEquals("098765432109", profile.getAadhaarNumber());
        assertEquals("456 Village", profile.getAddress());
    }
}
