package org.example.crop_d.service;

import lombok.RequiredArgsConstructor;
import org.example.crop_d.dto.installment.InstallmentResponse;
import org.example.crop_d.dto.installment.PaymentRequest;
import org.example.crop_d.entity.Installment;
import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.enums.InstallmentStatus;
import org.example.crop_d.enums.InstallmentType;
import org.example.crop_d.enums.PaymentStatus;
import org.example.crop_d.exception.ResourceNotFoundException;
import org.example.crop_d.repository.InstallmentRepository;
import org.example.crop_d.repository.PolicySubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Installment Service
 * Handles installment generation, payment processing, and queries
 */
@Service
@RequiredArgsConstructor
public class InstallmentService {

    private final InstallmentRepository installmentRepository;
    private final PolicySubscriptionRepository subscriptionRepository;

    /**
     * Regenerate installments for a subscription (clears existing and creates new ones)
     */
    @Transactional
    public void regenerateInstallments(PolicySubscription subscription) {
        System.out.println("🔄 Regenerating installments for subscription " + subscription.getSubscriptionId());
        
        // Delete existing installments for this subscription
        List<Installment> existingInstallments = installmentRepository.findBySubscriptionOrderByInstallmentNumber(subscription);
        if (!existingInstallments.isEmpty()) {
            System.out.println("🗑️ Deleting " + existingInstallments.size() + " existing installments");
            installmentRepository.deleteAll(existingInstallments);
        }
        
        // Generate new installments with correct logic
        generateInstallments(subscription);
    }

    /**
     * Generate installments for a subscription
     */
    @Transactional
    public void generateInstallments(PolicySubscription subscription) {
        // Calculate installment amount
        BigDecimal installmentAmount = subscription.getTotalPremium()
                .divide(BigDecimal.valueOf(subscription.getNumberOfInstallments()), 2, RoundingMode.HALF_UP);

        List<Installment> installments = new ArrayList<>();
        
        // Calculate total coverage period in days
        long totalDays = ChronoUnit.DAYS.between(subscription.getStartDate(), subscription.getEndDate());
        
        // Calculate days between installments (evenly distributed across coverage period)
        long daysBetweenInstallments = totalDays / subscription.getNumberOfInstallments();
        
        System.out.println("🔧 Generating installments for subscription " + subscription.getSubscriptionId());
        System.out.println("📅 Coverage period: " + subscription.getStartDate() + " to " + subscription.getEndDate() + " (" + totalDays + " days)");
        System.out.println("💰 Total premium: ₹" + subscription.getTotalPremium() + " divided into " + subscription.getNumberOfInstallments() + " installments");
        System.out.println("⏰ Days between installments: " + daysBetweenInstallments);

        for (int i = 1; i <= subscription.getNumberOfInstallments(); i++) {
            // Calculate due date: start date + (installment_number - 1) * days_between_installments
            LocalDate dueDate = subscription.getStartDate().plusDays((i - 1) * daysBetweenInstallments);
            
            // Ensure the last installment doesn't exceed the end date
            if (i == subscription.getNumberOfInstallments() && dueDate.isAfter(subscription.getEndDate())) {
                dueDate = subscription.getEndDate();
            }

            Installment installment = Installment.builder()
                    .subscription(subscription)
                    .installmentNumber(i)
                    .amount(installmentAmount)
                    .dueDate(dueDate)
                    .status(InstallmentStatus.PENDING)
                    .build();

            installments.add(installment);
            
            System.out.println("📋 Installment " + i + ": ₹" + installmentAmount + " due on " + dueDate);
        }

        installmentRepository.saveAll(installments);
        System.out.println("✅ Generated " + installments.size() + " installments for subscription " + subscription.getSubscriptionId());
    }

    /**
     * Get total installment count (for debugging)
     */
    public long getTotalInstallmentCount() {
        return installmentRepository.count();
    }

