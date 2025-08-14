package com.example.mortgage.documents.service;

import com.example.mortgage.documents.domain.DocumentEntity;
import com.example.mortgage.documents.dto.DocumentDto;
import com.example.mortgage.documents.mapper.DocumentMapper;
import com.example.mortgage.documents.repository.DocumentRepository;
import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.applications.repository.ApplicationRepository;
import com.example.mortgage.shared.common.enums.DocumentType;
import com.example.mortgage.shared.common.enums.UploadStatus;
import com.example.mortgage.shared.exception.DocumentNotFoundException;
import com.example.mortgage.shared.exception.ApplicationNotFoundException;
import com.example.mortgage.shared.exception.UnauthorizedAccessException;
import com.example.mortgage.shared.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing documents.
 */
@Service
@Transactional
public class DocumentService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentRepository documentRepository;
    private final ApplicationRepository applicationRepository;
    private final DocumentMapper documentMapper;

    public DocumentService(DocumentRepository documentRepository, 
                          ApplicationRepository applicationRepository,
                          DocumentMapper documentMapper) {
        this.documentRepository = documentRepository;
        this.applicationRepository = applicationRepository;
        this.documentMapper = documentMapper;
    }

    /**
     * Create a new document for an application.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and @applicationService.isOwner(#applicationId))")
    public DocumentDto create(UUID applicationId, DocumentDto dto) {
        logger.info("Creating new document for application: {} - type: {}", applicationId, dto.documentType);

        // Verify application exists
        ApplicationEntity application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + applicationId));

        // Create document entity
        DocumentEntity document = documentMapper.toEntity(dto);
        document.setApplication(application);
        document.setUploadStatus(UploadStatus.PENDING);

        // Save document
        DocumentEntity savedDocument = documentRepository.save(document);

        logger.info("Document created with ID: {}", savedDocument.getId());
        return documentMapper.toDto(savedDocument);
    }

    /**
     * Get document by ID.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and @applicationService.isOwner(#document.application.id))")
    @Transactional(readOnly = true)
    public DocumentDto getById(UUID id) {
        logger.debug("Retrieving document with ID: {}", id);

        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + id));

        return documentMapper.toDto(document);
    }

    /**
     * Get documents by application ID.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and @applicationService.isOwner(#applicationId))")
    @Transactional(readOnly = true)
    public List<DocumentDto> getByApplicationId(UUID applicationId) {
        logger.debug("Retrieving documents for application: {}", applicationId);

        // Verify application exists
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApplicationNotFoundException("Application not found with ID: " + applicationId);
        }

        List<DocumentEntity> documents = documentRepository.findByApplicationId(applicationId);
        return documents.stream()
                .map(documentMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get documents by application ID and document type.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and @applicationService.isOwner(#applicationId))")
    @Transactional(readOnly = true)
    public List<DocumentDto> getByApplicationIdAndType(UUID applicationId, DocumentType documentType) {
        logger.debug("Retrieving documents for application: {} - type: {}", applicationId, documentType);

        // Verify application exists
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApplicationNotFoundException("Application not found with ID: " + applicationId);
        }

        List<DocumentEntity> documents = documentRepository.findByApplicationIdAndDocumentType(applicationId, documentType);
        return documents.stream()
                .map(documentMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Update document upload status.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and @applicationService.isOwner(#document.application.id))")
    public DocumentDto updateUploadStatus(UUID id, UploadStatus uploadStatus) {
        logger.info("Updating document upload status: {} - status: {}", id, uploadStatus);

        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + id));

        document.setUploadStatus(uploadStatus);
        DocumentEntity updatedDocument = documentRepository.save(document);

        logger.info("Document upload status updated: {} - new status: {}", id, uploadStatus);
        return documentMapper.toDto(updatedDocument);
    }

    /**
     * Delete document.
     */
    @PreAuthorize("hasRole('OFFICER') or (hasRole('APPLICANT') and @applicationService.isOwner(#document.application.id))")
    public void delete(UUID id) {
        logger.info("Deleting document with ID: {}", id);

        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new DocumentNotFoundException("Document not found with ID: " + id));

        documentRepository.delete(document);
        logger.info("Document deleted with ID: {}", id);
    }

    /**
     * Check if document exists for application and type.
     */
    @Transactional(readOnly = true)
    public boolean existsByApplicationIdAndType(UUID applicationId, DocumentType documentType) {
        return documentRepository.existsByApplicationIdAndDocumentType(applicationId, documentType);
    }

    /**
     * Count documents by application ID.
     */
    @Transactional(readOnly = true)
    public long countByApplicationId(UUID applicationId) {
        return documentRepository.countByApplicationId(applicationId);
    }
}
