package com.example.mortgage.decisions.controller;

import com.example.mortgage.decisions.dto.DecisionDto;
import com.example.mortgage.decisions.service.DecisionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing decisions.
 */
@RestController
@RequestMapping("/api/v1/applications/{applicationId}/decisions")
@Tag(name = "Decisions", description = "Decision management for mortgage applications")
@SecurityRequirement(name = "bearerAuth")
public class DecisionController {

    private static final Logger logger = LoggerFactory.getLogger(DecisionController.class);
    private final DecisionService decisionService;

    public DecisionController(DecisionService decisionService) {
        this.decisionService = decisionService;
    }

    @Operation(summary = "Get decisions for application", description = "Retrieve all decisions made on a specific application. Only available to officers and the applicant who owns the application.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Decisions retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Application not found")
    })
    @GetMapping
    public ResponseEntity<List<DecisionDto>> getDecisions(
            @Parameter(description = "Application ID") @PathVariable UUID applicationId) {
        logger.debug("Retrieving decisions for application: {}", applicationId);
        List<DecisionDto> decisions = decisionService.getDecisionsByApplicationId(applicationId);
        return ResponseEntity.ok(decisions);
    }

    @Operation(summary = "Get decision by ID", description = "Retrieve a specific decision by its ID. Only available to officers and the applicant who owns the application.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Decision retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Decision not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DecisionDto> getDecisionById(
            @Parameter(description = "Application ID") @PathVariable UUID applicationId,
            @Parameter(description = "Decision ID") @PathVariable UUID id) {
        logger.debug("Retrieving decision with ID: {}", id);
        DecisionDto decision = decisionService.getById(id);
        return ResponseEntity.ok(decision);
    }
}
