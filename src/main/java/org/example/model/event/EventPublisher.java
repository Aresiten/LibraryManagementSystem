package org.example.model.event;

/**
 * Interface for publishing domain events.
 * Implementation uses RabbitMQ for message distribution to interested listeners.
 *
 * Design Pattern: Observer (event-driven communication via message broker)
 * - Publishers don't know about subscribers
 * - Subscribers listen on specific queues/exchanges
 * - Decouples modules into independent services
 */
public interface EventPublisher {

    /**
     * Publishes a domain event to RabbitMQ for all interested listeners.
     * @param event the domain event to publish
     */
    void publish(DomainEvent event);

    /**
     * Closes any resources held by the publisher (connections, channels, etc.)
     */
    void close();
}
