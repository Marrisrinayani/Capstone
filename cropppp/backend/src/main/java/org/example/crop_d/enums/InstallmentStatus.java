package org.example.crop_d.enums;

/**
 * Installment Status Enumeration
 * Tracks the payment status of individual installments
 */
public enum InstallmentStatus {
    /**
     * Installment is pending payment
     */
    PENDING,
    
    /**
     * Installment has been paid
     */
    PAID,
    
    /**
     * Installment is overdue
     */
    OVERDUE
}