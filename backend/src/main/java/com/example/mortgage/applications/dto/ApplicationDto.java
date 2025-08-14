package com.example.mortgage.applications.dto;

import com.example.mortgage.shared.common.enums.ApplicationStatus;
import com.example.mortgage.documents.dto.DocumentDto;
import com.example.mortgage.decisions.dto.DecisionDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApplicationDto {

    public UUID id;

    @NotBlank(message = "National ID is required")
    @Size(max = 64, message = "National ID must not exceed 64 characters")
    public String nationalId;

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    public String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    public String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    public String email;

    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    public String phoneNumber;

    @DecimalMin(value = "0.0", inclusive = false, message = "Annual income must be positive")
    @Digits(integer = 13, fraction = 2, message = "Annual income must have at most 13 integer digits and 2 decimal places")
    public BigDecimal annualIncome;

    @Size(max = 50, message = "Employment status must not exceed 50 characters")
    public String employmentStatus;

    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Loan amount must be positive")
    @Digits(integer = 13, fraction = 2, message = "Loan amount must have at most 13 integer digits and 2 decimal places")
    public BigDecimal loanAmount;

    @Size(max = 100, message = "Loan purpose must not exceed 100 characters")
    public String loanPurpose;

    public String propertyAddress;

    @DecimalMin(value = "0.0", inclusive = false, message = "Property value must be positive")
    @Digits(integer = 13, fraction = 2, message = "Property value must have at most 13 integer digits and 2 decimal places")
    public BigDecimal propertyValue;

    public ApplicationStatus status;

    public OffsetDateTime createdAt;

    public OffsetDateTime updatedAt;

    public Integer version;

    // Related data
    public UUID applicantId;
    public String applicantName;
    public List<DocumentDto> documents;
    public List<DecisionDto> decisions;

    // Constructors
    public ApplicationDto() {
    }

    public ApplicationDto(UUID id, String nationalId, String firstName, String lastName,
            String email, BigDecimal loanAmount, ApplicationStatus status,
            OffsetDateTime createdAt) {
        this.id = id;
        this.nationalId = nationalId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.loanAmount = loanAmount;
        this.status = status;
        this.createdAt = createdAt;
    }
}
