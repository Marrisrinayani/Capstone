package org.example.crop_d.repository;

import org.example.crop_d.entity.Claim;
import org.example.crop_d.entity.Policy;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.ClaimStatus;
import org.example.crop_d.enums.DamageType;
import org.example.crop_d.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ClaimRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ClaimRepository claimRepository;

    @Test
    void testClaimQueries() {
        User farmer = User.builder().email("f1@t.com").passwordHash("h").role(UserRole.FARMER).fullName("F1").build();
        User agent = User.builder().email("a1@t.com").passwordHash("h").role(UserRole.AGENT).fullName("A1").build();
        Policy policy = Policy.builder().policyCode("P1").policyName("N1").coverageAmount(BigDecimal.TEN).premiumPercentage(BigDecimal.ONE).build();
        entityManager.persist(farmer);
        entityManager.persist(agent);
        entityManager.persist(policy);

        PolicySubscription sub = PolicySubscription.builder()
                .farmer(farmer).agent(agent).policy(policy)
                .subscriptionDate(LocalDate.now()).startDate(LocalDate.now()).endDate(LocalDate.now().plusYears(1))
                .landSize(BigDecimal.TEN).coverageAmount(BigDecimal.valueOf(1000)).premiumPaid(BigDecimal.ZERO)
                .totalPremium(BigDecimal.valueOf(100)).build();
        entityManager.persist(sub);

        Claim claim = Claim.builder()
                .claimNumber("C123")
                .subscription(sub)
                .farmer(farmer)
                .filedByAgent(agent)
                .claimAmount(BigDecimal.valueOf(500))
                .damageType(DamageType.DROUGHT)
                .damageDescription("Drought")
                .damageDate(LocalDate.now().minusDays(5))
                .status(ClaimStatus.PENDING)
                .build();
        entityManager.persistAndFlush(claim);

        Optional<Claim> found = claimRepository.findByClaimNumber("C123");
        assertThat(found).isPresent();

        List<Claim> byFarmer = claimRepository.findByFarmer(farmer);
        assertThat(byFarmer).hasSize(1);
    }
}
