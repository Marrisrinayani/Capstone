package org.example.crop_d.enums;

/**
 * User Status Enumeration
 * Tracks the lifecycle status of users
 */
public enum UserStatus {
    /**
     * User is active and can access the system
     */
    ACTIVE,

    /**
     * User application is pending approval (for agents)
     */
    PENDING,

    /**
     * User account has been suspended
     */
    SUSPENDED,

    /**
     * User application was rejected (for agents)
     */
    REJECTED,

    /**
     * User has been removed / deactivated
     */
    INACTIVE
}
