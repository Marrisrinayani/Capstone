package org.example.crop_d.service;

import org.example.crop_d.dto.agent.AgentResponse;
import org.example.crop_d.dto.farmer.FarmerRegistrationRequest;
import org.example.crop_d.dto.farmer.FarmerResponse;
import org.example.crop_d.entity.AgentProfile;
import org.example.crop_d.entity.FarmerProfile;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.exception.AgentNotApprovedException;
import org.example.crop_d.exception.UnauthorizedAccessException;
import org.example.crop_d.repository.AgentProfileRepository;
import org.example.crop_d.repository.FarmerProfileRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.example.crop_d.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AgentProfileRepository agentProfileRepository;

    @Mock
    private FarmerProfileRepository farmerProfileRepository;

    @Mock
    private PolicySubscriptionRepository subscriptionRepository;

    @InjectMocks
    private AgentService agentService;

    @Test
    void testApproveAgent_Success() {
        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.PENDING).build();
        User admin = User.builder().userId(2L).role(UserRole.ADMIN).build();
        AgentProfile profile = AgentProfile.builder().user(agent).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
        when(agentProfileRepository.findByUser(agent)).thenReturn(Optional.of(profile));

        AgentResponse res = agentService.approveAgent(1L, 2L);

        assertThat(agent.getStatus()).isEqualTo(UserStatus.ACTIVE);
        verify(userRepository).save(agent);
        verify(agentProfileRepository).save(profile);
    }

    @Test
    void testApproveAgent_Unauthorized() {
        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.PENDING).build();
        User admin = User.builder().userId(2L).role(UserRole.FARMER).build(); // Not admin

        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));

        assertThrows(UnauthorizedAccessException.class, () -> agentService.approveAgent(1L, 2L));
    }

    @Test
    void testOnboardFarmer_Success() {
        FarmerRegistrationRequest req = new FarmerRegistrationRequest();
        req.setEmail("new@farmer.com");
        req.setPassword("pass");
        req.setAadhaarNumber("123123");
        req.setLandSizeAcres(BigDecimal.TEN);

        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.ACTIVE).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(userRepository.existsByEmail("new@farmer.com")).thenReturn(false);

        User savedFarmer = User.builder().userId(3L).email("new@farmer.com").build();
        when(userRepository.save(any(User.class))).thenReturn(savedFarmer);
        
        when(subscriptionRepository.countByFarmerAndStatus(any(User.class), any())).thenReturn(0L);
        when(subscriptionRepository.findByFarmer(any(User.class))).thenReturn(Collections.emptyList());

        FarmerResponse res = agentService.onboardFarmer(req, 1L);

        assertThat(res).isNotNull();
        assertThat(res.getEmail()).isEqualTo("new@farmer.com");
        verify(farmerProfileRepository).save(any(FarmerProfile.class));
    }

    @Test
    void testOnboardFarmer_AgentNotApproved() {
        FarmerRegistrationRequest req = new FarmerRegistrationRequest();
        User agent = User.builder().userId(1L).role(UserRole.AGENT).status(UserStatus.PENDING).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(agent));

        assertThrows(AgentNotApprovedException.class, () -> agentService.onboardFarmer(req, 1L));
    }
}
