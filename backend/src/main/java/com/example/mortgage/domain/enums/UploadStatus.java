package com.example.mortgage.domain.enums;

/**
 * Enumeration representing the upload status of documents.
 */
public enum UploadStatus {
    /**
     * Document upload is pending
     */
    PENDING,
    
    /**
     * Document has been successfully uploaded
     */
    UPLOADED,
    
    /**
     * Document upload failed
     */
    FAILED
}
