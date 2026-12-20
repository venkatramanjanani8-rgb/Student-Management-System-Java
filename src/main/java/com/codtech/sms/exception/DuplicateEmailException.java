package com.codtech.sms.exception;

/**
 * Thrown when attempting to save or update a student with an email already in use.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
