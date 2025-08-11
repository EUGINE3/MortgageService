package com.example.mortgage.domain;

import com.example.mortgage.domain.enums.DecisionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Entity representing a decision made on a mortgage application.
 */
@Entity
@Table(name = "decisions")
public class DecisionEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @NotNull(message = "Application is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationEntity application;
    
    @NotNull(message = "Officer is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "officer_id", nullable = false)
    private UserEntity officer;
    
    @NotNull(message = "Decision is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DecisionType decision;
    
    @Column(columnDefinition = "TEXT")
    private String comments;
    
    @NotNull(message = "Decision date is required")
    @Column(name = "decision_date", nullable = false)
    private OffsetDateTime decisionDate;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;
    
    // Constructors
    public DecisionEntity() {}
    
    public DecisionEntity(ApplicationEntity application, UserEntity officer, DecisionType decision, String comments) {
        this.application = application;
        this.officer = officer;
        this.decision = decision;
        this.comments = comments;
        this.decisionDate = OffsetDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public ApplicationEntity getApplication() { return application; }
    public void setApplication(ApplicationEntity application) { this.application = application; }
    
    public UserEntity getOfficer() { return officer; }
    public void setOfficer(UserEntity officer) { this.officer = officer; }
    
    public DecisionType getDecision() { return decision; }
    public void setDecision(DecisionType decision) { this.decision = decision; }
    
    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
    
    public OffsetDateTime getDecisionDate() { return decisionDate; }
    public void setDecisionDate(OffsetDateTime decisionDate) { this.decisionDate = decisionDate; }
    
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    
    // Helper methods
    public boolean isApproved() {
        return DecisionType.APPROVED.equals(decision);
    }
    
    public boolean isRejected() {
        return DecisionType.REJECTED.equals(decision);
    }
    
    public String getOfficerName() {
        return officer != null ? officer.getFullName() : null;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DecisionEntity that = (DecisionEntity) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "DecisionEntity{" +
                "id=" + id +
                ", decision=" + decision +
                ", decisionDate=" + decisionDate +
                ", createdAt=" + createdAt +
                '}';
    }
}
