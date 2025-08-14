package com.example.mortgage.documents.controller;

import com.example.mortgage.documents.dto.DocumentDto;
import com.example.mortgage.documents.service.DocumentService;
import com.example.mortgage.shared.common.enums.DocumentType;
import com.example.mortgage.shared.common.enums.UploadStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing documents.
 */
@RestController
@RequestMapping("/api/v1/applications/{applicationId}/documents")
@Tag(name = "Documents", description = "Document management for mortgage applications")
@SecurityRequirement(name = "bearerAuth")
public class DocumentController {

    private static final Logger logger = LoggerFactory.getLogger(DocumentController.class);
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @Operation(summary = "Upload a new document", description = "Upload a new document for a mortgage application.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Document uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Application not found")
    })
    @PostMapping
    public ResponseEntity<DocumentDto> uploadDocument(
            @Parameter(description = "Application ID") @PathVariable UUID applicationId,
            @Valid @RequestBody DocumentDto dto) {
        logger.info("Uploading document for application: {} - type: {}", applicationId, dto.documentType);
        DocumentDto created = documentService.create(applicationId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Get document by ID", description = "Retrieve a document by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DocumentDto> getDocumentById(
            @Parameter(description = "Application ID") @PathVariable UUID applicationId,
            @Parameter(description = "Document ID") @PathVariable UUID id) {
        logger.debug("Retrieving document with ID: {}", id);
        DocumentDto document = documentService.getById(id);
        return ResponseEntity.ok(document);
    }

    @Operation(summary = "List documents for application", description = "Get all documents for a specific application.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Documents retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Application not found")
    })
    @GetMapping
    public ResponseEntity<List<DocumentDto>> getDocuments(
            @Parameter(description = "Application ID") @PathVariable UUID applicationId,
            @Parameter(description = "Filter by document type") @RequestParam(required = false) DocumentType documentType) {
        logger.debug("Retrieving documents for application: {}", applicationId);
        
        List<DocumentDto> documents;
        if (documentType != null) {
            documents = documentService.getByApplicationIdAndType(applicationId, documentType);
        } else {
            documents = documentService.getByApplicationId(applicationId);
        }
        
        return ResponseEntity.ok(documents);
    }

    @Operation(summary = "Update document upload status", description = "Update the upload status of a document.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Document status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<DocumentDto> updateDocumentStatus(
            @Parameter(description = "Application ID") @PathVariable UUID applicationId,
            @Parameter(description = "Document ID") @PathVariable UUID id,
            @Parameter(description = "New upload status") @RequestParam UploadStatus uploadStatus) {
        logger.info("Updating document status: {} - status: {}", id, uploadStatus);
        DocumentDto updated = documentService.updateUploadStatus(id, uploadStatus);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete document", description = "Delete a document from an application.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Document deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Document not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @Parameter(description = "Application ID") @PathVariable UUID applicationId,
            @Parameter(description = "Document ID") @PathVariable UUID id) {
        logger.info("Deleting document with ID: {}", id);
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
