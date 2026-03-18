package org.example.crop_d.repository;

import org.example.crop_d.entity.Claim;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Claim Repository
 * Data access layer for Claim entity
 */
@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByClaimNumber(String claimNumber);

    List<Claim> findByStatus(ClaimStatus status);

    List<Claim> findByFarmer(User farmer);

    List<Claim> findByFiledByAgent(User agent);

    List<Claim> findByReviewedBy(User reviewer);

    List<Claim> findBySubscription_SubscriptionId(Long subscriptionId);

    List<Claim> findByAssignedOfficer(User officer);

    List<Claim> findByAssignedOfficerAndStatus(User officer, ClaimStatus status);
}
