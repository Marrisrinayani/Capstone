package org.example.crop_d.repository;

import org.example.crop_d.entity.Claim;
import org.example.crop_d.entity.ClaimDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Claim Document Repository
 * Data access layer for ClaimDocument entity
 */
@Repository
public interface ClaimDocumentRepository extends JpaRepository<ClaimDocument, Long> {
    
    /**
     * Find all documents for a specific claim
     */
    List<ClaimDocument> findByClaimOrderByUploadedAtDesc(Claim claim);
    
    /**
     * Find all documents for a specific claim by claim ID
     */
    List<ClaimDocument> findByClaimClaimIdOrderByUploadedAtDesc(Long claimId);
    
    /**
     * Count documents for a specific claim
     */
    long countByClaimClaimId(Long claimId);
}