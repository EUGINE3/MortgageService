package com.example.mortgage.shared.event;

import com.example.mortgage.applications.domain.ApplicationEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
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
    private final Tracer tracer;

    @Autowired(required = false)
    private FallbackEventPublisher fallbackEventPublisher;

    @Value("${app.kafka.topic.loan-applications:loan.applications}")
    private String loanApplicationsTopic;

    @Value("${app.messaging.fallback.queue:loan.applications.queue}")
    private String fallbackQueueName;

    @Value("${app.messaging.fallback.enabled:false}")
    private boolean fallbackEnabled;

    public EventPublishingService(KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            Tracer tracer) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.tracer = tracer;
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

    @Retryable(value = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    private void publishEvent(ApplicationEntity application, EventType eventType) {
        ApplicationEvent event = createEvent(application, eventType);

        // Add tracing context
        var span = tracer.nextSpan()
                .name("event-publishing")
                .tag("event.type", eventType.toString())
                .tag("application.id", application.getId().toString())
                .start();

        try {
            publishToKafka(event, application.getId().toString());
        } catch (Exception e) {
            span.tag("error", e.getMessage());
            logger.error("Failed to publish {} event for application: {} to Kafka",
                    eventType, application.getId(), e);

            // Try fallback if enabled
            if (fallbackEnabled && fallbackEventPublisher != null) {
                try {
                    fallbackEventPublisher.publishEvent(event, fallbackQueueName);
                    span.tag("fallback", "success");
                } catch (Exception fallbackEx) {
                    span.tag("fallback", "failed");
                    logger.error("Fallback publishing also failed for application: {}",
                            application.getId(), fallbackEx);
                    throw new RuntimeException("Both Kafka and fallback publishing failed", fallbackEx);
                }
            } else {
                throw new RuntimeException("Kafka publishing failed", e);
            }
        } finally {
            span.end();
        }
    }

    private void publishToKafka(ApplicationEvent event, String key) throws JsonProcessingException {
        String eventJson = objectMapper.writeValueAsString(event);

        // Create message with headers for tracing
        Message<String> message = MessageBuilder
                .withPayload(eventJson)
                .setHeader(KafkaHeaders.TOPIC, loanApplicationsTopic)
                .setHeader(KafkaHeaders.KEY, key)
                .setHeader("traceId", event.getTraceId())
                .setHeader("eventId", event.getEventId().toString())
                .setHeader("eventType", event.getEventType().toString())
                .build();

        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(message);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                logger.info("Published {} event for application: {} to topic: {} with offset: {}",
                        event.getEventType(), event.getApplicationId(), loanApplicationsTopic,
                        result.getRecordMetadata().offset());

                // Add to MDC for structured logging
                MDC.put("kafka.topic", loanApplicationsTopic);
                MDC.put("kafka.offset", String.valueOf(result.getRecordMetadata().offset()));
                MDC.put("kafka.partition", String.valueOf(result.getRecordMetadata().partition()));
            } else {
                logger.error("Kafka publishing failed for application: {}", event.getApplicationId(), ex);
                throw new RuntimeException("Kafka publishing failed", ex);
            }
        }).join(); // Wait for completion to handle errors synchronously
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
        return com.example.mortgage.shared.security.SecurityUtils.getTraceId()
                .orElse(UUID.randomUUID().toString());
    }
}
