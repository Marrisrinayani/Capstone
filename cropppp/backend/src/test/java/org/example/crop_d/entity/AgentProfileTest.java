package org.example.crop_d.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AgentProfileTest {

    @Test
    void testAgentProfileBuilderAndGetters() {
        User user = new User();
        user.setUserId(1L);

        AgentProfile profile = AgentProfile.builder()
                .agentProfileId(5L)
                .user(user)
                .aadhaarNumber("999988887777")
                .address("Agent Office 1")
                .territory("North Region")
                .experienceYears(5)
                .approvalDate(LocalDate.of(2022, 5, 10))
                .build();

        assertNotNull(profile);
        assertEquals(5L, profile.getAgentProfileId());
        assertEquals(user, profile.getUser());
        assertEquals("999988887777", profile.getAadhaarNumber());
        assertEquals("Agent Office 1", profile.getAddress());
        assertEquals("North Region", profile.getTerritory());
        assertEquals(5, profile.getExperienceYears());
        assertEquals(LocalDate.of(2022, 5, 10), profile.getApprovalDate());
    }

    @Test
    void testAgentProfileSetters() {
        AgentProfile profile = new AgentProfile();
        profile.setTerritory("South Region");
        profile.setExperienceYears(10);

        assertEquals("South Region", profile.getTerritory());
        assertEquals(10, profile.getExperienceYears());
    }
}
