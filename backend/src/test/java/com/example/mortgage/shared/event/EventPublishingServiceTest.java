package com.example.mortgage.shared.event;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.example.mortgage.users.domain.UserEntity;
import com.example.mortgage.shared.common.enums.ApplicationStatus;
import com.example.mortgage.shared.common.enums.UserRole;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.Span;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventPublishingServiceTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private Tracer tracer;

    @Mock
    private Span span;

    @Mock
    private FallbackEventPublisher fallbackEventPublisher;

    @InjectMocks
    private EventPublishingService eventPublishingService;

    private ApplicationEntity testApplication;
    private UserEntity testUser;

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

        // Set up tracer mocks
        when(tracer.nextSpan()).thenReturn(span);
        when(span.name(anyString())).thenReturn(span);
        when(span.tag(anyString(), anyString())).thenReturn(span);
        when(span.start()).thenReturn(span);

        // Set up reflection for private fields
        ReflectionTestUtils.setField(eventPublishingService, "loanApplicationsTopic", "test.loan.applications");
        ReflectionTestUtils.setField(eventPublishingService, "fallbackQueueName", "test.loan.applications.queue");
        ReflectionTestUtils.setField(eventPublishingService, "fallbackEnabled", false);
        ReflectionTestUtils.setField(eventPublishingService, "fallbackEventPublisher", fallbackEventPublisher);
    }

    @Test
    void publishApplicationCreated_ShouldPublishToKafka_WhenSuccessful() throws Exception {
        // Given
        String eventJson = "{\"eventId\":\"test\"}";
        when(objectMapper.writeValueAsString(any(ApplicationEvent.class))).thenReturn(eventJson);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(mock(SendResult.class));
        when(kafkaTemplate.send(any())).thenReturn(future);

        // When
        eventPublishingService.publishApplicationCreated(testApplication);

        // Then
        verify(kafkaTemplate).send(any());
        verify(span).tag("event.type", "CREATED");
        verify(span).tag("application.id", testApplication.getId().toString());
        verify(span).start();
        verify(span).end();
    }

    @Test
    void publishApplicationCreated_ShouldUseFallback_WhenKafkaFails() throws Exception {
        // Given
        ReflectionTestUtils.setField(eventPublishingService, "fallbackEnabled", true);
        
        String eventJson = "{\"eventId\":\"test\"}";
        when(objectMapper.writeValueAsString(any(ApplicationEvent.class))).thenReturn(eventJson);
        
        CompletableFuture<SendResult<String, String>> future = new CompletableFuture<>();
        future.completeExceptionally(new RuntimeException("Kafka error"));
        when(kafkaTemplate.send(any())).thenReturn(future);

        // When
        eventPublishingService.publishApplicationCreated(testApplication);

        // Then
        verify(kafkaTemplate).send(any());
        verify(fallbackEventPublisher).publishEvent(any(ApplicationEvent.class), eq("test.loan.applications.queue"));
        verify(span).tag("fallback", "success");
    }

    @Test
    void publishApplicationUpdated_ShouldPublishCorrectEventType() throws Exception {
        // Given
        String eventJson = "{\"eventId\":\"test\"}";
        when(objectMapper.writeValueAsString(any(ApplicationEvent.class))).thenReturn(eventJson);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(mock(SendResult.class));
        when(kafkaTemplate.send(any())).thenReturn(future);

        // When
        eventPublishingService.publishApplicationUpdated(testApplication);

        // Then
        verify(span).tag("event.type", "UPDATED");
    }

    @Test
    void publishApplicationDeleted_ShouldPublishCorrectEventType() throws Exception {
        // Given
        String eventJson = "{\"eventId\":\"test\"}";
        when(objectMapper.writeValueAsString(any(ApplicationEvent.class))).thenReturn(eventJson);
        
        CompletableFuture<SendResult<String, String>> future = CompletableFuture.completedFuture(mock(SendResult.class));
        when(kafkaTemplate.send(any())).thenReturn(future);

        // When
        eventPublishingService.publishApplicationDeleted(testApplication);

        // Then
        verify(span).tag("event.type", "DELETED");
    }
}
