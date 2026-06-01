package org.example.model.service;

/**
 * Service for sending notifications (emails, SMS, etc.) based on domain events.
 *
 * This service consumes events from RabbitMQ and dispatches notifications
 * to the appropriate recipients (users, members, administrators).
 *
 * Design Pattern: Observer (Event-Driven Communication)
 * - Listens to events published by other services
 * - Decoupled from business logic services
 * - Can be scaled independently
 */
public interface NotificationService {

    /**
     * Starts the notification service to listen for events.
     * This should be called on application startup.
     */
    void startListening();

    /**
     * Stops the notification service.
     * This should be called on application shutdown.
     */
    void stopListening();
}
