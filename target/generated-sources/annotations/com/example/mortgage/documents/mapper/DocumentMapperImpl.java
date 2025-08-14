package com.example.mortgage.documents.mapper;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.documents.domain.DocumentEntity;
import com.example.mortgage.documents.dto.DocumentDto;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-14T03:44:14+0300",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.42.50.v20250729-0351, environment: Java 21.0.8 (Eclipse Adoptium)"
)
@Component
public class DocumentMapperImpl implements DocumentMapper {

    @Override
    public DocumentDto toDto(DocumentEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DocumentDto documentDto = new DocumentDto();

        documentDto.applicationId = entityApplicationId( entity );
        documentDto.id = entity.getId();
        documentDto.documentType = entity.getDocumentType();
        documentDto.fileName = entity.getFileName();
        documentDto.fileType = entity.getFileType();
        documentDto.fileSize = entity.getFileSize();
        documentDto.presignedUrl = entity.getPresignedUrl();
        documentDto.uploadStatus = entity.getUploadStatus();
        documentDto.createdAt = entity.getCreatedAt();
        documentDto.updatedAt = entity.getUpdatedAt();

        return documentDto;
    }

    @Override
    public DocumentEntity toEntity(DocumentDto dto) {
        if ( dto == null ) {
            return null;
        }

        DocumentEntity.DocumentEntityBuilder documentEntity = DocumentEntity.builder();

        documentEntity.documentType( dto.documentType );
        documentEntity.fileName( dto.fileName );
        documentEntity.fileSize( dto.fileSize );
        documentEntity.fileType( dto.fileType );
        documentEntity.presignedUrl( dto.presignedUrl );

        return documentEntity.build();
    }

    private UUID entityApplicationId(DocumentEntity documentEntity) {
        if ( documentEntity == null ) {
            return null;
        }
        ApplicationEntity application = documentEntity.getApplication();
        if ( application == null ) {
            return null;
        }
        UUID id = application.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
