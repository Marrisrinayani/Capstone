package org.example.crop_d.repository;

import org.example.crop_d.entity.Installment;
import org.example.crop_d.entity.Policy;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.InstallmentStatus;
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
class InstallmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private InstallmentRepository installmentRepository;

    @Test
    void testInstallmentQueries() {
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

        Installment i1 = Installment.builder().subscription(sub).installmentNumber(1).amount(BigDecimal.valueOf(50)).dueDate(LocalDate.now().minusDays(10)).status(InstallmentStatus.PAID).build();
        Installment i2 = Installment.builder().subscription(sub).installmentNumber(2).amount(BigDecimal.valueOf(50)).dueDate(LocalDate.now().plusDays(10)).status(InstallmentStatus.PENDING).build();
        entityManager.persist(i1);
        entityManager.persist(i2);
        entityManager.flush();

        List<Installment> ordered = installmentRepository.findBySubscriptionOrderByInstallmentNumber(sub);
        assertThat(ordered).hasSize(2);
        assertThat(ordered.get(0).getInstallmentNumber()).isEqualTo(1);

        Optional<Installment> nextPending = installmentRepository.findNextPendingInstallment(sub);
        assertThat(nextPending).isPresent();
        assertThat(nextPending.get().getInstallmentNumber()).isEqualTo(2);

        Long paidCount = installmentRepository.countPaidInstallments(sub);
        assertThat(paidCount).isEqualTo(1L);

        BigDecimal paidAmount = installmentRepository.sumPaidAmount(sub);
        assertThat(paidAmount).isEqualByComparingTo(BigDecimal.valueOf(50));
        
        List<Installment> overdue = installmentRepository.findByDueDateBeforeAndStatus(LocalDate.now(), InstallmentStatus.PENDING);
        assertThat(overdue).isEmpty(); // i1 is PAID, i2 is due in future
    }
}
