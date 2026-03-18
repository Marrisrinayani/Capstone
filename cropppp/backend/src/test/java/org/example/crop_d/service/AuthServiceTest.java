package org.example.crop_d.service;

import org.example.crop_d.dto.agent.AgentRegistrationRequest;
import org.example.crop_d.dto.agent.AgentResponse;
import org.example.crop_d.dto.auth.LoginRequest;
import org.example.crop_d.dto.auth.LoginResponse;
import org.example.crop_d.entity.AgentProfile;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.exception.InvalidCredentialsException;
import org.example.crop_d.exception.UserAlreadyExistsException;
import org.example.crop_d.repository.AgentProfileRepository;
import org.example.crop_d.repository.UserRepository;
import org.example.crop_d.security.JwtService;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AgentProfileRepository agentProfileRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    @Test
    void testLogin_Success() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@test.com");
        req.setPassword("Password123!");

        User mockUser = User.builder()
                .userId(1L)
                .email("test@test.com")
                .passwordHash(passwordEncoder.encode("Password123!"))
                .role(UserRole.FARMER)
                .status(UserStatus.ACTIVE)
                .fullName("Test Farmer")
                .build();

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(mockUser));
        when(jwtService.generateToken("test@test.com", "FARMER", 1L)).thenReturn("mock.jwt.token");

        LoginResponse res = authService.login(req);

        assertThat(res).isNotNull();
        assertThat(res.getToken()).isEqualTo("mock.jwt.token");
        assertThat(res.getEmail()).isEqualTo("test@test.com");
    }

    @Test
    void testLogin_UserNotFound() {
        LoginRequest req = new LoginRequest();
        req.setEmail("none@test.com");
        req.setPassword("Pass");

        when(userRepository.findByEmail("none@test.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(req));
    }

    @Test
    void testLogin_WrongPassword() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@test.com");
        req.setPassword("WrongPassword");

        User mockUser = User.builder()
                .email("test@test.com")
                .passwordHash(passwordEncoder.encode("CorrectPassword"))
                .build();

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(mockUser));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(req));
    }

    @Test
    void testLogin_InactiveAccount() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@test.com");
        req.setPassword("Pass");

        User mockUser = User.builder()
                .email("test@test.com")
                .passwordHash(passwordEncoder.encode("Pass"))
                .status(UserStatus.INACTIVE)
                .build();

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(mockUser));

        assertThrows(InvalidCredentialsException.class, () -> authService.login(req));
    }

    @Test
    void testRegisterAgent_Success() {
        AgentRegistrationRequest req = new AgentRegistrationRequest();
        req.setEmail("agent@test.com");
        req.setPassword("Pass");
        req.setFullName("New Agent");
        req.setAadhaarNumber("12121212");
        req.setTerritory("North");
        req.setExperienceYears(2);

        when(userRepository.existsByEmail("agent@test.com")).thenReturn(false);

        User savedUser = User.builder()
                .userId(2L)
                .email("agent@test.com")
                .status(UserStatus.PENDING)
                .fullName("New Agent")
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        
        AgentProfile savedProfile = AgentProfile.builder().build();
        when(agentProfileRepository.save(any(AgentProfile.class))).thenReturn(savedProfile);

        AgentResponse res = authService.registerAgent(req);

        assertThat(res).isNotNull();
        assertThat(res.getEmail()).isEqualTo("agent@test.com");
        assertThat(res.getStatus()).isEqualTo("PENDING");
        
        verify(userRepository).save(any(User.class));
        verify(agentProfileRepository).save(any(AgentProfile.class));
    }

    @Test
    void testRegisterAgent_EmailExists() {
        AgentRegistrationRequest req = new AgentRegistrationRequest();
        req.setEmail("agent@test.com");

        when(userRepository.existsByEmail("agent@test.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.registerAgent(req));
    }
}
