package com.example.mortgage.applications.domain;

import com.example.mortgage.shared.common.enums.ApplicationStatus;
import com.example.mortgage.users.domain.UserEntity;
import com.example.mortgage.documents.domain.DocumentEntity;
import com.example.mortgage.decisions.domain.DecisionEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity representing a mortgage application.
 */
@Entity
@Table(name = "applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = { "applicant", "documents", "decisions" })
public class ApplicationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @NotNull(message = "Applicant is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", nullable = false)
    private UserEntity applicant;

    @NotBlank(message = "National ID is required")
    @Size(max = 64, message = "National ID must not exceed 64 characters")
    @Column(name = "national_id", nullable = false, length = 64)
    private String nationalId;

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String email;

    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @DecimalMin(value = "0.0", inclusive = false, message = "Annual income must be positive")
    @Digits(integer = 13, fraction = 2, message = "Annual income must have at most 13 integer digits and 2 decimal places")
    @Column(name = "annual_income", precision = 15, scale = 2)
    private BigDecimal annualIncome;

    @Size(max = 50, message = "Employment status must not exceed 50 characters")
    @Column(name = "employment_status", length = 50)
    private String employmentStatus;

    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Loan amount must be positive")
    @Digits(integer = 13, fraction = 2, message = "Loan amount must have at most 13 integer digits and 2 decimal places")
    @Column(name = "loan_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal loanAmount;

    @Size(max = 100, message = "Loan purpose must not exceed 100 characters")
    @Column(name = "loan_purpose", length = 100)
    private String loanPurpose;

    @Column(name = "property_address", columnDefinition = "TEXT")
    private String propertyAddress;

    @DecimalMin(value = "0.0", inclusive = false, message = "Property value must be positive")
    @Digits(integer = 13, fraction = 2, message = "Property value must have at most 13 integer digits and 2 decimal places")
    @Column(name = "property_value", precision = 15, scale = 2)
    private BigDecimal propertyValue;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Version
    @Column(nullable = false)
    private Integer version = 0;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DocumentEntity> documents = new ArrayList<>();

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DecisionEntity> decisions = new ArrayList<>();

    // Helper methods
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public boolean isSubmitted() {
        return ApplicationStatus.SUBMITTED.equals(status);
    }

    public boolean isUnderReview() {
        return ApplicationStatus.UNDER_REVIEW.equals(status);
    }

    public boolean isApproved() {
        return ApplicationStatus.APPROVED.equals(status);
    }

    public boolean isRejected() {
        return ApplicationStatus.REJECTED.equals(status);
    }

    public boolean isCancelled() {
        return ApplicationStatus.CANCELLED.equals(status);
    }

    public boolean isFinalStatus() {
        return isApproved() || isRejected() || isCancelled();
    }

}
