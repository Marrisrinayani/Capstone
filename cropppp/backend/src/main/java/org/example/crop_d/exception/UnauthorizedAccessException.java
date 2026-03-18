package org.example.crop_d.exception;

/**
 * Exception thrown when a user attempts an unauthorized action
 */
public class UnauthorizedAccessException extends RuntimeException {
    
    public UnauthorizedAccessException(String message) {
        super(message);
    }
    
    public UnauthorizedAccessException() {
        super("You are not authorized to perform this action");
    }
}
