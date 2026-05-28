package org.example.model.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Abstract base class for all domain events.
 * Part of the Observer pattern implementation for event-driven architecture.
 *
 * Design Pattern: Observer (Event-Driven Communication)
 * - Each event is published to RabbitMQ and consumed by registered listeners
 * - Decouples service modules (BookService doesn't need to know about NotificationService)
 */
public abstract class DomainEvent {

    private final String eventId;
    private final LocalDateTime timestamp;
    private final String aggregateType; // e.g., "Book", "Loan", "Member"
    private final int aggregateId;
    private final String eventType; // e.g., "CREATED", "UPDATED", "DELETED"

    public DomainEvent(String aggregateType, int aggregateId, String eventType) {
        this.eventId = UUID.randomUUID().toString();
        this.timestamp = LocalDateTime.now();
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
    }

    public String getEventId() { return eventId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getAggregateType() { return aggregateType; }
    public int getAggregateId() { return aggregateId; }
    public String getEventType() { return eventType; }
}
