package com.example.mortgage.applications.service;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.users.domain.UserEntity;
import com.example.mortgage.shared.common.enums.ApplicationStatus;
import com.example.mortgage.applications.dto.ApplicationDto;
import com.example.mortgage.decisions.dto.DecisionRequestDto;
import com.example.mortgage.shared.exception.ApplicationNotFoundException;
import com.example.mortgage.shared.exception.UnauthorizedAccessException;
import com.example.mortgage.shared.exception.InvalidApplicationStateException;
import com.example.mortgage.applications.mapper.ApplicationMapper;
import com.example.mortgage.applications.repository.ApplicationRepository;
import com.example.mortgage.users.repository.UserRepository;
import com.example.mortgage.shared.security.SecurityUtils;
import com.example.mortgage.decisions.service.DecisionService;
import com.example.mortgage.shared.event.EventPublishingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Service for managing mortgage applications.
 */
@Service
@Transactional
public class ApplicationService {

        private static final Logger logger = LoggerFactory.getLogger(ApplicationService.class);

        private final ApplicationRepository applicationRepository;
        private final UserRepository userRepository;
        private final ApplicationMapper applicationMapper;
        private final EventPublishingService eventPublishingService;
        private final DecisionService decisionService;

        public ApplicationService(ApplicationRepository applicationRepository,
                        UserRepository userRepository,
                        ApplicationMapper applicationMapper,
                        EventPublishingService eventPublishingService,
                        DecisionService decisionService) {
                this.applicationRepository = applicationRepository;
                this.userRepository = userRepository;
                this.applicationMapper = applicationMapper;
                this.eventPublishingService = eventPublishingService;
                this.decisionService = decisionService;
        }

        /**
         * Create a new mortgage application.
         */
        @PreAuthorize("hasRole('APPLICANT')")
        public ApplicationDto create(ApplicationDto dto) {
                logger.info("Creating new application for national ID: {}", dto.nationalId);

                // Get current user
                UUID currentUserId = SecurityUtils.getCurrentUserId()
                                .orElseThrow(() -> new UnauthorizedAccessException("User not authenticated"));

                UserEntity applicant = userRepository.findById(currentUserId)
                                .orElseThrow(() -> new UnauthorizedAccessException("User not found"));

                // Validate business rules
                validateApplicationCreation(dto, applicant);

                // Create application entity
                ApplicationEntity application = applicationMapper.toEntity(dto);
                application.setApplicant(applicant);
                application.setStatus(ApplicationStatus.SUBMITTED);

                // Save application
                ApplicationEntity savedApplication = applicationRepository.save(application);

                // Publish event
                eventPublishingService.publishApplicationCreated(savedApplication);

                logger.info("Application created with ID: {}", savedApplication.getId());
                return applicationMapper.toDto(savedApplication);
        }

        /**
         * Get application by ID with access control.
         */
        @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and @applicationService.isOwner(#id))")
        @Transactional(readOnly = true)
        public ApplicationDto getById(UUID id) {
                logger.debug("Retrieving application with ID: {}", id);

                ApplicationEntity application = applicationRepository.findById(id)
                                .orElseThrow(() -> new ApplicationNotFoundException(
                                                "Application not found with ID: " + id));

                return applicationMapper.toDto(application);
        }

        /**
         * Get applications with filtering and pagination.
         */
        @PreAuthorize("hasRole('OFFICER')")
        @Transactional(readOnly = true)
        public Page<ApplicationDto> getApplications(ApplicationStatus status,
                        OffsetDateTime createdFrom,
                        OffsetDateTime createdTo,
                        String nationalId,
                        Pageable pageable) {
                logger.debug(
                                "Retrieving applications with filters - status: {}, createdFrom: {}, createdTo: {}, nationalId: {}",
                                status, createdFrom, createdTo, nationalId);

                Page<ApplicationEntity> applications = applicationRepository.findApplicationsWithFilters(
                                status, createdFrom, createdTo, nationalId, pageable);

                return applications.map(applicationMapper::toDto);
        }

        /**
         * Get applications for current applicant.
         */
        @PreAuthorize("hasRole('APPLICANT')")
        @Transactional(readOnly = true)
        public Page<ApplicationDto> getMyApplications(ApplicationStatus status,
                        OffsetDateTime createdFrom,
                        OffsetDateTime createdTo,
                        Pageable pageable) {
                UUID currentUserId = SecurityUtils.getCurrentUserId()
                                .orElseThrow(() -> new UnauthorizedAccessException("User not authenticated"));

                logger.debug("Retrieving applications for user: {}", currentUserId);

                Page<ApplicationEntity> applications = applicationRepository.findByApplicantIdWithFilters(
                                currentUserId, status, createdFrom, createdTo, pageable);

                return applications.map(applicationMapper::toDto);
        }

        /**
         * Make a decision on an application.
         */
        @PreAuthorize("hasRole('OFFICER')")
        public ApplicationDto makeDecision(UUID applicationId, DecisionRequestDto decisionRequest) {
                logger.info("Making decision on application: {} - decision: {}", applicationId,
                                decisionRequest.decision);

                ApplicationEntity application = applicationRepository.findById(applicationId)
                                .orElseThrow(() -> new ApplicationNotFoundException(
                                                "Application not found with ID: " + applicationId));

                // Validate application state
                if (application.isFinalStatus()) {
                        throw new InvalidApplicationStateException(
                                        "Cannot make decision on application in final status: "
                                                        + application.getStatus());
                }

                // Create decision
                decisionService.createDecision(application, decisionRequest);

                // Update application status
                ApplicationStatus newStatus = decisionRequest.decision == com.example.mortgage.domain.enums.DecisionType.APPROVED
                                ? ApplicationStatus.APPROVED
                                : ApplicationStatus.REJECTED;

                application.setStatus(newStatus);
                ApplicationEntity updatedApplication = applicationRepository.save(application);

                // Publish event
                eventPublishingService.publishApplicationUpdated(updatedApplication);

                logger.info("Decision made on application: {} - new status: {}", applicationId, newStatus);
                return applicationMapper.toDto(updatedApplication);
        }

        /**
         * Check if current user is the owner of the application.
         */
        public boolean isOwner(UUID applicationId) {
                UUID currentUserId = SecurityUtils.getCurrentUserId().orElse(null);
                if (currentUserId == null) {
                        return false;
                }

                return applicationRepository.findById(applicationId)
                                .map(app -> app.getApplicant().getId().equals(currentUserId))
                                .orElse(false);
        }

        private void validateApplicationCreation(ApplicationDto dto, UserEntity applicant) {
                // Check if user already has a pending application with same national ID
                boolean hasExistingApplication = applicationRepository.existsByNationalIdAndStatus(
                                dto.nationalId, ApplicationStatus.SUBMITTED);

                if (hasExistingApplication) {
                        throw new InvalidApplicationStateException(
                                        "An application with this national ID is already pending");
                }

                // Validate that national ID matches user's national ID if available
                if (applicant.getNationalId() != null && !applicant.getNationalId().equals(dto.nationalId)) {
                        throw new InvalidApplicationStateException("National ID does not match user profile");
                }
        }
}
