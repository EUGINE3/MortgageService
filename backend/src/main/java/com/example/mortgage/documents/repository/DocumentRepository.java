package com.example.mortgage.documents.repository;

import com.example.mortgage.documents.domain.DocumentEntity;
import com.example.mortgage.shared.common.enums.DocumentType;
import com.example.mortgage.shared.common.enums.UploadStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<DocumentEntity, UUID> {

    /**
     * Find documents by application ID.
     */
    List<DocumentEntity> findByApplicationId(UUID applicationId);

    /**
     * Find documents by application ID and document type.
     */
    List<DocumentEntity> findByApplicationIdAndDocumentType(UUID applicationId, DocumentType documentType);

    /**
     * Find documents by upload status.
     */
    List<DocumentEntity> findByUploadStatus(UploadStatus uploadStatus);

    /**
     * Count documents by application ID.
     */
    long countByApplicationId(UUID applicationId);

    /**
     * Check if a document of specific type exists for an application.
     */
    boolean existsByApplicationIdAndDocumentType(UUID applicationId, DocumentType documentType);
}
