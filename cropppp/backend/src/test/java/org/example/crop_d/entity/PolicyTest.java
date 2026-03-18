package org.example.crop_d.entity;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PolicyTest {

    @Test
    void testPolicyBuilderAndGetters() {
        User admin = User.builder().userId(1L).build();

        Policy policy = Policy.builder()
                .policyId(100L)
                .policyCode("POL-WHEAT-01")
                .policyName("Winter Wheat Protection")
                .cropType("Wheat")
                .coverageAmount(BigDecimal.valueOf(100000.00))
                .premiumPercentage(BigDecimal.valueOf(5.0))
                .description("Coverage against frost")
                .termsConditions("Must plant by Nov 1")
                .isActive(true)
                .createdBy(admin)
                .build();

        assertNotNull(policy);
        assertEquals(100L, policy.getPolicyId());
        assertEquals("POL-WHEAT-01", policy.getPolicyCode());
        assertEquals("Winter Wheat Protection", policy.getPolicyName());
        assertEquals("Wheat", policy.getCropType());
        assertEquals(0, BigDecimal.valueOf(100000.00).compareTo(policy.getCoverageAmount()));
        assertEquals(0, BigDecimal.valueOf(5.0).compareTo(policy.getPremiumPercentage()));
        assertEquals("Coverage against frost", policy.getDescription());
        assertEquals("Must plant by Nov 1", policy.getTermsConditions());
        assertTrue(policy.getIsActive());
        assertEquals(admin, policy.getCreatedBy());
    }

    @Test
    void testPolicyDefaultActive() {
        Policy policy = Policy.builder().policyCode("TEST").build();
        assertTrue(policy.getIsActive());
    }
}
