package com.example.mortgage.dto;

import com.example.mortgage.domain.enums.DocumentType;
import com.example.mortgage.domain.enums.UploadStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentDto {
    
    public UUID id;
    
    public UUID applicationId;
    
    @NotNull(message = "Document type is required")
    public DocumentType documentType;
    
    @NotBlank(message = "File name is required")
    @Size(max = 255, message = "File name must not exceed 255 characters")
    public String fileName;
    
    @NotBlank(message = "File type is required")
    @Size(max = 100, message = "File type must not exceed 100 characters")
    public String fileType;
    
    @NotNull(message = "File size is required")
    @Positive(message = "File size must be positive")
    public Long fileSize;
    
    @NotBlank(message = "Presigned URL is required")
    public String presignedUrl;
    
    public UploadStatus uploadStatus;
    
    public OffsetDateTime createdAt;
    
    public OffsetDateTime updatedAt;
    
    // Constructors
    public DocumentDto() {}
    
    public DocumentDto(UUID id, UUID applicationId, DocumentType documentType, String fileName, 
                      String fileType, Long fileSize, String presignedUrl, UploadStatus uploadStatus, 
                      OffsetDateTime createdAt) {
        this.id = id;
        this.applicationId = applicationId;
        this.documentType = documentType;
        this.fileName = fileName;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.presignedUrl = presignedUrl;
        this.uploadStatus = uploadStatus;
        this.createdAt = createdAt;
    }
}
