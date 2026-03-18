package org.example.crop_d.entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.crop_d.enums.PaymentStatus;
import org.example.crop_d.enums.SubscriptionStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Policy Subscription Entity
 * Represents a farmer's subscription to an insurance policy
 * Created by an agent on behalf of the farmer
 */
@Entity
@Table(name = "policy_subscriptions", indexes = {
        @Index(name = "idx_subscription_farmer", columnList = "farmer_id"),
        @Index(name = "idx_subscription_agent", columnList = "agent_id"),
        @Index(name = "idx_subscription_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicySubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subscription_id")
    private Long subscriptionId;

    @ManyToOne
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @ManyToOne
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @ManyToOne
    @JoinColumn(name = "agent_id", nullable = false)
    private User agent;

    @Column(name = "subscription_date", nullable = false)
    private LocalDate subscriptionDate;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "land_size", nullable = false, precision = 10, scale = 2)
    private BigDecimal landSize;

    @Column(name = "coverage_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal coverageAmount;

    @Column(name = "premium_paid", nullable = false, precision = 12, scale = 2)
    private BigDecimal premiumPaid;

    @Column(name = "total_premium", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPremium;

    @Column(name = "number_of_installments")
    @Builder.Default
    private Integer numberOfInstallments = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "installment_type", length = 20)
    private org.example.crop_d.enums.InstallmentType installmentType;

    @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<Installment> installments;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
