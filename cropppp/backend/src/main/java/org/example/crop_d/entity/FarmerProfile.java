package org.example.crop_d.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Farmer Profile Entity
 * Extended information for users with FARMER role
 */
@Entity
@Table(name = "farmer_profiles", indexes = {
    @Index(name = "idx_farmer_agent", columnList = "assigned_agent_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FarmerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "farmer_profile_id")
    private Long farmerProfileId;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "aadhaar_number", length = 12)
    private String aadhaarNumber;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(name = "land_size_acres", precision = 10, scale = 2)
    private BigDecimal landSizeAcres;

    @ManyToOne
    @JoinColumn(name = "assigned_agent_id")
    private User agent;

    @ManyToOne
    @JoinColumn(name = "onboarded_by")
    private User onboardedBy;

    @Column(name = "onboarded_date")
    private LocalDate onboardedDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
