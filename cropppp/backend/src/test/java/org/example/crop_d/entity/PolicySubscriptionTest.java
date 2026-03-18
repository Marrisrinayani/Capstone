package org.example.crop_d.entity;

import org.example.crop_d.enums.InstallmentType;
import org.example.crop_d.enums.PaymentStatus;
import org.example.crop_d.enums.SubscriptionStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PolicySubscriptionTest {

    @Test
    void testPolicySubscriptionBuilderAndGetters() {
        User farmer = User.builder().userId(1L).build();
        User agent = User.builder().userId(2L).build();
        Policy policy = Policy.builder().policyId(10L).build();

        PolicySubscription subscription = PolicySubscription.builder()
                .subscriptionId(500L)
                .farmer(farmer)
                .agent(agent)
                .policy(policy)
                .subscriptionDate(LocalDate.now())
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusYears(1))
                .landSize(BigDecimal.valueOf(10.5))
                .coverageAmount(BigDecimal.valueOf(500000))
                .premiumPaid(BigDecimal.valueOf(10000))
                .totalPremium(BigDecimal.valueOf(25000))
                .numberOfInstallments(2)
                .installmentType(InstallmentType.CROP_SEASON)
                .paymentStatus(PaymentStatus.PARTIAL)
                .status(SubscriptionStatus.ACTIVE)
                .build();

        assertNotNull(subscription);
        assertEquals(500L, subscription.getSubscriptionId());
        assertEquals(farmer, subscription.getFarmer());
        assertEquals(agent, subscription.getAgent());
        assertEquals(policy, subscription.getPolicy());
        assertEquals(0, BigDecimal.valueOf(10.5).compareTo(subscription.getLandSize()));
        assertEquals(0, BigDecimal.valueOf(500000).compareTo(subscription.getCoverageAmount()));
        assertEquals(0, BigDecimal.valueOf(10000).compareTo(subscription.getPremiumPaid()));
        assertEquals(0, BigDecimal.valueOf(25000).compareTo(subscription.getTotalPremium()));
        assertEquals(2, subscription.getNumberOfInstallments());
        assertEquals(InstallmentType.CROP_SEASON, subscription.getInstallmentType());
        assertEquals(PaymentStatus.PARTIAL, subscription.getPaymentStatus());
        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
    }

    @Test
    void testPolicySubscriptionDefaults() {
        PolicySubscription sub = PolicySubscription.builder().build();
        assertEquals(1, sub.getNumberOfInstallments());
        assertEquals(PaymentStatus.PENDING, sub.getPaymentStatus());
        assertEquals(SubscriptionStatus.ACTIVE, sub.getStatus());
    }
}