    /**
     * Get all installments (for debugging)
     */
    public List<InstallmentResponse> getAllInstallments() {
        List<Installment> installments = installmentRepository.findAll();
        return installments.stream()
                .map(this::mapToInstallmentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get installments for a subscription
     */
    public List<InstallmentResponse> getSubscriptionInstallments(Long subscriptionId) {
        System.out.println("🔍 Getting installments for subscription ID: " + subscriptionId);
        PolicySubscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        List<Installment> installments = installmentRepository
                .findBySubscriptionOrderByInstallmentNumber(subscription);
        
        System.out.println("📋 Found " + installments.size() + " installments for subscription " + subscriptionId);
        for (Installment inst : installments) {
            System.out.println("  - Installment " + inst.getInstallmentNumber() + ": " + inst.getAmount() + " due " + inst.getDueDate() + " status " + inst.getStatus());
        }

        return installments.stream()
                .map(this::mapToInstallmentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Pay an installment
     */
    @Transactional
    public InstallmentResponse payInstallment(Long installmentId, PaymentRequest request) {
        Installment installment = installmentRepository.findById(installmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Installment not found"));

        if (installment.getStatus() == InstallmentStatus.PAID) {
            throw new IllegalStateException("Installment is already paid");
        }

        // Check if this is the next installment to be paid
        if (!canPayInstallment(installment)) {
            throw new IllegalStateException("Previous installments must be paid first");
        }

        // Mark installment as paid
        installment.setStatus(InstallmentStatus.PAID);
        installment.setPaymentDate(LocalDateTime.now());
        installment.setPaymentReference(request.getPaymentReference());

        installment = installmentRepository.save(installment);

        // Update subscription premium paid
        updateSubscriptionPaidAmount(installment.getSubscription());

        return mapToInstallmentResponse(installment);
    }

    /**
     * Check if an installment can be paid
     */
    private boolean canPayInstallment(Installment installment) {
        // First installment can always be paid
        if (installment.getInstallmentNumber() == 1) {
            return true;
        }

        // Check if previous installment is paid
        List<Installment> previousInstallments = installmentRepository
                .findBySubscriptionOrderByInstallmentNumber(installment.getSubscription())
                .stream()
                .filter(i -> i.getInstallmentNumber() < installment.getInstallmentNumber())
                .collect(Collectors.toList());

        return previousInstallments.stream()
                .allMatch(i -> i.getStatus() == InstallmentStatus.PAID);
    }

    /**
     * Update subscription paid amount
     */
    private void updateSubscriptionPaidAmount(PolicySubscription subscription) {
        BigDecimal totalPaid = installmentRepository.sumPaidAmount(subscription);
        if (totalPaid == null) {
            totalPaid = BigDecimal.ZERO;
        }

        subscription.setPremiumPaid(totalPaid);

        // Update payment status
        if (totalPaid.compareTo(subscription.getTotalPremium()) >= 0) {
            subscription.setPaymentStatus(PaymentStatus.PAID);
        } else {
            subscription.setPaymentStatus(PaymentStatus.PARTIAL);
        }

        subscriptionRepository.save(subscription);
    }

    /**
     * Get next pending installment for a subscription
     */
    public InstallmentResponse getNextPendingInstallment(Long subscriptionId) {
        PolicySubscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        return installmentRepository.findNextPendingInstallment(subscription)
                .map(this::mapToInstallmentResponse)
                .orElse(null);
    }

    /**
     * Map installment to response DTO
     */
    private InstallmentResponse mapToInstallmentResponse(Installment installment) {
        return InstallmentResponse.builder()
                .installmentId(installment.getInstallmentId())
                .subscriptionId(installment.getSubscription().getSubscriptionId())
                .installmentNumber(installment.getInstallmentNumber())
                .amount(installment.getAmount())
                .dueDate(installment.getDueDate())
                .status(installment.getStatus().name())
                .paymentDate(installment.getPaymentDate())
                .paymentReference(installment.getPaymentReference())
                .canPay(canPayInstallment(installment) && installment.getStatus() == InstallmentStatus.PENDING)
                .isOverdue(installment.getDueDate().isBefore(LocalDate.now()) && installment.getStatus() == InstallmentStatus.PENDING)
                .build();
    }
}