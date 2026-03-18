package org.example.crop_d.enums;

/**
 * User Role Enumeration
 * Defines the four main roles in the system
 */
public enum UserRole {
    /**
     * System administrator with full access
     */
    ADMIN,
    
    /**
     * Insurance agent who onboards farmers and files claims
     */
    AGENT,
    
    /**
     * Farmer who purchases insurance through agents
     */
    FARMER,
    
    /**
     * Officer who reviews and approves/rejects claims
     */
    CLAIM_OFFICER
}
