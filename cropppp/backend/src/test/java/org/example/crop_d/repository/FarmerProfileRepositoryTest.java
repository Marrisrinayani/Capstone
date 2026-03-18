package org.example.crop_d.repository;

import org.example.crop_d.entity.FarmerProfile;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class FarmerProfileRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FarmerProfileRepository farmerProfileRepository;

    @Test
    void testFindByUser() {
        User farmerUser = User.builder().email("f1@test.com").passwordHash("h").role(UserRole.FARMER).fullName("F1").build();
        entityManager.persist(farmerUser);

        FarmerProfile profile = FarmerProfile.builder()
                .user(farmerUser)
                .aadhaarNumber("111122223333")
                .landSizeAcres(BigDecimal.TEN)
                .build();
        entityManager.persistAndFlush(profile);

        Optional<FarmerProfile> found = farmerProfileRepository.findByUser(farmerUser);
        assertThat(found).isPresent();
        assertThat(found.get().getAadhaarNumber()).isEqualTo("111122223333");

        Optional<FarmerProfile> foundById = farmerProfileRepository.findByUser_UserId(farmerUser.getUserId());
        assertThat(foundById).isPresent();
    }

    @Test
    void testFindByAgent() {
        User farmerUser = User.builder().email("f1@t.com").passwordHash("h").role(UserRole.FARMER).fullName("F1").build();
        User agentUser = User.builder().email("a1@t.com").passwordHash("h").role(UserRole.AGENT).fullName("A1").build();
        entityManager.persist(farmerUser);
        entityManager.persist(agentUser);

        FarmerProfile profile = FarmerProfile.builder()
                .user(farmerUser)
                .agent(agentUser)
                .build();
        entityManager.persistAndFlush(profile);

        List<FarmerProfile> byAgent = farmerProfileRepository.findByAgent(agentUser);
        assertThat(byAgent).hasSize(1);

        long count = farmerProfileRepository.countByAgent_UserId(agentUser.getUserId());
        assertThat(count).isEqualTo(1L);
    }
}
