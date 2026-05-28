package org.example.model.config;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

/**
 * RabbitMQ configuration and initialization.
 * Sets up exchanges, queues, and bindings for the event-driven architecture.
 *
 * Exchanges declared:
 * - library.book.events: fanout exchange for book domain events
 * - library.loan.events: fanout exchange for loan domain events
 * - library.member.events: fanout exchange for member domain events
 *
 * Queues declared:
 * - library.notifications.book: notification consumer queue for book events
 * - library.notifications.loan: notification consumer queue for loan events
 * - library.notifications.member: notification consumer queue for member events
 *
 * Configuration placeholders (set via environment variables):
 * - RABBITMQ_HOST: RabbitMQ server hostname (default: localhost)
 * - RABBITMQ_PORT: RabbitMQ port (default: 5672)
 * - RABBITMQ_USER: RabbitMQ username (default: guest)
 * - RABBITMQ_PASSWORD: RabbitMQ password (default: guest)
 * - RABBITMQ_VHOST: Virtual host (default: /)
 */
public class RabbitMQConfig {

    // Exchange names
    public static final String BOOK_EVENTS_EXCHANGE = "library.book.events";
    public static final String LOAN_EVENTS_EXCHANGE = "library.loan.events";
    public static final String MEMBER_EVENTS_EXCHANGE = "library.member.events";

    // Queue names
    public static final String BOOK_NOTIFICATIONS_QUEUE = "library.notifications.book";
    public static final String LOAN_NOTIFICATIONS_QUEUE = "library.notifications.loan";
    public static final String MEMBER_NOTIFICATIONS_QUEUE = "library.notifications.member";

    /**
     * Initialize RabbitMQ infrastructure (exchanges and queues)
     * Call this during application startup
     */
    public static void initialize() {
        try {
            Connection connection = createConnection();
            Channel channel = connection.createChannel();

            // Declare exchanges (durable, survive server restart)
            channel.exchangeDeclare(BOOK_EVENTS_EXCHANGE, "fanout", true);
            channel.exchangeDeclare(LOAN_EVENTS_EXCHANGE, "fanout", true);
            channel.exchangeDeclare(MEMBER_EVENTS_EXCHANGE, "fanout", true);

            // Declare queues (durable, survive server restart)
            channel.queueDeclare(BOOK_NOTIFICATIONS_QUEUE, true, false, false, null);
            channel.queueDeclare(LOAN_NOTIFICATIONS_QUEUE, true, false, false, null);
            channel.queueDeclare(MEMBER_NOTIFICATIONS_QUEUE, true, false, false, null);

            // Bind queues to exchanges
            channel.queueBind(BOOK_NOTIFICATIONS_QUEUE, BOOK_EVENTS_EXCHANGE, "");
            channel.queueBind(LOAN_NOTIFICATIONS_QUEUE, LOAN_EVENTS_EXCHANGE, "");
            channel.queueBind(MEMBER_NOTIFICATIONS_QUEUE, MEMBER_EVENTS_EXCHANGE, "");

            channel.close();
            connection.close();

            System.out.println("[INFO] RabbitMQ infrastructure initialized successfully");

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to initialize RabbitMQ: " + e.getMessage());
            System.err.println("[WARN] Continuing without RabbitMQ. Events will not be published.");
        }
    }

    /**
     * Create a connection to RabbitMQ
     */
    private static Connection createConnection() throws Exception {
        String host = System.getenv("RABBITMQ_HOST") != null
            ? System.getenv("RABBITMQ_HOST") : "localhost";
        int port = System.getenv("RABBITMQ_PORT") != null
            ? Integer.parseInt(System.getenv("RABBITMQ_PORT")) : 5672;
        String user = System.getenv("RABBITMQ_USER") != null
            ? System.getenv("RABBITMQ_USER") : "guest";
        String password = System.getenv("RABBITMQ_PASSWORD") != null
            ? System.getenv("RABBITMQ_PASSWORD") : "guest";
        String vhost = System.getenv("RABBITMQ_VHOST") != null
            ? System.getenv("RABBITMQ_VHOST") : "/";

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(user);
        factory.setPassword(password);
        factory.setVirtualHost(vhost);
        factory.setAutomaticRecoveryEnabled(true);

        return factory.newConnection();
    }
}
