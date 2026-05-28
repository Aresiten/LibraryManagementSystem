package org.example.model.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * RabbitMQ-based implementation of EventPublisher.
 * Uses Singleton pattern to ensure only one connection to RabbitMQ per application.
 *
 * Design Pattern: Singleton
 * - Ensures only one instance manages the RabbitMQ connection
 * - Centralizes connection lifecycle management
 *
 * Configuration placeholders:
 * - RABBITMQ_HOST: RabbitMQ server hostname (default: localhost)
 * - RABBITMQ_PORT: RabbitMQ port (default: 5672)
 * - RABBITMQ_USER: RabbitMQ username (default: guest)
 * - RABBITMQ_PASSWORD: RabbitMQ password (default: guest)
 * - RABBITMQ_VHOST: Virtual host (default: /)
 */
public class RabbitMQPublisher implements EventPublisher {

    private static RabbitMQPublisher instance;
    private final Connection connection;
    private final Channel channel;
    private final ObjectMapper objectMapper;

    // Configuration placeholders - set via environment variables or config file
    private static final String RABBITMQ_HOST = System.getenv("RABBITMQ_HOST") != null
        ? System.getenv("RABBITMQ_HOST") : "localhost";
    private static final int RABBITMQ_PORT = System.getenv("RABBITMQ_PORT") != null
        ? Integer.parseInt(System.getenv("RABBITMQ_PORT")) : 5672;
    private static final String RABBITMQ_USER = System.getenv("RABBITMQ_USER") != null
        ? System.getenv("RABBITMQ_USER") : "guest";
    private static final String RABBITMQ_PASSWORD = System.getenv("RABBITMQ_PASSWORD") != null
        ? System.getenv("RABBITMQ_PASSWORD") : "guest";
    private static final String RABBITMQ_VHOST = System.getenv("RABBITMQ_VHOST") != null
        ? System.getenv("RABBITMQ_VHOST") : "/";

    // Exchange and queue names
    private static final String BOOK_EVENTS_EXCHANGE = "library.book.events";
    private static final String LOAN_EVENTS_EXCHANGE = "library.loan.events";
    private static final String MEMBER_EVENTS_EXCHANGE = "library.member.events";

    /**
     * Private constructor - initializes RabbitMQ connection.
     * @throws Exception if connection fails
     */
    private RabbitMQPublisher() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RABBITMQ_HOST);
        factory.setPort(RABBITMQ_PORT);
        factory.setUsername(RABBITMQ_USER);
        factory.setPassword(RABBITMQ_PASSWORD);
        factory.setVirtualHost(RABBITMQ_VHOST);
        factory.setAutomaticRecoveryEnabled(true); // Reconnect on connection loss

        this.connection = factory.newConnection();
        this.channel = connection.createChannel();
        this.objectMapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();

        // Declare exchanges for durable message routing
        channel.exchangeDeclare(BOOK_EVENTS_EXCHANGE, "fanout", true);
        channel.exchangeDeclare(LOAN_EVENTS_EXCHANGE, "fanout", true);
        channel.exchangeDeclare(MEMBER_EVENTS_EXCHANGE, "fanout", true);
    }

    /**
     * Get or create the singleton instance.
     * @return RabbitMQPublisher instance
     * @throws Exception if connection fails
     */
    public static synchronized RabbitMQPublisher getInstance() throws Exception {
        if (instance == null) {
            instance = new RabbitMQPublisher();
        }
        return instance;
    }

    @Override
    public void publish(DomainEvent event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            String exchange = getExchangeForEvent(event);

            // Publish with persistence flag (durable)
            channel.basicPublish(exchange, "", null, eventJson.getBytes("UTF-8"));

            System.out.println("[EVENT] Published: " + event.getEventType() + " - " + event.getAggregateType());
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to publish event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Determine which exchange to use based on event aggregate type.
     */
    private String getExchangeForEvent(DomainEvent event) {
        String aggregateType = event.getAggregateType();
        if ("Book".equals(aggregateType)) {
            return BOOK_EVENTS_EXCHANGE;
        } else if ("Loan".equals(aggregateType)) {
            return LOAN_EVENTS_EXCHANGE;
        } else if ("Member".equals(aggregateType)) {
            return MEMBER_EVENTS_EXCHANGE;
        }
        return BOOK_EVENTS_EXCHANGE; // Default fallback
    }

    @Override
    public void close() {
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to close RabbitMQ connection: " + e.getMessage());
        }
    }
}
