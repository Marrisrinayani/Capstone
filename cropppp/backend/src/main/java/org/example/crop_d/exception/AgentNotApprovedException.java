package org.example.crop_d.exception;

/**
 * Exception thrown when an agent tries to perform actions before being approved
 */
public class AgentNotApprovedException extends RuntimeException {
    
    public AgentNotApprovedException() {
        super("Agent account is not yet approved by admin");
    }
    
    public AgentNotApprovedException(String message) {
        super(message);
    }
}
