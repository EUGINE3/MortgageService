package com.example.mortgage.applications.controller;

import com.example.mortgage.shared.common.enums.ApplicationStatus;
import com.example.mortgage.applications.dto.ApplicationDto;
import com.example.mortgage.decisions.dto.DecisionRequestDto;
import com.example.mortgage.applications.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * REST controller for managing mortgage applications.
 */
@RestController
@RequestMapping("/api/v1/applications")
@Tag(name = "Applications", description = "Mortgage application management")
@SecurityRequirement(name = "bearerAuth")
public class ApplicationController {

        private static final Logger logger = LoggerFactory.getLogger(ApplicationController.class);
        private final ApplicationService applicationService;

        public ApplicationController(ApplicationService applicationService) {
                this.applicationService = applicationService;
        }

        @Operation(summary = "Create a new mortgage application", description = "Submit a new mortgage application. Only applicants can create applications.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Application created successfully"),
                        @ApiResponse(responseCode = "400", description = "Invalid application data"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized"),
                        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
                        @ApiResponse(responseCode = "409", description = "Conflict - application already exists")
        })
        @PostMapping
        public ResponseEntity<ApplicationDto> createApplication(@Valid @RequestBody ApplicationDto dto) {
                logger.info("Creating new application for national ID: {}", dto.nationalId);
                ApplicationDto created = applicationService.create(dto);
                return ResponseEntity.status(HttpStatus.CREATED).body(created);
        }

        @Operation(summary = "Get application by ID", description = "Retrieve a specific application. Applicants can only view their own applications, officers can view all.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Application found"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized"),
                        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
                        @ApiResponse(responseCode = "404", description = "Application not found")
        })
        @GetMapping("/{id}")
        public ResponseEntity<ApplicationDto> getApplicationById(
                        @Parameter(description = "Application ID") @PathVariable UUID id) {
                logger.debug("Retrieving application with ID: {}", id);
                ApplicationDto application = applicationService.getById(id);
                return ResponseEntity.ok(application);
        }

        @Operation(summary = "List all applications with filtering", description = "Get a paginated list of applications with optional filtering. Only available to officers.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Applications retrieved successfully"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized"),
                        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
        })
        @GetMapping
        public ResponseEntity<Page<ApplicationDto>> getApplications(
                        @Parameter(description = "Filter by application status") @RequestParam(required = false) ApplicationStatus status,

                        @Parameter(description = "Filter by creation date from (ISO 8601 format)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime createdFrom,

                        @Parameter(description = "Filter by creation date to (ISO 8601 format)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime createdTo,

                        @Parameter(description = "Filter by national ID") @RequestParam(required = false) String nationalId,

                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

                logger.debug(
                                "Retrieving applications with filters - status: {}, createdFrom: {}, createdTo: {}, nationalId: {}",
                                status, createdFrom, createdTo, nationalId);

                Page<ApplicationDto> applications = applicationService.getApplications(
                                status, createdFrom, createdTo, nationalId, pageable);

                return ResponseEntity.ok(applications);
        }

        @Operation(summary = "Get my applications", description = "Get applications for the current authenticated applicant with optional filtering.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Applications retrieved successfully"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized"),
                        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
        })
        @GetMapping("/my")
        public ResponseEntity<Page<ApplicationDto>> getMyApplications(
                        @Parameter(description = "Filter by application status") @RequestParam(required = false) ApplicationStatus status,

                        @Parameter(description = "Filter by creation date from (ISO 8601 format)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime createdFrom,

                        @Parameter(description = "Filter by creation date to (ISO 8601 format)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime createdTo,

                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

                logger.debug("Retrieving applications for current user");

                Page<ApplicationDto> applications = applicationService.getMyApplications(
                                status, createdFrom, createdTo, pageable);

                return ResponseEntity.ok(applications);
        }

        @Operation(summary = "Make a decision on an application", description = "Approve or reject an application. Only available to officers.")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Decision made successfully"),
                        @ApiResponse(responseCode = "400", description = "Invalid decision data or application state"),
                        @ApiResponse(responseCode = "401", description = "Unauthorized"),
                        @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
                        @ApiResponse(responseCode = "404", description = "Application not found")
        })
        @PatchMapping("/{id}/decision")
        public ResponseEntity<ApplicationDto> makeDecision(
                        @Parameter(description = "Application ID") @PathVariable UUID id,
                        @Valid @RequestBody DecisionRequestDto decisionRequest) {

                logger.info("Making decision on application: {} - decision: {}", id, decisionRequest.decision);

                ApplicationDto updatedApplication = applicationService.makeDecision(id, decisionRequest);
                return ResponseEntity.ok(updatedApplication);
        }
}
