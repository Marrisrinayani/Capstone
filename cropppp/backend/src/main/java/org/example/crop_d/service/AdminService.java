package org.example.crop_d.service;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.admin.ClaimOfficerRegistrationRequest;
import org.example.crop_d.dto.admin.UserResponse;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.exception.UnauthorizedAccessException;
import org.example.crop_d.exception.UserAlreadyExistsException;
import org.example.crop_d.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Admin Service
 * Handles admin operations like registering claim officers
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    /**
     * Register new claim officer
     */
    @Transactional
    public UserResponse registerClaimOfficer(ClaimOfficerRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.CLAIM_OFFICER)
                .status(UserStatus.ACTIVE)
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .build();

        user = userRepository.save(user);

        return mapToUserResponse(user);
    }

    /**
     * Get all claim officers
     */
    public List<UserResponse> getAllClaimOfficers() {
        List<User> officers = userRepository.findByRole(UserRole.CLAIM_OFFICER);
        return officers.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all users by role
     */
    public List<UserResponse> getUsersByRole(UserRole role) {
        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Remove (deactivate) a claim officer
     */
    @Transactional
    public void removeClaimOfficer(Long officerId) {
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim officer not found"));

        if (officer.getRole() != UserRole.CLAIM_OFFICER) {
            throw new UnauthorizedAccessException("User is not a claim officer");
        }

        officer.setStatus(UserStatus.SUSPENDED);
        userRepository.save(officer);
    }

    /**
     * Remove (deactivate) an agent
     */
    @Transactional
    public void removeAgent(Long agentId) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        if (agent.getRole() != UserRole.AGENT) {
            throw new UnauthorizedAccessException("User is not an agent");
        }

        agent.setStatus(UserStatus.SUSPENDED);
        userRepository.save(agent);
    }

    /**
     * Get all approved agents
     */
    public List<UserResponse> getAllApprovedAgents() {
        List<User> agents = userRepository.findByRoleAndStatus(UserRole.AGENT, UserStatus.ACTIVE);
        return agents.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
