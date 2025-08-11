package com.example.mortgage.service;

import com.example.mortgage.domain.ApplicationEntity;
import com.example.mortgage.event.ApplicationEvent;
import com.example.mortgage.event.EventType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Service for publishing application events to Kafka.
 */
@Service
public class EventPublishingService {
    
    private static final Logger logger = LoggerFactory.getLogger(EventPublishingService.class);
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${app.kafka.topic.loan-applications:loan.applications}")
    private String loanApplicationsTopic;

    public EventPublishingService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Publish application created event.
     */
    public void publishApplicationCreated(ApplicationEntity application) {
        publishEvent(application, EventType.CREATED);
    }

    /**
     * Publish application updated event.
     */
    public void publishApplicationUpdated(ApplicationEntity application) {
        publishEvent(application, EventType.UPDATED);
    }

    /**
     * Publish application deleted event.
     */
    public void publishApplicationDeleted(ApplicationEntity application) {
        publishEvent(application, EventType.DELETED);
    }

    private void publishEvent(ApplicationEntity application, EventType eventType) {
        try {
            ApplicationEvent event = createEvent(application, eventType);
            String eventJson = objectMapper.writeValueAsString(event);
            String key = application.getId().toString();
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(loanApplicationsTopic, key, eventJson);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    logger.info("Published {} event for application: {} to topic: {} with offset: {}", 
                               eventType, application.getId(), loanApplicationsTopic, 
                               result.getRecordMetadata().offset());
                } else {
                    logger.error("Failed to publish {} event for application: {} to topic: {}", 
                                eventType, application.getId(), loanApplicationsTopic, ex);
                    // TODO: Implement fallback to ActiveMQ or retry mechanism
                }
            });
            
        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize event for application: {}", application.getId(), e);
        }
    }

    private ApplicationEvent createEvent(ApplicationEntity application, EventType eventType) {
        ApplicationEvent event = new ApplicationEvent();
        event.setEventId(UUID.randomUUID());
        event.setEventType(eventType);
        event.setApplicationId(application.getId());
        event.setApplicantId(application.getApplicant().getId());
        event.setNationalId(application.getNationalId());
        event.setStatus(application.getStatus());
        event.setLoanAmount(application.getLoanAmount());
        event.setTimestamp(OffsetDateTime.now());
        event.setVersion("1.0");
        
        // Add correlation metadata
        event.setTraceId(getTraceId());
        
        return event;
    }

    private String getTraceId() {
        // Try to get trace ID from security context or generate new one
        return com.example.mortgage.security.SecurityUtils.getTraceId()
                .orElse(UUID.randomUUID().toString());
    }
}
