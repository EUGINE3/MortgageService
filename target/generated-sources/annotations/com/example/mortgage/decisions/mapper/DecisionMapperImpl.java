package com.example.mortgage.decisions.mapper;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.decisions.domain.DecisionEntity;
import com.example.mortgage.decisions.dto.DecisionDto;
import com.example.mortgage.users.domain.UserEntity;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-14T03:01:30+0300",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.42.50.v20250729-0351, environment: Java 21.0.8 (Eclipse Adoptium)"
)
@Component
public class DecisionMapperImpl implements DecisionMapper {

    @Override
    public DecisionDto toDto(DecisionEntity entity) {
        if ( entity == null ) {
            return null;
        }

        DecisionDto decisionDto = new DecisionDto();

        decisionDto.applicationId = entityApplicationId( entity );
        decisionDto.officerId = entityOfficerId( entity );
        decisionDto.id = entity.getId();
        decisionDto.decision = entity.getDecision();
        decisionDto.comments = entity.getComments();
        decisionDto.decisionDate = entity.getDecisionDate();
        decisionDto.createdAt = entity.getCreatedAt();

        decisionDto.officerName = entity.getOfficer() != null ? entity.getOfficer().getFullName() : null;

        return decisionDto;
    }

    @Override
    public DecisionEntity toEntity(DecisionDto dto) {
        if ( dto == null ) {
            return null;
        }

        DecisionEntity.DecisionEntityBuilder decisionEntity = DecisionEntity.builder();

        decisionEntity.comments( dto.comments );
        decisionEntity.decision( dto.decision );

        return decisionEntity.build();
    }

    private UUID entityApplicationId(DecisionEntity decisionEntity) {
        if ( decisionEntity == null ) {
            return null;
        }
        ApplicationEntity application = decisionEntity.getApplication();
        if ( application == null ) {
            return null;
        }
        UUID id = application.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private UUID entityOfficerId(DecisionEntity decisionEntity) {
        if ( decisionEntity == null ) {
            return null;
        }
        UserEntity officer = decisionEntity.getOfficer();
        if ( officer == null ) {
            return null;
        }
        UUID id = officer.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
