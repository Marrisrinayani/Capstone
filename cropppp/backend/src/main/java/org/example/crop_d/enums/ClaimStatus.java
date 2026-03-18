package org.example.crop_d.enums;

/**
 * Claim Status Enumeration
 * Tracks the lifecycle status of insurance claims
 */
public enum ClaimStatus {
    /**
     * Claim has been filed and awaiting review
     */
    PENDING,
    
    /**
     * Claim is currently being reviewed by claims officer
     */
    UNDER_REVIEW,
    
    /**
     * Claim has been approved
     */
    APPROVED,
    
    /**
     * Claim has been rejected
     */
    REJECTED,
    
    /**
     * Approved claim has been paid
     */
    PAID
}
