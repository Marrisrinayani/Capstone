package org.example.crop_d.repository;

import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Test
    void testFindByEmail() {
        User user = User.builder()
                .email("test@farmer.com")
                .passwordHash("hash")
                .role(UserRole.FARMER)
                .status(UserStatus.ACTIVE)
                .fullName("Test Farmer")
                .phone("1234567890")
                .build();
        entityManager.persistAndFlush(user);

        Optional<User> found = userRepository.findByEmail("test@farmer.com");
        assertThat(found).isPresent();
        assertThat(found.get().getFullName()).isEqualTo("Test Farmer");
    }

    @Test
    void testExistsByEmail() {
        User user = User.builder().email("admin@test.com").passwordHash("hash").role(UserRole.ADMIN).fullName("Admin").build();
        entityManager.persistAndFlush(user);

        assertThat(userRepository.existsByEmail("admin@test.com")).isTrue();
        assertThat(userRepository.existsByEmail("nonexistent@test.com")).isFalse();
    }

    @Test
    void testFindByRoleAndStatus() {
        User user1 = User.builder().email("u1@test.com").passwordHash("h").role(UserRole.AGENT).status(UserStatus.ACTIVE).fullName("U1").build();
        User user2 = User.builder().email("u2@test.com").passwordHash("h").role(UserRole.AGENT).status(UserStatus.INACTIVE).fullName("U2").build();
        User user3 = User.builder().email("u3@test.com").passwordHash("h").role(UserRole.FARMER).status(UserStatus.ACTIVE).fullName("U3").build();
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.persist(user3);
        entityManager.flush();

        List<User> activeAgents = userRepository.findByRoleAndStatus(UserRole.AGENT, UserStatus.ACTIVE);
        assertThat(activeAgents).hasSize(1);
        assertThat(activeAgents.get(0).getEmail()).isEqualTo("u1@test.com");
        
        List<User> agents = userRepository.findByRole(UserRole.AGENT);
        assertThat(agents).hasSize(2);
    }
}
