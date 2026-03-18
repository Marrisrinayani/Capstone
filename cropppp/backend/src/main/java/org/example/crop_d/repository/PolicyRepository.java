package org.example.crop_d.repository;

import org.example.crop_d.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Policy Repository
 * Data access layer for Policy entity
 */
@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {
    
    Optional<Policy> findByPolicyCode(String policyCode);
    
    List<Policy> findByIsActive(Boolean isActive);
    
    List<Policy> findByCropType(String cropType);
}
