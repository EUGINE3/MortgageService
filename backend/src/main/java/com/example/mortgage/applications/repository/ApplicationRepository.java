package com.example.mortgage.applications.repository;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.shared.common.enums.ApplicationStatus;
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
public interface ApplicationRepository extends JpaRepository<ApplicationEntity, UUID> {

        /**
         * Find applications by applicant ID.
         */
        List<ApplicationEntity> findByApplicantId(UUID applicantId);

        /**
         * Find applications by status.
         */
        Page<ApplicationEntity> findByStatus(ApplicationStatus status, Pageable pageable);

        /**
         * Find applications by national ID.
         */
        List<ApplicationEntity> findByNationalId(String nationalId);

        /**
         * Find applications created between dates.
         */
        Page<ApplicationEntity> findByCreatedAtBetween(OffsetDateTime from, OffsetDateTime to, Pageable pageable);

        /**
         * Find applications by status and created date range.
         */
        @Query("SELECT a FROM ApplicationEntity a WHERE " +
                        "(:status IS NULL OR a.status = :status) AND " +
                        "(:createdFrom IS NULL OR a.createdAt >= :createdFrom) AND " +
                        "(:createdTo IS NULL OR a.createdAt <= :createdTo) AND " +
                        "(:nationalId IS NULL OR a.nationalId = :nationalId)")
        Page<ApplicationEntity> findApplicationsWithFilters(
                        @Param("status") ApplicationStatus status,
                        @Param("createdFrom") OffsetDateTime createdFrom,
                        @Param("createdTo") OffsetDateTime createdTo,
                        @Param("nationalId") String nationalId,
                        Pageable pageable);

        /**
         * Find applications by applicant with filters.
         */
        @Query("SELECT a FROM ApplicationEntity a WHERE a.applicant.id = :applicantId AND " +
                        "(:status IS NULL OR a.status = :status) AND " +
                        "(:createdFrom IS NULL OR a.createdAt >= :createdFrom) AND " +
                        "(:createdTo IS NULL OR a.createdAt <= :createdTo)")
        Page<ApplicationEntity> findByApplicantIdWithFilters(
                        @Param("applicantId") UUID applicantId,
                        @Param("status") ApplicationStatus status,
                        @Param("createdFrom") OffsetDateTime createdFrom,
                        @Param("createdTo") OffsetDateTime createdTo,
                        Pageable pageable);

        /**
         * Count applications by status.
         */
        long countByStatus(ApplicationStatus status);

        /**
         * Check if an application exists for a given national ID and status.
         */
        boolean existsByNationalIdAndStatus(String nationalId, ApplicationStatus status);
}
