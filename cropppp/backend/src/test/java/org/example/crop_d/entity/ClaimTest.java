package org.example.crop_d.entity;

import org.example.crop_d.enums.ClaimStatus;
import org.example.crop_d.enums.DamageType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ClaimTest {

    @Test
    void testClaimBuilderAndGetters() {
        User farmer = User.builder().userId(1L).build();
        User agent = User.builder().userId(2L).build();
        PolicySubscription sub = PolicySubscription.builder().subscriptionId(10L).build();

        Claim claim = Claim.builder()
                .claimId(100L)
                .claimNumber("CLM-2023-001")
                .subscription(sub)
                .farmer(farmer)
                .filedByAgent(agent)
                .claimAmount(BigDecimal.valueOf(25000))
                .damageType(DamageType.DROUGHT)
                .damageDescription("Severe drought in sector A")
                .damageDate(LocalDate.of(2023, 7, 15))
                .incidentLocation("Field 42")
                .status(ClaimStatus.APPROVED)
                .approvedAmount(BigDecimal.valueOf(20000))
                .build();

        assertNotNull(claim);
        assertEquals(100L, claim.getClaimId());
        assertEquals("CLM-2023-001", claim.getClaimNumber());
        assertEquals(sub, claim.getSubscription());
        assertEquals(farmer, claim.getFarmer());
        assertEquals(agent, claim.getFiledByAgent());
        assertEquals(0, BigDecimal.valueOf(25000).compareTo(claim.getClaimAmount()));
        assertEquals(DamageType.DROUGHT, claim.getDamageType());
        assertEquals("Severe drought in sector A", claim.getDamageDescription());
        assertEquals(LocalDate.of(2023, 7, 15), claim.getDamageDate());
        assertEquals("Field 42", claim.getIncidentLocation());
        assertEquals(ClaimStatus.APPROVED, claim.getStatus());
        assertEquals(0, BigDecimal.valueOf(20000).compareTo(claim.getApprovedAmount()));
        assertNotNull(claim.getDocuments()); // Builder default
    }

    @Test
    void testClaimDefaults() {
        Claim claim = Claim.builder().build();
        assertEquals(ClaimStatus.PENDING, claim.getStatus());
        assertNotNull(claim.getDocuments());
    }
}
