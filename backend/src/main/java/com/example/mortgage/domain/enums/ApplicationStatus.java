package com.example.mortgage.domain.enums;

/**
 * Enumeration representing the various states of a mortgage application.
 */
public enum ApplicationStatus {
    /**
     * Application has been submitted by the applicant
     */
    SUBMITTED,
    
    /**
     * Application is currently being reviewed by an officer
     */
    UNDER_REVIEW,
    
    /**
     * Application has been approved
     */
    APPROVED,
    
    /**
     * Application has been rejected
     */
    REJECTED,
    
    /**
     * Application has been cancelled by the applicant
     */
    CANCELLED
}
