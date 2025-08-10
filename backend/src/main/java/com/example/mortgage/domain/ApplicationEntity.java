package com.example.mortgage.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "applications")
public class ApplicationEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String nationalId;

    @Column(nullable = false)
    private String status; // SUBMITTED, APPROVED, REJECTED

    @Column(nullable = false)
    private OffsetDateTime createdAt;

    // getters and setters omitted for brevity
    public ApplicationEntity() {}
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
