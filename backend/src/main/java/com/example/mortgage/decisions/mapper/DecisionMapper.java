package com.example.mortgage.decisions.mapper;

import com.example.mortgage.decisions.domain.DecisionEntity;
import com.example.mortgage.decisions.dto.DecisionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for converting between DecisionEntity and DecisionDto.
 */
@Mapper(componentModel = "spring")
public interface DecisionMapper {

    @Mapping(target = "applicationId", source = "application.id")
    @Mapping(target = "officerId", source = "officer.id")
    @Mapping(target = "officerName", expression = "java(entity.getOfficer() != null ? entity.getOfficer().getFullName() : null)")
    DecisionDto toDto(DecisionEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "application", ignore = true)
    @Mapping(target = "officer", ignore = true)
    @Mapping(target = "decisionDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    DecisionEntity toEntity(DecisionDto dto);
}
