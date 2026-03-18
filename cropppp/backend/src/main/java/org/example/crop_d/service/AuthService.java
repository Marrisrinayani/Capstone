package org.example.crop_d.service;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.security.JwtService;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service
 * Handles user login and agent registration
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AgentProfileRepository agentProfileRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    /**
     * Authenticate user and generate JWT token
     */
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new InvalidCredentialsException("Account is not active");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getUserId());

        return LoginResponse.builder()
                .token(token)
                .email(user.getEmail())
                .role(user.getRole().name())
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .build();
    }

    /**
     * Register new agent (pending approval)
     */
    @Transactional
    public AgentResponse registerAgent(AgentRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        // Create user with PENDING status
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.AGENT)
                .status(UserStatus.PENDING)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .build();

        user = userRepository.save(user);

        // Create agent profile
        AgentProfile agentProfile = AgentProfile.builder()
                .user(user)
                .aadhaarNumber(request.getAadhaarNumber())
                .address(request.getAddress())
                .territory(request.getTerritory())
                .experienceYears(request.getExperienceYears())
                .build();

        agentProfileRepository.save(agentProfile);

        return AgentResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .status(user.getStatus().name())
                .aadhaarNumber(agentProfile.getAadhaarNumber())
                .territory(agentProfile.getTerritory())
                .experienceYears(agentProfile.getExperienceYears())
                .build();
    }
}
