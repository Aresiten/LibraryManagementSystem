package org.example.model.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;

import java.nio.charset.StandardCharsets;

public class RabbitMQPublisher implements EventPublisher {

    private static RabbitMQPublisher instance;

    private final Connection connection;
    private final Channel channel;
    private final ObjectMapper objectMapper;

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

    private static final String BOOK_EVENTS_EXCHANGE = "library.book.events";
    private static final String LOAN_EVENTS_EXCHANGE = "library.loan.events";
    private static final String MEMBER_EVENTS_EXCHANGE = "library.member.events";

    public static final String BOOK_COMMAND_QUEUE = "library.book.commands";

    private RabbitMQPublisher() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RABBITMQ_HOST);
        factory.setPort(RABBITMQ_PORT);
        factory.setUsername(RABBITMQ_USER);
        factory.setPassword(RABBITMQ_PASSWORD);
        factory.setVirtualHost(RABBITMQ_VHOST);
        factory.setAutomaticRecoveryEnabled(true);

        this.connection = factory.newConnection();
        this.channel = connection.createChannel();

        this.objectMapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();

        channel.exchangeDeclare(BOOK_EVENTS_EXCHANGE, "fanout", true);
        channel.exchangeDeclare(LOAN_EVENTS_EXCHANGE, "fanout", true);
        channel.exchangeDeclare(MEMBER_EVENTS_EXCHANGE, "fanout", true);

        channel.queueDeclare(BOOK_COMMAND_QUEUE, true, false, false, null);
    }

    public static synchronized RabbitMQPublisher getInstance() throws Exception {
        if (instance == null) {
            instance = new RabbitMQPublisher();
        }
        return instance;
    }

    @Override
    public void publish(Object event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);

            if (event instanceof BookCommandEvent) {
                channel.basicPublish(
                        "",
                        BOOK_COMMAND_QUEUE,
                        MessageProperties.PERSISTENT_TEXT_PLAIN,
                        eventJson.getBytes(StandardCharsets.UTF_8)
                );

                System.out.println("[COMMAND] Published book command");
                return;
            }

            if (event instanceof DomainEvent) {
                DomainEvent domainEvent = (DomainEvent) event;
                String exchange = getExchangeForEvent(domainEvent);

                channel.basicPublish(
                        exchange,
                        "",
                        MessageProperties.PERSISTENT_TEXT_PLAIN,
                        eventJson.getBytes(StandardCharsets.UTF_8)
                );

                System.out.println("[EVENT] Published: "
                        + domainEvent.getEventType()
                        + " - "
                        + domainEvent.getAggregateType());

                return;
            }

            throw new IllegalArgumentException("Unsupported event type: " + event.getClass().getName());

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to publish event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String getExchangeForEvent(DomainEvent event) {
        String aggregateType = event.getAggregateType();

        if ("Book".equals(aggregateType)) {
            return BOOK_EVENTS_EXCHANGE;
        } else if ("Loan".equals(aggregateType)) {
            return LOAN_EVENTS_EXCHANGE;
        } else if ("Member".equals(aggregateType)) {
            return MEMBER_EVENTS_EXCHANGE;
        }

        return BOOK_EVENTS_EXCHANGE;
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