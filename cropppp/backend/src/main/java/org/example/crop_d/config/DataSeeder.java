package org.example.crop_d.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.crop_d.entity.AgentProfile;
import org.example.crop_d.entity.Claim;
import org.example.crop_d.entity.FarmerProfile;
import org.example.crop_d.entity.Installment;
import org.example.crop_d.entity.Policy;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.ClaimStatus;
import org.example.crop_d.enums.DamageType;
import org.example.crop_d.enums.InstallmentStatus;
import org.example.crop_d.enums.InstallmentType;
import org.example.crop_d.enums.PaymentStatus;
import org.example.crop_d.enums.SubscriptionStatus;
import org.example.crop_d.enums.UserRole;
import org.example.crop_d.enums.UserStatus;
import org.example.crop_d.repository.AgentProfileRepository;
import org.example.crop_d.repository.ClaimRepository;
import org.example.crop_d.repository.FarmerProfileRepository;
import org.example.crop_d.repository.InstallmentRepository;
import org.example.crop_d.repository.PolicyRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.example.crop_d.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Data Seeder
 * Seeds initial data on application startup
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

        private final UserRepository userRepository;
        private final PolicyRepository policyRepository;
        private final AgentProfileRepository agentProfileRepository;
        private final FarmerProfileRepository farmerProfileRepository;
        private final PolicySubscriptionRepository subscriptionRepository;
        private final InstallmentRepository installmentRepository;
        private final ClaimRepository claimRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        public void run(String... args) {
                // Re-enable data seeding for basic website data
                seedUsers();
                seedPolicies();
                seedSampleData(); // Add sample farmers, agents, subscriptions, and claims
                log.info("✅ Data seeding completed successfully!");
        }

        private void seedUsers() {
                // Admin user
                if (userRepository.findByEmail("admin@kisankavach.in").isEmpty()) {
                        User admin = User.builder()
                                        .email("admin@kisankavach.in")
                                        .passwordHash(passwordEncoder.encode("admin123"))
                                        .role(UserRole.ADMIN)
                                        .status(UserStatus.ACTIVE)
                                        .fullName("System Administrator")
                                        .phone("+91-9876543210")
                                        .build();
                        userRepository.save(admin);
                        log.info("✅ Created admin user: admin@kisankavach.in");
                }

                // Claim Officer 1
                if (userRepository.findByEmail("officer@kisankavach.in").isEmpty()) {
                        User officer1 = User.builder()
                                        .email("officer@kisankavach.in")
                                        .passwordHash(passwordEncoder.encode("admin123"))
                                        .role(UserRole.CLAIM_OFFICER)
                                        .status(UserStatus.ACTIVE)
                                        .fullName("Rajesh Kumar")
                                        .phone("+91-9876543211")
                                        .build();
                        userRepository.save(officer1);
                        log.info("✅ Created claim officer 1: officer@kisankavach.in");
                }

                // Claim Officer 2
                if (userRepository.findByEmail("officer2@kisankavach.in").isEmpty()) {
                        User officer2 = User.builder()
                                        .email("officer2@kisankavach.in")
                                        .passwordHash(passwordEncoder.encode("admin123"))
                                        .role(UserRole.CLAIM_OFFICER)
                                        .status(UserStatus.ACTIVE)
                                        .fullName("Vikram Singh")
                                        .phone("+91-9876543212")
                                        .build();
                        userRepository.save(officer2);
                        log.info("✅ Created claim officer 2: officer2@kisankavach.in");
                }
        }

        private void seedPolicies() {
                if (policyRepository.count() > 0) {
                        log.info("Policies already exist, skipping policy seeding");
                        return;
                }

                User admin = userRepository.findByEmail("admin@kisankavach.in").orElseThrow();

                // Rice/Paddy Insurance
                createPolicy(admin, "KK-PADDY-001", "Paddy Comprehensive Cover", "Rice/Paddy",
                                50000.00, 3.50,
                                "Comprehensive insurance for paddy crops covering flood, drought, pest attacks, and natural calamities.",
                                "Coverage valid for one crop season. Claim must be filed within 7 days of damage. Field inspection required.");

                createPolicy(admin, "KK-PADDY-002", "Premium Paddy Protection", "Rice/Paddy",
                                100000.00, 4.00,
                                "Premium coverage for large-scale paddy farmers. Includes weather damage, pest infestation, and disease outbreak.",
                                "Coverage valid for one year. Claim processing within 15 days. Satellite imagery verification.");

                // Wheat Insurance
                createPolicy(admin, "KK-WHEAT-001", "Wheat Basic Shield", "Wheat",
                                40000.00, 3.00,
                                "Basic protection for wheat crops against drought, hailstorm, and fire.",
                                "Coverage for Rabi season. Claim within 5 days of incident. Village-level verification.");

                createPolicy(admin, "KK-WHEAT-002", "Wheat Elite Coverage", "Wheat",
                                80000.00, 3.75,
                                "Elite coverage for wheat farmers including unseasonal rainfall, frost, and pest attacks.",
                                "Full season coverage. Fast-track claim processing. Drone-based assessment.");

                // Cotton Insurance
                createPolicy(admin, "KK-COTTON-001", "Cotton Crop Guard", "Cotton",
                                60000.00, 4.50,
                                "Specialized insurance for cotton crops covering bollworm attacks and weather damage.",
                                "Kharif season coverage. Pest attack verification required. Claim within 10 days.");

                createPolicy(admin, "KK-COTTON-002", "Premium Cotton Assurance", "Cotton",
                                120000.00, 5.00,
                                "Premium protection for large cotton farmers with comprehensive coverage.",
                                "Full year coverage. Quality testing included. Expert assessment.");

                // Sugarcane Insurance
                createPolicy(admin, "KK-SUGARCANE-001", "Sugarcane Standard Cover", "Sugarcane",
                                70000.00, 4.25,
                                "Standard coverage for sugarcane crops against drought, waterlogging, and disease.",
                                "Annual coverage. Disease verification by expert. Claim within 15 days.");

                createPolicy(admin, "KK-SUGARCANE-002", "Sugarcane Premium Plus", "Sugarcane",
                                150000.00, 4.75,
                                "Premium coverage for commercial sugarcane farmers with price protection.",
                                "Multi-year option available. Price guarantee included. Fast claim settlement.");

                // Maize Insurance
                createPolicy(admin, "KK-MAIZE-001", "Maize Farmer Shield", "Maize/Corn",
                                45000.00, 3.25,
                                "Essential protection for maize crops covering pest attacks and weather damage.",
                                "Seasonal coverage. Pest verification required. Claim within 7 days.");

                createPolicy(admin, "KK-MAIZE-002", "Maize Complete Protection", "Maize/Corn",
                                90000.00, 3.80, "Complete coverage for maize farmers including storage loss coverage.",
                                "Full season plus storage. Scientific assessment. Quick processing.");

                // Pulses Insurance
                createPolicy(admin, "KK-PULSES-001", "Pulses Basic Cover", "Pulses",
                                35000.00, 3.00, "Basic insurance for pulse crops covering drought and disease.",
                                "Rabi/Kharif coverage. Disease certification needed. Claim within 5 days.");

                createPolicy(admin, "KK-PULSES-002", "Pulses Enhanced Protection", "Pulses",
                                65000.00, 3.50, "Enhanced coverage for pulse farmers with market price protection.",
                                "Full season coverage. Quality assurance. Market price protection.");

                // Vegetable Insurance
                createPolicy(admin, "KK-VEG-001", "Vegetable Crop Insurance", "Vegetables",
                                30000.00, 4.00, "Flexible insurance for mixed vegetable farming.",
                                "Seasonal coverage. Multiple crop support. Claim within 3 days.");

                createPolicy(admin, "KK-VEG-002", "Premium Vegetable Cover", "Vegetables",
                                75000.00, 4.50,
                                "Premium coverage for commercial vegetable farmers with cold storage protection.",
                                "Full cycle coverage. Cold storage included. Transport insurance.");

                // Fruit Insurance
                createPolicy(admin, "KK-FRUIT-001", "Fruit Orchard Protection", "Fruits",
                                80000.00, 5.00,
                                "Specialized insurance for fruit orchards covering cyclone and pest damage.",
                                "Annual coverage. Tree damage included. Expert assessment.");

                createPolicy(admin, "KK-FRUIT-002", "Premium Orchard Assurance", "Fruits",
                                200000.00, 5.50,
                                "Comprehensive coverage for large fruit orchards with market guarantee.",
                                "Multi-year coverage. Tree replacement included. Market guarantee.");

                // Oilseed Insurance
                createPolicy(admin, "KK-OILSEED-001", "Oilseed Standard Cover", "Oilseeds",
                                50000.00, 3.75, "Standard coverage for oilseed crops including soybean and mustard.",
                                "Seasonal coverage. Oil content testing. Claim within 7 days.");

                createPolicy(admin, "KK-OILSEED-002", "Oilseed Premium Shield", "Oilseeds",
                                100000.00, 4.25, "Premium protection for commercial oilseed farmers.",
                                "Full season coverage. Quality guarantee. Price protection.");

                // Multi-Crop Insurance
                createPolicy(admin, "KK-MULTI-001", "Multi-Crop Farmer Package", "Multiple Crops",
                                100000.00, 4.00, "Flexible package for farmers growing multiple crops in rotation.",
                                "Annual coverage. Up to 3 crops. Flexible claims.");

                createPolicy(admin, "KK-MULTI-002", "Premium Multi-Crop Assurance", "Multiple Crops",
                                250000.00, 4.50, "Premium package for large-scale diversified farmers.",
                                "Annual coverage. Unlimited crops. Income guarantee.");

                log.info("✅ Created 20 insurance policies");
        }

        private void createPolicy(User createdBy, String code, String name, String cropType,
                        double coverage, double premium, String description, String terms) {
                Policy policy = Policy.builder()
                                .policyCode(code)
                                .policyName(name)
                                .cropType(cropType)
                                .coverageAmount(BigDecimal.valueOf(coverage))
                                .premiumPercentage(BigDecimal.valueOf(premium))
                                .description(description)
                                .termsConditions(terms)
                                .isActive(true)
                                .createdBy(createdBy)
                                .build();
                policyRepository.save(policy);
        }

        private void seedSampleData() {
                if (agentProfileRepository.count() > 0) {
                        log.info("Sample data already exists, skipping sample data seeding");
                        return;
                }

                // Create sample agents
                User agent1 = createSampleAgent("agent1@gmail.com", "Rajesh Kumar", "+91-9876543220", "North Region",
                                5);
                User agent2 = createSampleAgent("agent2@gmail.com", "Priya Sharma", "+91-9876543221", "South Region",
                                3);
                User agent3 = createSampleAgent("agent3@gmail.com", "Amit Singh", "+91-9876543222", "East Region", 7);

                // Create sample farmers
                User farmer1 = createSampleFarmer("farmer1@gmail.com", "Ramesh Patil", "+91-9876543230", agent1,
                                "Maharashtra", 5.5);
                User farmer2 = createSampleFarmer("farmer2@gmail.com", "Suresh Kumar", "+91-9876543231", agent1,
                                "Punjab", 8.0);
                User farmer3 = createSampleFarmer("farmer3@gmail.com", "Lakshmi Devi", "+91-9876543232", agent2,
                                "Karnataka", 3.2);
                User farmer4 = createSampleFarmer("farmer4@gmail.com", "Ganesh Rao", "+91-9876543233", agent2,
                                "Andhra Pradesh", 6.8);
                User farmer5 = createSampleFarmer("farmer5@gmail.com", "Ravi Verma", "+91-9876543234", agent3,
                                "Uttar Pradesh", 4.5);
                User farmer6 = createSampleFarmer("koushik@gmail.com", "Koushik Sharma", "+91-9876543235", agent1,
                                "West Bengal", 7.2);

                // Create sample subscriptions
                Policy paddyPolicy = policyRepository.findByPolicyCode("KK-PADDY-001").orElse(null);
                Policy wheatPolicy = policyRepository.findByPolicyCode("KK-WHEAT-001").orElse(null);
                Policy cottonPolicy = policyRepository.findByPolicyCode("KK-COTTON-001").orElse(null);

                if (paddyPolicy != null && wheatPolicy != null && cottonPolicy != null) {
                        PolicySubscription sub1 = createSampleSubscription(farmer1, paddyPolicy, agent1, 5.5, 1925.0);
                        PolicySubscription sub2 = createSampleSubscription(farmer2, wheatPolicy, agent1, 8.0, 2400.0);
                        PolicySubscription sub3 = createSampleSubscription(farmer3, cottonPolicy, agent2, 3.2, 1920.0);
                        PolicySubscription sub4 = createSampleSubscription(farmer4, paddyPolicy, agent2, 6.8, 2380.0);
                        PolicySubscription sub5 = createSampleSubscription(farmer5, wheatPolicy, agent3, 4.5, 1350.0);
                        PolicySubscription sub6 = createSampleSubscription(farmer6, cottonPolicy, agent1, 7.2, 2880.0);

                        // Create sample claims
                        createSampleClaim(sub1, farmer1, agent1, "Flood damage to paddy crop", DamageType.FLOOD,
                                        25000.0, ClaimStatus.APPROVED, 22000.0);
                        createSampleClaim(sub2, farmer2, agent1, "Drought affected wheat crop", DamageType.DROUGHT,
                                        18000.0, ClaimStatus.PENDING, null);
                        createSampleClaim(sub3, farmer3, agent2, "Pest attack on cotton", DamageType.PEST, 30000.0,
                                        ClaimStatus.UNDER_REVIEW, null);
                        createSampleClaim(sub4, farmer4, agent2, "Hailstorm damage", DamageType.HAIL, 20000.0,
                                        ClaimStatus.APPROVED, 18000.0);
                        // Add claims for Koushik
                        createSampleClaim(sub6, farmer6, agent1, "Severe pest infestation in cotton crop", DamageType.PEST,
                                        35000.0, ClaimStatus.PENDING, null);
                        createSampleClaim(sub6, farmer6, agent1, "Drought damage to cotton field", DamageType.DROUGHT,
                                        28000.0, ClaimStatus.UNDER_REVIEW, null);
                }

                log.info("✅ Created sample data: 3 agents, 6 farmers, 6 subscriptions, 6 claims");
        }

        private User createSampleAgent(String email, String name, String phone, String territory, int experience) {
                User agent = User.builder()
                                .email(email)
                                .passwordHash(passwordEncoder.encode("password123"))
                                .role(UserRole.AGENT)
                                .status(UserStatus.ACTIVE)
                                .fullName(name)
                                .phone(phone)
                                .build();
                agent = userRepository.save(agent);

                AgentProfile profile = AgentProfile.builder()
                                .user(agent)
                                .aadhaarNumber(generateAadhaar())
                                .address(territory + ", India")
                                .territory(territory)
                                .experienceYears(experience)
                                .approvalDate(LocalDate.now().minusDays(30))
                                .build();
                agentProfileRepository.save(profile);
                agent.setAgentProfile(profile);
                return agent;
        }

        private User createSampleFarmer(String email, String name, String phone, User agent, String location,
                        double landSize) {
                User farmer = User.builder()
                                .email(email)
                                .passwordHash(passwordEncoder.encode("password123"))
                                .role(UserRole.FARMER)
                                .status(UserStatus.ACTIVE)
                                .fullName(name)
                                .phone(phone)
                                .build();
                farmer = userRepository.save(farmer);

                FarmerProfile profile = FarmerProfile.builder()
                                .user(farmer)
                                .aadhaarNumber(generateAadhaar())
                                .address(location + ", India")
                                .landSizeAcres(BigDecimal.valueOf(landSize))
                                .agent(agent) // Fix: Set agent for proper farmer retrieval
                                .onboardedBy(agent)
                                .onboardedDate(LocalDate.now().minusDays(20))
                                .build();
                farmerProfileRepository.save(profile);
                farmer.setFarmerProfile(profile);
                return farmer;
        }

        private PolicySubscription createSampleSubscription(User farmer, Policy policy, User agent, double landSize,
                        double premium) {
                BigDecimal bLandSize = BigDecimal.valueOf(landSize);
                BigDecimal coverage = policy.getCoverageAmount().multiply(bLandSize);
                BigDecimal totalPremium = BigDecimal.valueOf(premium);

                // Create subscription with installments (3-5 installments for variety)
                int numInstallments = 3 + (int)(Math.random() * 3); // 3-5 installments
                InstallmentType installmentType = Math.random() > 0.5 ? InstallmentType.MONTHLY : InstallmentType.CROP_SEASON;

                PolicySubscription subscription = PolicySubscription.builder()
                                .farmer(farmer)
                                .policy(policy)
                                .agent(agent)
                                .subscriptionDate(LocalDate.now().minusDays(10))
                                .startDate(LocalDate.now().minusDays(10))
                                .endDate(LocalDate.now().plusDays(355)) // 365 days coverage period
                                .landSize(bLandSize)
                                .coverageAmount(coverage)
                                .totalPremium(totalPremium)
                                .premiumPaid(BigDecimal.ZERO) // Initially no payment
                                .numberOfInstallments(numInstallments)
                                .installmentType(installmentType)
                                .status(SubscriptionStatus.ACTIVE)
                                .paymentStatus(PaymentStatus.PENDING)
                                .build();
                
                subscription = subscriptionRepository.save(subscription);

                // Generate installments using the correct distributed logic
                System.out.println("🔧 DataSeeder: Generating " + numInstallments + " installments for subscription " + subscription.getSubscriptionId());
                
                // Calculate total coverage period in days
                long totalDays = ChronoUnit.DAYS.between(subscription.getStartDate(), subscription.getEndDate());
                
                // Calculate days between installments (evenly distributed across coverage period)
                long daysBetweenInstallments = totalDays / numInstallments;
                
                System.out.println("📅 DataSeeder: Coverage period: " + subscription.getStartDate() + " to " + subscription.getEndDate() + " (" + totalDays + " days)");
                System.out.println("⏰ DataSeeder: Days between installments: " + daysBetweenInstallments);
                
                BigDecimal installmentAmount = totalPremium.divide(BigDecimal.valueOf(numInstallments), 2, RoundingMode.HALF_UP);

                for (int i = 1; i <= numInstallments; i++) {
                        // Calculate due date: start date + (installment_number - 1) * days_between_installments
                        LocalDate dueDate = subscription.getStartDate().plusDays((i - 1) * daysBetweenInstallments);
                        
                        // Ensure the last installment doesn't exceed the end date
                        if (i == numInstallments && dueDate.isAfter(subscription.getEndDate())) {
                                dueDate = subscription.getEndDate();
                        }
                        
                        // For demo purposes, mark first 1-2 installments as paid
                        InstallmentStatus status = (i <= Math.min(2, numInstallments - 1)) ? InstallmentStatus.PAID : InstallmentStatus.PENDING;
                        LocalDateTime paymentDate = (status == InstallmentStatus.PAID) ? LocalDateTime.now().minusDays(5) : null;

                        Installment installment = Installment.builder()
                                        .subscription(subscription)
                                        .installmentNumber(i)
                                        .amount(installmentAmount)
                                        .dueDate(dueDate)
                                        .status(status)
                                        .paymentDate(paymentDate)
                                        .paymentReference(status == InstallmentStatus.PAID ? "PAY-" + System.currentTimeMillis() : null)
                                        .build();
                        
                        Installment savedInstallment = installmentRepository.save(installment);
                        System.out.println("💰 DataSeeder: Created installment " + i + "/" + numInstallments + " - ID: " + savedInstallment.getInstallmentId() + ", Amount: " + installmentAmount + ", Due: " + dueDate + ", Status: " + status);
                }
                System.out.println("✅ DataSeeder: Installment generation completed for subscription " + subscription.getSubscriptionId());

                // Update subscription with paid amount
                BigDecimal paidAmount = installmentRepository.sumPaidAmount(subscription);
                if (paidAmount == null) paidAmount = BigDecimal.ZERO;
                subscription.setPremiumPaid(paidAmount);
                
                if (paidAmount.compareTo(totalPremium) >= 0) {
                        subscription.setPaymentStatus(PaymentStatus.PAID);
                } else if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
                        subscription.setPaymentStatus(PaymentStatus.PARTIAL);
                }
                
                return subscriptionRepository.save(subscription);
        }

        private void createSampleClaim(PolicySubscription subscription, User farmer, User agent,
                        String description, DamageType damageType, double amount,
                        ClaimStatus status, Double approvedAmount) {
                String claimNumber = "CLM-2026-" + String.format("%04d", (int) (Math.random() * 9999));

                Claim claim = Claim.builder()
                                .claimNumber(claimNumber)
                                .subscription(subscription)
                                .farmer(farmer)
                                .filedByAgent(agent)
                                .claimAmount(BigDecimal.valueOf(amount))
                                .damageType(damageType)
                                .damageDescription(description)
                                .damageDate(LocalDate.now().minusDays(5))
                                .incidentLocation(farmer.getFarmerProfile() != null
                                                ? farmer.getFarmerProfile().getAddress()
                                                : "Farmer's registered location")
                                .status(status)
                                .filedDate(LocalDateTime.now().minusDays(3))
                                .build();

                if (status == ClaimStatus.APPROVED && approvedAmount != null) {
                        User officer = userRepository.findByEmail("officer@kisankavach.in").orElse(null);
                        claim.setReviewedBy(officer);
                        claim.setReviewedDate(LocalDateTime.now().minusDays(1));
                        claim.setApprovedAmount(BigDecimal.valueOf(approvedAmount));
                        claim.setPaymentDate(LocalDate.now());
                        claim.setReviewNotes("Claim verified and approved after field inspection.");
                } else if (status == ClaimStatus.UNDER_REVIEW) {
                        User officer = userRepository.findByEmail("officer@kisankavach.in").orElse(null);
                        claim.setReviewedBy(officer);
                        claim.setReviewedDate(LocalDateTime.now().minusHours(12));
                        claim.setReviewNotes("Under review - field inspection scheduled.");
                }

                claimRepository.save(claim);
        }

        private String generateAadhaar() {
                return String.format("%012d", (long) (Math.random() * 1000000000000L));
        }
}
