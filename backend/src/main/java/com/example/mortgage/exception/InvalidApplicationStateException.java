package com.example.mortgage.exception;

/**
 * Exception thrown when an application is in an invalid state for the requested operation.
 */
public class InvalidApplicationStateException extends RuntimeException {
    
    public InvalidApplicationStateException(String message) {
        super(message);
    }
    
    public InvalidApplicationStateException(String message, Throwable cause) {
        super(message, cause);
    }
}
