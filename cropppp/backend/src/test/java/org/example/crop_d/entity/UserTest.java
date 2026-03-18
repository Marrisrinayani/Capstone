package org.example.crop_d.entity;

import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserBuilderAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        
        User user = User.builder()
                .userId(1L)
                .email("test@example.com")
                .passwordHash("hashed_password")
                .role(UserRole.FARMER)
                .status(UserStatus.ACTIVE)
                .fullName("John Doe")
                .phone("1234567890")
                .createdAt(now)
                .updatedAt(now)
                .build();

        assertNotNull(user);
        assertEquals(1L, user.getUserId());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("hashed_password", user.getPasswordHash());
        assertEquals(UserRole.FARMER, user.getRole());
        assertEquals(UserStatus.ACTIVE, user.getStatus());
        assertEquals("John Doe", user.getFullName());
        assertEquals("1234567890", user.getPhone());
        assertEquals(now, user.getCreatedAt());
        assertEquals(now, user.getUpdatedAt());
    }

    @Test
    void testUserSetters() {
        User user = new User();
        user.setUserId(2L);
        user.setEmail("agent@example.com");
        user.setRole(UserRole.AGENT);
        user.setStatus(UserStatus.INACTIVE);

        assertEquals(2L, user.getUserId());
        assertEquals("agent@example.com", user.getEmail());
        assertEquals(UserRole.AGENT, user.getRole());
        assertEquals(UserStatus.INACTIVE, user.getStatus());
    }

    @Test
    void testDefaultStatus() {
        User user = User.builder().email("test@test.com").build();
        assertEquals(UserStatus.ACTIVE, user.getStatus());
    }
}
