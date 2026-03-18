package org.example.crop_d.service;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.policy.SubscriptionRequest;
import org.example.crop_d.dto.policy.SubscriptionResponse;
import org.example.crop_d.entity.Policy;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.PaymentStatus;
import org.example.crop_d.enums.SubscriptionStatus;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.exception.AgentNotApprovedException;
import org.example.crop_d.exception.PolicyNotActiveException;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.repository.PolicyRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.example.crop_d.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import org.example.crop_d.entity.Installment;
import org.example.crop_d.enums.InstallmentType;
import org.example.crop_d.repository.InstallmentRepository;

/**
 * Subscription Service
 * Handles policy subscriptions by agents for farmers
 */
@Service
@RequiredArgsConstructor
public class SubscriptionService {

        private final PolicySubscriptionRepository subscriptionRepository;
        private final PolicyRepository policyRepository;
        private final UserRepository userRepository;
        private final InstallmentRepository installmentRepository;

        /**
         * Create policy subscription (agent sells policy to farmer)
         */
        @Transactional
        public SubscriptionResponse createSubscription(SubscriptionRequest request, Long initiatorId) {
                User initiator = userRepository.findById(initiatorId)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                User farmer;
                User agent;

                if (initiator.getRole() == UserRole.FARMER) {
                        farmer = initiator;
                        request.setFarmerId(initiatorId); // Force security bounds
                        agent = farmer.getFarmerProfile() != null ? farmer.getFarmerProfile().getAgent() : null;
                        if (agent == null) {
                                throw new AgentNotApprovedException(
                                                "Farmer does not have an assigned agent to process the policy");
                        }
                } else if (initiator.getRole() == UserRole.AGENT) {
                        if (initiator.getStatus() != UserStatus.ACTIVE) {
                                throw new AgentNotApprovedException("Agent is not approved to sell policies");
                        }
                        agent = initiator;
                        farmer = userRepository.findById(request.getFarmerId())
                                        .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));
                        if (farmer.getRole() != UserRole.FARMER) {
                                throw new ResourceNotFoundException("User is not a farmer");
                        }
                } else {
                        throw new AgentNotApprovedException("Only agents and farmers can create subscriptions");
                }

                Policy policy = policyRepository.findById(request.getPolicyId())
                                .orElseThrow(() -> new ResourceNotFoundException("Policy not found"));

                if (!policy.getIsActive()) {
                        throw new PolicyNotActiveException("Policy is not active");
                }

                // Calculate coverage: Land Area x Sum Insured per Acre
                // Use override from request if provided, otherwise fallback to farmer profile
                BigDecimal landSize = request.getLandArea();
                if (landSize == null || landSize.compareTo(BigDecimal.ZERO) <= 0) {
                        landSize = farmer.getFarmerProfile() != null
                                        ? farmer.getFarmerProfile().getLandSizeAcres()
                                        : BigDecimal.ZERO;
                }

                if (landSize == null)
                        landSize = BigDecimal.ZERO;

                BigDecimal totalCoverage = policy.getCoverageAmount().multiply(landSize);

                // Calculate premium based on total coverage
                BigDecimal premium = totalCoverage
                                .multiply(policy.getPremiumPercentage())
                                .divide(BigDecimal.valueOf(100));

                // Installment calculation logic
                Integer numOfInstallments = request.getNumberOfInstallments() != null
                                && request.getNumberOfInstallments() > 0
                                                ? request.getNumberOfInstallments()
                                                : 1;
                InstallmentType installmentType = request.getInstallmentType() != null
                                ? InstallmentType.valueOf(request.getInstallmentType().toUpperCase())
                                : InstallmentType.ONE_TIME;

                long daysBetween = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate());
                // Single-day policy forces 1 installment on that day
                if (daysBetween <= 1) {
                        numOfInstallments = 1;
                        installmentType = InstallmentType.ONE_TIME;
                }

                PolicySubscription subscription = PolicySubscription.builder()
                                .farmer(farmer)
                                .policy(policy)
                                .agent(agent)
                                .subscriptionDate(LocalDate.now())
                                .startDate(request.getStartDate())
                                .endDate(request.getEndDate())
                                .landSize(landSize)
                                .coverageAmount(totalCoverage)
                                .totalPremium(premium)
                                .premiumPaid(BigDecimal.ZERO) // Initially no payment made
                                .numberOfInstallments(numOfInstallments)
                                .installmentType(installmentType)
                                .paymentStatus(PaymentStatus.PENDING)
                                .status(SubscriptionStatus.ACTIVE)
                                .build();

                subscription = subscriptionRepository.save(subscription);

                // Generate Installments
                System.out.println("🔧 Generating " + numOfInstallments + " installments for subscription " + subscription.getSubscriptionId());
                BigDecimal installmentAmount = premium.divide(BigDecimal.valueOf(numOfInstallments), 2,
                                RoundingMode.HALF_UP);
                long totalPeriodDays = daysBetween > 0 ? daysBetween : 1;
                long daysPerInstallment = totalPeriodDays / numOfInstallments;

                for (int i = 1; i <= numOfInstallments; i++) {
                        LocalDate dueDate;
                        if (installmentType == InstallmentType.MONTHLY) {
                                dueDate = request.getStartDate().plusMonths(i - 1);
                        } else {
                                dueDate = request.getStartDate().plusDays(daysPerInstallment * (i - 1));
                        }

                        // Ensure last installment is tied to the end date if needed, or keep exact
                        // months
                        // as per user requirement, due dates should match exactly e.g. Jan 1, Feb 1,
                        // etc.

                        Installment installment = Installment.builder()
                                        .subscription(subscription)
                                        .installmentNumber(i)
                                        .amount(installmentAmount)
                                        .dueDate(dueDate)
                                        .status(org.example.crop_d.enums.InstallmentStatus.PENDING)
                                        .build();
                        Installment savedInstallment = installmentRepository.save(installment);
                        System.out.println("💰 Created installment " + i + "/" + numOfInstallments + " - ID: " + savedInstallment.getInstallmentId() + ", Amount: " + installmentAmount + ", Due: " + dueDate);
                }
                System.out.println("✅ Installment generation completed for subscription " + subscription.getSubscriptionId());

                return mapToSubscriptionResponse(subscription);
        }

        /**
         * Get farmer's subscriptions
         */
        public List<SubscriptionResponse> getFarmerSubscriptions(Long farmerId) {
                User farmer = userRepository.findById(farmerId)
                                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));

                List<PolicySubscription> subscriptions = subscriptionRepository.findByFarmer(farmer);

                return subscriptions.stream()
                                .map(this::mapToSubscriptionResponse)
                                .collect(Collectors.toList());
        }

        /**
         * Get agent's subscriptions
         */
        public List<SubscriptionResponse> getAgentSubscriptions(Long agentId) {
                User agent = userRepository.findById(agentId)
                                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

                List<PolicySubscription> subscriptions = subscriptionRepository.findByAgent(agent);

                return subscriptions.stream()
                                .map(this::mapToSubscriptionResponse)
                                .collect(Collectors.toList());
        }

        /**
         * Get subscription by ID
         */
        public SubscriptionResponse getSubscriptionById(Long subscriptionId) {
                PolicySubscription subscription = subscriptionRepository.findById(subscriptionId)
                                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
                return mapToSubscriptionResponse(subscription);
        }

        /**
         * Get all subscriptions
         */
        public List<SubscriptionResponse> getAllSubscriptions() {
                List<PolicySubscription> subscriptions = subscriptionRepository.findAll();
                return subscriptions.stream()
                                .map(this::mapToSubscriptionResponse)
                                .collect(Collectors.toList());
        }

        private SubscriptionResponse mapToSubscriptionResponse(PolicySubscription subscription) {
                // Get installment information
                List<Installment> installments = installmentRepository.findBySubscriptionOrderByInstallmentNumber(subscription);
                int paidInstallments = (int) installments.stream().filter(i -> i.getStatus() == org.example.crop_d.enums.InstallmentStatus.PAID).count();
                
                // Find next pending installment
                Installment nextInstallment = installments.stream()
                        .filter(i -> i.getStatus() == org.example.crop_d.enums.InstallmentStatus.PENDING)
                        .findFirst()
                        .orElse(null);
                
                BigDecimal installmentAmount = subscription.getNumberOfInstallments() > 0 
                        ? subscription.getTotalPremium().divide(BigDecimal.valueOf(subscription.getNumberOfInstallments()), 2, java.math.RoundingMode.HALF_UP)
                        : subscription.getTotalPremium();
                
                return SubscriptionResponse.builder()
                                .subscriptionId(subscription.getSubscriptionId())
                                .farmerId(subscription.getFarmer().getUserId())
                                .farmerName(subscription.getFarmer().getFullName())
                                .policyId(subscription.getPolicy().getPolicyId())
                                .policyName(subscription.getPolicy().getPolicyName())
                                .policyCode(subscription.getPolicy().getPolicyCode())
                                .cropType(subscription.getPolicy().getCropType())
                                .landSize(subscription.getLandSize())
                                .coverageAmount(subscription.getCoverageAmount())
                                .agentId(subscription.getAgent().getUserId())
                                .agentName(subscription.getAgent().getFullName())
                                .subscriptionDate(subscription.getSubscriptionDate())
                                .startDate(subscription.getStartDate())
                                .endDate(subscription.getEndDate())
                                .premiumPaid(subscription.getPremiumPaid())
                                .totalPremium(subscription.getTotalPremium())
                                .numberOfInstallments(subscription.getNumberOfInstallments())
                                .installmentType(subscription.getInstallmentType() != null
                                                ? subscription.getInstallmentType().name()
                                                : null)
                                .paymentStatus(subscription.getPaymentStatus().name())
                                .status(subscription.getStatus().name())
                                // Installment-specific fields
                                .paidInstallments(paidInstallments)
                                .nextInstallmentAmount(nextInstallment != null ? nextInstallment.getAmount() : null)
                                .nextInstallmentDueDate(nextInstallment != null ? nextInstallment.getDueDate() : null)
                                .allInstallmentsPaid(paidInstallments >= subscription.getNumberOfInstallments())
                                .installmentAmount(installmentAmount)
                                .build();
        }
}
