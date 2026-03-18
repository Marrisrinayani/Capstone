package org.example.crop_d.enums;

/**
 * Subscription Status Enumeration
 * Tracks the lifecycle status of policy subscriptions
 */
public enum SubscriptionStatus {
    /**
     * Subscription is currently active
     */
    ACTIVE,
    
    /**
     * Subscription has expired
     */
    EXPIRED,
    
    /**
     * Subscription was cancelled
     */
    CANCELLED
}
