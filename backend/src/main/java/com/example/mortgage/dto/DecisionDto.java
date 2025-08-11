package com.example.mortgage.dto;

import com.example.mortgage.domain.enums.DecisionType;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DecisionDto {
    
    public UUID id;
    
    public UUID applicationId;
    
    public UUID officerId;
    
    public String officerName;
    
    @NotNull(message = "Decision is required")
    public DecisionType decision;
    
    public String comments;
    
    public OffsetDateTime decisionDate;
    
    public OffsetDateTime createdAt;
    
    // Constructors
    public DecisionDto() {}
    
    public DecisionDto(UUID id, UUID applicationId, UUID officerId, String officerName, 
                      DecisionType decision, String comments, OffsetDateTime decisionDate, 
                      OffsetDateTime createdAt) {
        this.id = id;
        this.applicationId = applicationId;
        this.officerId = officerId;
        this.officerName = officerName;
        this.decision = decision;
        this.comments = comments;
        this.decisionDate = decisionDate;
        this.createdAt = createdAt;
    }
}
