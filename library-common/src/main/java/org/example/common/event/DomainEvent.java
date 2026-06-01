package org.example.common.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base class for all domain events in microservices architecture.
 * Events are published to RabbitMQ and consumed by interested services.
 *
 * Design Pattern: Event Sourcing + Observer Pattern
 * - Each event is immutable and represents a fact that occurred
 * - Events are published to message broker for asynchronous processing
 * - Multiple services can subscribe to same event type
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class DomainEvent {

    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    @JsonProperty("aggregateType")
    private String aggregateType;

    @JsonProperty("aggregateId")
    private Integer aggregateId;

    @JsonProperty("eventType")
    private String eventType;

    /**
     * Constructor for creating new events
     */
    protected DomainEvent(String aggregateType, Integer aggregateId, String eventType) {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
    }
}
