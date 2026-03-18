package org.example.crop_d.repository;

import org.example.crop_d.entity.Policy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PolicyRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PolicyRepository policyRepository;

    @Test
    void testFindByPolicyCode() {
        Policy policy = Policy.builder()
                .policyCode("POL-WHEAT")
                .policyName("Wheat Protection")
                .coverageAmount(BigDecimal.valueOf(10000))
                .premiumPercentage(BigDecimal.valueOf(5))
                .build();
        entityManager.persistAndFlush(policy);

        Optional<Policy> found = policyRepository.findByPolicyCode("POL-WHEAT");
        assertThat(found).isPresent();
        assertThat(found.get().getPolicyName()).isEqualTo("Wheat Protection");
    }

    @Test
    void testFindByIsActiveAndCropType() {
        Policy policy1 = Policy.builder().policyCode("P1").policyName("N1").coverageAmount(BigDecimal.TEN).premiumPercentage(BigDecimal.ONE).isActive(true).cropType("RICE").build();
        Policy policy2 = Policy.builder().policyCode("P2").policyName("N2").coverageAmount(BigDecimal.TEN).premiumPercentage(BigDecimal.ONE).isActive(false).cropType("WHEAT").build();
        entityManager.persist(policy1);
        entityManager.persist(policy2);
        entityManager.flush();

        List<Policy> activePolicies = policyRepository.findByIsActive(true);
        assertThat(activePolicies).hasSize(1);
        assertThat(activePolicies.get(0).getPolicyCode()).isEqualTo("P1");

        List<Policy> ricePolicies = policyRepository.findByCropType("RICE");
        assertThat(ricePolicies).hasSize(1);
    }
}
