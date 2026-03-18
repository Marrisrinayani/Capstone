package org.example.crop_d.exception;

/**
 * Exception thrown when a claim operation is invalid
 */
public class InvalidClaimException extends RuntimeException {
    
    public InvalidClaimException(String message) {
        super(message);
    }
}
