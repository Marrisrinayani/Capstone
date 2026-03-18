package org.example.crop_d.exception;

/**
 * Exception thrown when attempting to file a claim on an expired subscription
 */
public class SubscriptionExpiredException extends RuntimeException {
    
    public SubscriptionExpiredException() {
        super("Cannot file claim on expired policy subscription");
    }
    
    public SubscriptionExpiredException(String message) {
        super(message);
    }
}
