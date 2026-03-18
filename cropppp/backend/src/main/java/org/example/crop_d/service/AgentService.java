package org.example.crop_d.service;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.agent.AgentResponse;
import org.example.crop_d.dto.farmer.FarmerRegistrationRequest;
import org.example.crop_d.dto.farmer.FarmerResponse;
import org.example.crop_d.entity.AgentProfile;
import org.example.crop_d.entity.FarmerProfile;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.exception.AgentNotApprovedException;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.exception.UnauthorizedAccessException;
import org.example.crop_d.exception.UserAlreadyExistsException;
import org.example.crop_d.repository.AgentProfileRepository;
import org.example.crop_d.repository.FarmerProfileRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.example.crop_d.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Agent Service
 * Handles agent approval and farmer onboarding
 */
@Service
@RequiredArgsConstructor
public class AgentService {

        private final UserRepository userRepository;
        private final AgentProfileRepository agentProfileRepository;
        private final FarmerProfileRepository farmerProfileRepository;
        private final PolicySubscriptionRepository subscriptionRepository;
        private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

        /**
         * Get all pending agents (for admin approval)
         */
        public List<AgentResponse> getPendingAgents() {
                List<User> pendingAgents = userRepository.findByRoleAndStatus(UserRole.AGENT, UserStatus.PENDING);

                return pendingAgents.stream()
                                .map(this::mapToAgentResponse)
                                .collect(Collectors.toList());
        }

        /**
         * Approve agent application
         */
        @Transactional
        public AgentResponse approveAgent(Long agentId, Long adminId) {
                User agent = userRepository.findById(agentId)
                                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

                User admin = userRepository.findById(adminId)
                                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

                if (admin.getRole() != UserRole.ADMIN) {
                        throw new UnauthorizedAccessException("Only admins can approve agents");
                }

                if (agent.getRole() != UserRole.AGENT) {
                        throw new UnauthorizedAccessException("User is not an agent");
                }

                agent.setStatus(UserStatus.ACTIVE);
                userRepository.save(agent);

                AgentProfile agentProfile = agentProfileRepository.findByUser(agent)
                                .orElseThrow(() -> new ResourceNotFoundException("Agent profile not found"));

                agentProfile.setApprovalDate(LocalDate.now());
                agentProfile.setApprovedBy(admin);
                agentProfileRepository.save(agentProfile);

                return mapToAgentResponse(agent);
        }

        /**
         * Reject agent application
         */
        @Transactional
        public void rejectAgent(Long agentId, Long adminId) {
                User agent = userRepository.findById(agentId)
                                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

                User admin = userRepository.findById(adminId)
                                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));

                if (admin.getRole() != UserRole.ADMIN) {
                        throw new UnauthorizedAccessException("Only admins can reject agents");
                }

                agent.setStatus(UserStatus.REJECTED);
                userRepository.save(agent);
        }

        /**
         * Onboard farmer (by agent)
         */
        @Transactional
        public FarmerResponse onboardFarmer(FarmerRegistrationRequest request, Long agentId) {
                User agent = userRepository.findById(agentId)
                                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

                if (agent.getRole() != UserRole.AGENT || agent.getStatus() != UserStatus.ACTIVE) {
                        throw new AgentNotApprovedException("Agent is not approved to onboard farmers");
                }

                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new UserAlreadyExistsException("Email already registered");
                }

                // Create farmer user
                User farmer = User.builder()
                                .email(request.getEmail())
                                .passwordHash(passwordEncoder.encode(request.getPassword()))
                                .role(UserRole.FARMER)
                                .status(UserStatus.ACTIVE)
                                .fullName(request.getFullName())
                                .phone(request.getPhone())
                                .build();

                farmer = userRepository.save(farmer);

                // Create farmer profile
                FarmerProfile farmerProfile = FarmerProfile.builder()
                                .user(farmer)
                                .aadhaarNumber(request.getAadhaarNumber())
                                .address(request.getAddress())
                                .landSizeAcres(request.getLandSizeAcres())
                                .agent(agent)
                                .onboardedBy(agent)
                                .onboardedDate(LocalDate.now())
                                .build();

                farmerProfileRepository.save(farmerProfile);

                return mapToFarmerResponse(farmer, farmerProfile);
        }

        /**
         * Get farmers assigned to agent
         */
        public List<FarmerResponse> getAgentFarmers(Long agentId) {
                User agent = userRepository.findById(agentId)
                                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

                List<FarmerProfile> farmerProfiles = farmerProfileRepository.findByAgent(agent);

                return farmerProfiles.stream()
                                .map(fp -> mapToFarmerResponse(fp.getUser(), fp))
                                .collect(Collectors.toList());
        }

        private AgentResponse mapToAgentResponse(User user) {
                AgentProfile profile = agentProfileRepository.findByUser(user).orElse(null);

                return AgentResponse.builder()
                                .userId(user.getUserId())
                                .email(user.getEmail())
                                .fullName(user.getFullName())
                                .phone(user.getPhone())
                                .status(user.getStatus().name())
                                .aadhaarNumber(profile != null ? profile.getAadhaarNumber() : null)
                                .territory(profile != null ? profile.getTerritory() : null)
                                .experienceYears(profile != null ? profile.getExperienceYears() : null)
                                .approvalDate(profile != null ? profile.getApprovalDate() : null)
                                .build();
        }

        private FarmerResponse mapToFarmerResponse(User user, FarmerProfile profile) {
                Integer activePolicyCount = (int) subscriptionRepository.countByFarmerAndStatus(user,
                                org.example.crop_d.enums.SubscriptionStatus.ACTIVE);
                java.math.BigDecimal totalPremium = subscriptionRepository.findByFarmer(user).stream()
                                .map(org.example.crop_d.entity.PolicySubscription::getPremiumPaid)
                                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

                return FarmerResponse.builder()
                                .userId(user.getUserId())
                                .email(user.getEmail())
                                .fullName(user.getFullName())
                                .phone(user.getPhone())
                                .aadhaarNumber(profile.getAadhaarNumber())
                                .address(profile.getAddress())
                                .landSizeAcres(profile.getLandSizeAcres())
                                .assignedAgentId(profile.getAgent() != null ? profile.getAgent().getUserId() : null)
                                .onboardedDate(profile.getOnboardedDate())
                                .activePolicyCount(activePolicyCount)
                                .totalPremium(totalPremium)
                                .build();
        }
}
