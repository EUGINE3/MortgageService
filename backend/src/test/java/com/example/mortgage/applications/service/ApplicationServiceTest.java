package com.example.mortgage.applications.service;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.applications.dto.ApplicationDto;
import com.example.mortgage.applications.mapper.ApplicationMapper;
import com.example.mortgage.applications.repository.ApplicationRepository;
import com.example.mortgage.users.domain.UserEntity;
import com.example.mortgage.users.repository.UserRepository;
import com.example.mortgage.shared.common.enums.ApplicationStatus;
import com.example.mortgage.shared.common.enums.UserRole;
import com.example.mortgage.shared.exception.ApplicationNotFoundException;
import com.example.mortgage.shared.security.SecurityUtils;
import com.example.mortgage.decisions.service.DecisionService;
import com.example.mortgage.shared.event.EventPublishingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private ApplicationMapper applicationMapper;
    
    @Mock
    private EventPublishingService eventPublishingService;
    
    @Mock
    private DecisionService decisionService;

    @InjectMocks
    private ApplicationService applicationService;

    private UserEntity testUser;
    private ApplicationEntity testApplication;
    private ApplicationDto testApplicationDto;

    @BeforeEach
    void setUp() {
        testUser = UserEntity.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .firstName("Test")
                .lastName("User")
                .role(UserRole.APPLICANT)
                .isActive(true)
                .build();

        testApplication = ApplicationEntity.builder()
                .id(UUID.randomUUID())
                .applicant(testUser)
                .nationalId("123456789")
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .phoneNumber("1234567890")
                .loanAmount(new BigDecimal("100000"))
                .loanPurpose("Home purchase")
                .propertyAddress("123 Test St")
                .propertyValue(new BigDecimal("200000"))
                .status(ApplicationStatus.SUBMITTED)
                .createdAt(OffsetDateTime.now())
                .build();

        testApplicationDto = new ApplicationDto();
        testApplicationDto.id = testApplication.getId();
        testApplicationDto.nationalId = testApplication.getNationalId();
        testApplicationDto.firstName = testApplication.getFirstName();
        testApplicationDto.lastName = testApplication.getLastName();
        testApplicationDto.email = testApplication.getEmail();
        testApplicationDto.loanAmount = testApplication.getLoanAmount();
        testApplicationDto.status = testApplication.getStatus();
    }

    @Test
    void create_ShouldCreateApplication_WhenValidInput() {
        // Given
        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(Optional.of(testUser.getId()));
            
            when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
            when(applicationMapper.toEntity(testApplicationDto)).thenReturn(testApplication);
            when(applicationRepository.save(any(ApplicationEntity.class))).thenReturn(testApplication);
            when(applicationMapper.toDto(testApplication)).thenReturn(testApplicationDto);

            // When
            ApplicationDto result = applicationService.create(testApplicationDto);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.id).isEqualTo(testApplication.getId());
            assertThat(result.status).isEqualTo(ApplicationStatus.SUBMITTED);
            
            verify(applicationRepository).save(any(ApplicationEntity.class));
            verify(eventPublishingService).publishApplicationCreated(testApplication);
        }
    }

    @Test
    void getById_ShouldReturnApplication_WhenExists() {
        // Given
        when(applicationRepository.findById(testApplication.getId()))
                .thenReturn(Optional.of(testApplication));
        when(applicationMapper.toDto(testApplication)).thenReturn(testApplicationDto);

        // When
        ApplicationDto result = applicationService.getById(testApplication.getId());

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id).isEqualTo(testApplication.getId());
        verify(applicationRepository).findById(testApplication.getId());
    }

    @Test
    void getById_ShouldThrowException_WhenNotExists() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(applicationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> applicationService.getById(nonExistentId))
                .isInstanceOf(ApplicationNotFoundException.class)
                .hasMessageContaining("Application not found with ID: " + nonExistentId);
    }
}
