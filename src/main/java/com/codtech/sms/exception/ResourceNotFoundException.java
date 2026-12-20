package com.codtech.sms.exception;

/**
 * Thrown when a requested student record cannot be found in the database.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
