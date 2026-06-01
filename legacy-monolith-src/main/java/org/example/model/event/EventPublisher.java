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

    void publish(Object event);

    void close();
}
