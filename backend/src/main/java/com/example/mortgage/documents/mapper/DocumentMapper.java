package com.example.mortgage.documents.mapper;

import com.example.mortgage.documents.domain.DocumentEntity;
import com.example.mortgage.documents.dto.DocumentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for converting between DocumentEntity and DocumentDto.
 */
@Mapper(componentModel = "spring")
public interface DocumentMapper {

    @Mapping(target = "applicationId", source = "application.id")
    DocumentDto toDto(DocumentEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "uploadStatus", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    DocumentEntity toEntity(DocumentDto dto);
}
