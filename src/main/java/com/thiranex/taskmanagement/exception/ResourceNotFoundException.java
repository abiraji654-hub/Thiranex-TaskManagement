package com.thiranex.taskmanagement.exception;

/**
 * Thrown when a requested task or user resource does not exist
 * or does not belong to the authenticated user.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
