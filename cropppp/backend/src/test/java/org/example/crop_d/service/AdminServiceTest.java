package org.example.crop_d.service;

import org.example.crop_d.dto.admin.ClaimOfficerRegistrationRequest;
import org.example.crop_d.dto.admin.UserResponse;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.exception.UnauthorizedAccessException;
import org.example.crop_d.exception.UserAlreadyExistsException;
import org.example.crop_d.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminService adminService;

    @Test
    void testRegisterClaimOfficer_Success() {
        ClaimOfficerRegistrationRequest req = new ClaimOfficerRegistrationRequest();
        req.setEmail("officer@test.com");
        req.setPassword("pass");

        when(userRepository.existsByEmail("officer@test.com")).thenReturn(false);

        User savedUser = User.builder().userId(10L).email("officer@test.com").role(UserRole.CLAIM_OFFICER).status(UserStatus.ACTIVE).build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse res = adminService.registerClaimOfficer(req);

        assertThat(res.getEmail()).isEqualTo("officer@test.com");
        assertThat(res.getRole()).isEqualTo("CLAIM_OFFICER");
    }

    @Test
    void testRegisterClaimOfficer_EmailExists() {
        ClaimOfficerRegistrationRequest req = new ClaimOfficerRegistrationRequest();
        req.setEmail("officer@test.com");

        when(userRepository.existsByEmail("officer@test.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> adminService.registerClaimOfficer(req));
    }

    @Test
    void testRemoveClaimOfficer_Success() {
        User officer = User.builder().userId(1L).role(UserRole.CLAIM_OFFICER).status(UserStatus.ACTIVE).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(officer));

        adminService.removeClaimOfficer(1L);

        assertThat(officer.getStatus()).isEqualTo(UserStatus.SUSPENDED);
        verify(userRepository).save(officer);
    }

    @Test
    void testRemoveClaimOfficer_NotOfficer() {
        User nonOfficer = User.builder().userId(1L).role(UserRole.FARMER).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(nonOfficer));

        assertThrows(UnauthorizedAccessException.class, () -> adminService.removeClaimOfficer(1L));
    }

    @Test
    void testRemoveAgent_Success() {
        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));

        adminService.removeAgent(1L);

        assertThat(agent.getStatus()).isEqualTo(UserStatus.SUSPENDED);
    }
}
