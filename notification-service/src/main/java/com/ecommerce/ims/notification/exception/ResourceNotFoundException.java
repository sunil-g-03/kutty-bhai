package com.ecommerce.ims.notification.exception;

/**
 * Custom runtime exception thrown when a requested Item resource 
 * cannot be located in the database.
 */
public class ResourceNotFoundException extends RuntimeException {
    
    /**
     * Constructs a new ResourceNotFoundException with a specified detail message.
     *
     * @param message the detail message explaining the cause
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}