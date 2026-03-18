package org.example.crop_d.repository;

import org.example.crop_d.entity.*;
import org.example.crop_d.enums.DamageType;
import org.example.crop_d.enums.DocumentType;
import org.example.crop_d.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ClaimDocumentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ClaimDocumentRepository documentRepository;

    @Test
    void testDocumentQueries() {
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
                .build();
        entityManager.persist(claim);

        ClaimDocument doc = ClaimDocument.builder()
                .claim(claim)
                .documentType(DocumentType.DAMAGE_PHOTO)
                .documentName("photo.jpg")
                .documentUrl("/url")
                .uploadedBy(agent)
                .build();
        entityManager.persistAndFlush(doc);

        List<ClaimDocument> docs = documentRepository.findByClaimOrderByUploadedAtDesc(claim);
        assertThat(docs).hasSize(1);
        
        long count = documentRepository.countByClaimClaimId(claim.getClaimId());
        assertThat(count).isEqualTo(1L);
    }
}
