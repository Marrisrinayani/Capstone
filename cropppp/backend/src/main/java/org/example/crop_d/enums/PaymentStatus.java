package org.example.crop_d.enums;

/**
 * Payment Status Enumeration
 * Tracks payment status for subscriptions and claims
 */
public enum PaymentStatus {
    /**
     * Payment is pending
     */
    PENDING,

    /**
     * Payment has been completed
     */
    PAID,

    /**
     * Partial payment has been made
     */
    PARTIAL,

    /**
     * Payment is past its grace period
     */
    OVERDUE,

    /**
     * Payment failed
     */
    FAILED
}
