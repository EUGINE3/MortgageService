package com.example.mortgage.applications.mapper;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.applications.dto.ApplicationDto;
import com.example.mortgage.decisions.domain.DecisionEntity;
import com.example.mortgage.decisions.dto.DecisionDto;
import com.example.mortgage.decisions.mapper.DecisionMapper;
import com.example.mortgage.documents.domain.DocumentEntity;
import com.example.mortgage.documents.dto.DocumentDto;
import com.example.mortgage.documents.mapper.DocumentMapper;
import com.example.mortgage.users.domain.UserEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-14T03:01:30+0300",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.42.50.v20250729-0351, environment: Java 21.0.8 (Eclipse Adoptium)"
)
@Component
public class ApplicationMapperImpl implements ApplicationMapper {

    @Autowired
    private DocumentMapper documentMapper;
    @Autowired
    private DecisionMapper decisionMapper;

    @Override
    public ApplicationDto toDto(ApplicationEntity entity) {
        if ( entity == null ) {
            return null;
        }

        ApplicationDto applicationDto = new ApplicationDto();

        applicationDto.applicantId = entityApplicantId( entity );
        applicationDto.id = entity.getId();
        applicationDto.nationalId = entity.getNationalId();
        applicationDto.firstName = entity.getFirstName();
        applicationDto.lastName = entity.getLastName();
        applicationDto.email = entity.getEmail();
        applicationDto.phoneNumber = entity.getPhoneNumber();
        applicationDto.annualIncome = entity.getAnnualIncome();
        applicationDto.employmentStatus = entity.getEmploymentStatus();
        applicationDto.loanAmount = entity.getLoanAmount();
        applicationDto.loanPurpose = entity.getLoanPurpose();
        applicationDto.propertyAddress = entity.getPropertyAddress();
        applicationDto.propertyValue = entity.getPropertyValue();
        applicationDto.status = entity.getStatus();
        applicationDto.createdAt = entity.getCreatedAt();
        applicationDto.updatedAt = entity.getUpdatedAt();
        applicationDto.version = entity.getVersion();
        applicationDto.documents = documentEntityListToDocumentDtoList( entity.getDocuments() );
        applicationDto.decisions = decisionEntityListToDecisionDtoList( entity.getDecisions() );

        applicationDto.applicantName = entity.getApplicant() != null ? entity.getApplicant().getFullName() : null;

        return applicationDto;
    }

    @Override
    public ApplicationEntity toEntity(ApplicationDto dto) {
        if ( dto == null ) {
            return null;
        }

        ApplicationEntity.ApplicationEntityBuilder applicationEntity = ApplicationEntity.builder();

        applicationEntity.annualIncome( dto.annualIncome );
        applicationEntity.email( dto.email );
        applicationEntity.employmentStatus( dto.employmentStatus );
        applicationEntity.firstName( dto.firstName );
        applicationEntity.lastName( dto.lastName );
        applicationEntity.loanAmount( dto.loanAmount );
        applicationEntity.loanPurpose( dto.loanPurpose );
        applicationEntity.nationalId( dto.nationalId );
        applicationEntity.phoneNumber( dto.phoneNumber );
        applicationEntity.propertyAddress( dto.propertyAddress );
        applicationEntity.propertyValue( dto.propertyValue );

        return applicationEntity.build();
    }

    @Override
    public void updateEntity(ApplicationDto dto, ApplicationEntity entity) {
        if ( dto == null ) {
            return;
        }

        entity.setAnnualIncome( dto.annualIncome );
        entity.setEmail( dto.email );
        entity.setEmploymentStatus( dto.employmentStatus );
        entity.setFirstName( dto.firstName );
        entity.setLastName( dto.lastName );
        entity.setLoanAmount( dto.loanAmount );
        entity.setLoanPurpose( dto.loanPurpose );
        entity.setNationalId( dto.nationalId );
        entity.setPhoneNumber( dto.phoneNumber );
        entity.setPropertyAddress( dto.propertyAddress );
        entity.setPropertyValue( dto.propertyValue );
        entity.setStatus( dto.status );
        entity.setVersion( dto.version );
    }

    private UUID entityApplicantId(ApplicationEntity applicationEntity) {
        if ( applicationEntity == null ) {
            return null;
        }
        UserEntity applicant = applicationEntity.getApplicant();
        if ( applicant == null ) {
            return null;
        }
        UUID id = applicant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    protected List<DocumentDto> documentEntityListToDocumentDtoList(List<DocumentEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DocumentDto> list1 = new ArrayList<DocumentDto>( list.size() );
        for ( DocumentEntity documentEntity : list ) {
            list1.add( documentMapper.toDto( documentEntity ) );
        }

        return list1;
    }

    protected List<DecisionDto> decisionEntityListToDecisionDtoList(List<DecisionEntity> list) {
        if ( list == null ) {
            return null;
        }

        List<DecisionDto> list1 = new ArrayList<DecisionDto>( list.size() );
        for ( DecisionEntity decisionEntity : list ) {
            list1.add( decisionMapper.toDto( decisionEntity ) );
        }

        return list1;
    }
}
