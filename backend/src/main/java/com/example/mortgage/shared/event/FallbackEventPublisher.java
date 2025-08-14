package com.example.mortgage.shared.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

/**
 * Fallback event publisher using ActiveMQ/JMS when Kafka is unavailable.
 */
@Component
@ConditionalOnProperty(name = "app.messaging.fallback.enabled", havingValue = "true", matchIfMissing = false)
public class FallbackEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(FallbackEventPublisher.class);

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;

    public FallbackEventPublisher(JmsTemplate jmsTemplate, ObjectMapper objectMapper) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Publish event to ActiveMQ as fallback.
     */
    public void publishEvent(ApplicationEvent event, String queueName) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            
            jmsTemplate.convertAndSend(queueName, eventJson, message -> {
                // Add correlation headers
                message.setStringProperty("eventId", event.getEventId().toString());
                message.setStringProperty("eventType", event.getEventType().toString());
                message.setStringProperty("applicationId", event.getApplicationId().toString());
                message.setStringProperty("traceId", event.getTraceId());
                return message;
            });

            logger.info("Published {} event for application: {} to ActiveMQ queue: {}",
                    event.getEventType(), event.getApplicationId(), queueName);

        } catch (JsonProcessingException e) {
            logger.error("Failed to serialize event for ActiveMQ: {}", event.getApplicationId(), e);
        } catch (Exception e) {
            logger.error("Failed to publish event to ActiveMQ queue: {} for application: {}",
                    queueName, event.getApplicationId(), e);
        }
    }
}
