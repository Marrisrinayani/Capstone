package org.example.crop_d.repository;

import org.example.crop_d.entity.AgentProfile;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AgentProfileRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AgentProfileRepository agentProfileRepository;

    @Test
    void testFindByUser() {
        User agentUser = User.builder().email("agent@test.com").passwordHash("h").role(UserRole.AGENT).fullName("Agent Smith").build();
        entityManager.persist(agentUser);

        AgentProfile profile = AgentProfile.builder()
                .user(agentUser)
                .territory("North Zone")
                .experienceYears(10)
                .build();
        entityManager.persistAndFlush(profile);

        Optional<AgentProfile> found = agentProfileRepository.findByUser(agentUser);
        assertThat(found).isPresent();
        assertThat(found.get().getTerritory()).isEqualTo("North Zone");

        Optional<AgentProfile> foundById = agentProfileRepository.findByUser_UserId(agentUser.getUserId());
        assertThat(foundById).isPresent();
    }
}
