package org.example.crop_d.exception;

/**
 * Exception thrown when attempting to purchase an inactive policy
 */
public class PolicyNotActiveException extends RuntimeException {
    
    public PolicyNotActiveException(String policyCode) {
        super(String.format("Policy '%s' is not active", policyCode));
    }
}
