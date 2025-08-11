package com.example.mortgage.repository;

import com.example.mortgage.domain.DecisionEntity;
import com.example.mortgage.domain.enums.DecisionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DecisionRepository extends JpaRepository<DecisionEntity, UUID> {
    
    /**
     * Find decisions by application ID.
     */
    List<DecisionEntity> findByApplicationId(UUID applicationId);
    
    /**
     * Find the latest decision for an application.
     */
    Optional<DecisionEntity> findTopByApplicationIdOrderByDecisionDateDesc(UUID applicationId);
    
    /**
     * Find decisions by officer ID.
     */
    List<DecisionEntity> findByOfficerId(UUID officerId);
    
    /**
     * Find decisions by officer ID with pagination.
     */
    Page<DecisionEntity> findByOfficerId(UUID officerId, Pageable pageable);
    
    /**
     * Find decisions by decision type.
     */
    List<DecisionEntity> findByDecision(DecisionType decision);
    
    /**
     * Find decisions made between dates.
     */
    List<DecisionEntity> findByDecisionDateBetween(OffsetDateTime from, OffsetDateTime to);
    
    /**
     * Count decisions by officer and decision type.
     */
    @Query("SELECT COUNT(d) FROM DecisionEntity d WHERE d.officer.id = :officerId AND d.decision = :decision")
    long countByOfficerIdAndDecision(@Param("officerId") UUID officerId, @Param("decision") DecisionType decision);
    
    /**
     * Check if a decision exists for an application.
     */
    boolean existsByApplicationId(UUID applicationId);
}
