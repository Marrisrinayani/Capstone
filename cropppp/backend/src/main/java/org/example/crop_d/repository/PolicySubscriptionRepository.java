package org.example.crop_d.repository;

import org.example.crop_d.entity.PolicySubscription;
import org.example.crop_d.entity.User;
import org.example.crop_d.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Policy Subscription Repository
 * Data access layer for PolicySubscription entity
 */
@Repository
public interface PolicySubscriptionRepository extends JpaRepository<PolicySubscription, Long> {

    List<PolicySubscription> findByFarmer(User farmer);

    List<PolicySubscription> findByAgent(User agent);

    List<PolicySubscription> findByPolicy_PolicyId(Long policyId);

    List<PolicySubscription> findByStatus(SubscriptionStatus status);

    List<PolicySubscription> findByFarmerAndStatus(User farmer, SubscriptionStatus status);

    long countByFarmerAndStatus(User farmer, SubscriptionStatus status);
}
