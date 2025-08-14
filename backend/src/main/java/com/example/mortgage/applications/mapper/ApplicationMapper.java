package com.example.mortgage.applications.mapper;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.applications.dto.ApplicationDto;
import com.example.mortgage.documents.mapper.DocumentMapper;
import com.example.mortgage.decisions.mapper.DecisionMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Mapper for converting between ApplicationEntity and ApplicationDto.
 */
@Mapper(componentModel = "spring", uses = { DocumentMapper.class, DecisionMapper.class })
public interface ApplicationMapper {

    @Mapping(target = "applicantId", source = "applicant.id")
    @Mapping(target = "applicantName", expression = "java(entity.getApplicant() != null ? entity.getApplicant().getFullName() : null)")
    ApplicationDto toDto(ApplicationEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "applicant", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "decisions", ignore = true)
    ApplicationEntity toEntity(ApplicationDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "applicant", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "decisions", ignore = true)
    void updateEntity(ApplicationDto dto, @MappingTarget ApplicationEntity entity);
}
