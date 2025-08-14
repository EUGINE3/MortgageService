package com.example.mortgage.decisions.domain;

import com.example.mortgage.shared.common.enums.DecisionType;
import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.users.domain.UserEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Entity representing a decision made on a mortgage application.
 */
@Entity
@Table(name = "decisions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = { "application", "officer" })
public class DecisionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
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

    // Convenience constructor
    public DecisionEntity(ApplicationEntity application, UserEntity officer, DecisionType decision, String comments) {
        this.application = application;
        this.officer = officer;
        this.decision = decision;
        this.comments = comments;
        this.decisionDate = OffsetDateTime.now();
    }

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
}
