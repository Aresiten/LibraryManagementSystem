package org.example.model.service.impl;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.example.model.event.*;
import org.example.model.service.NotificationService;
import org.example.model.util.EmailSender;
import org.example.model.util.SessionContext;

/**
 * Email-based implementation of NotificationService.
 * Listens to domain events from RabbitMQ and sends email notifications.
 *
 * Supported events:
 * - BookCreatedEvent: Send admin/librarian notification
 * - BookUpdatedEvent: Send audit notification
 * - BookDeletedEvent: Send deletion confirmation
 * - LoanIssuedEvent: Send confirmation to member
 * - LoanReturnedEvent: Send return confirmation
 * - MemberCreatedEvent: Send welcome email
 *
 * Design Pattern: Observer
 * - Decoupled from business logic
 * - Processes events asynchronously
 * - Can scale independently with multiple consumer instances
 *
 * Configuration placeholders (set via environment variables):
 * - RABBITMQ_HOST: RabbitMQ server hostname
 * - RABBITMQ_PORT: RabbitMQ port
 * - RABBITMQ_USER: RabbitMQ username
 * - RABBITMQ_PASSWORD: RabbitMQ password
 * - RABBITMQ_VHOST: Virtual host
 * - SMTP_HOST: SMTP server hostname (default: smtp.gmail.com)
 * - SMTP_PORT: SMTP port (default: 587)
 * - SMTP_USER: SMTP authentication username
 * - SMTP_PASSWORD: SMTP authentication password
 * - NOTIFICATION_EMAIL_FROM: Source email address
 */
public class EmailNotificationListener implements NotificationService {

    private Connection connection;
    private Channel channel;
    private final ObjectMapper objectMapper;
    private Thread listenerThread;
    private volatile boolean running = false;

    // Configuration placeholders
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

    // Queue names for event listeners
    private static final String BOOK_EVENTS_QUEUE = "library.notifications.book";
    private static final String LOAN_EVENTS_QUEUE = "library.notifications.loan";
    private static final String MEMBER_EVENTS_QUEUE = "library.notifications.member";

    public EmailNotificationListener() {
        this.objectMapper = new JsonMapper();
    }

    @Override
    public void startListening() {
        if (running) return;

        running = true;
        listenerThread = new Thread(() -> {
            try {
                initializeRabbitMQ();
                startEventListeners();
            } catch (Exception e) {
                System.err.println("[ERROR] NotificationListener failed: " + e.getMessage());
                e.printStackTrace();
            }
        });
        listenerThread.setName("EmailNotificationListener");
        listenerThread.start();
        System.out.println("[INFO] Email Notification Listener started");
    }

    @Override
    public void stopListening() {
        running = false;
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
            if (listenerThread != null) {
                listenerThread.join(5000);
            }
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to stop NotificationListener: " + e.getMessage());
        }
        System.out.println("[INFO] Email Notification Listener stopped");
    }

    /**
     * Initialize connection to RabbitMQ
     */
    private void initializeRabbitMQ() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(RABBITMQ_HOST);
        factory.setPort(RABBITMQ_PORT);
        factory.setUsername(RABBITMQ_USER);
        factory.setPassword(RABBITMQ_PASSWORD);
        factory.setVirtualHost(RABBITMQ_VHOST);
        factory.setAutomaticRecoveryEnabled(true);

        this.connection = factory.newConnection();
        this.channel = connection.createChannel();

        // Declare exchanges and queues, bind them
        declareExchangeAndQueue("library.book.events", BOOK_EVENTS_QUEUE);
        declareExchangeAndQueue("library.loan.events", LOAN_EVENTS_QUEUE);
        declareExchangeAndQueue("library.member.events", MEMBER_EVENTS_QUEUE);
    }

    /**
     * Declare exchange, queue, and binding
     */
    private void declareExchangeAndQueue(String exchange, String queue) throws Exception {
        channel.exchangeDeclare(exchange, "fanout", true);
        channel.queueDeclare(queue, true, false, false, null);
        channel.queueBind(queue, exchange, "");
    }

    /**
     * Start listening to all event queues
     */
    private void startEventListeners() throws Exception {
        // Book events listener
        DeliverCallback bookCallback = (consumerTag, delivery) -> {
            try {
                String message = new String(delivery.getBody(), "UTF-8");
                handleBookEvent(message);
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to handle book event: " + e.getMessage());
            } finally {
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            }
        };
        channel.basicConsume(BOOK_EVENTS_QUEUE, false, bookCallback, consumerTag -> {});

        // Loan events listener
        DeliverCallback loanCallback = (consumerTag, delivery) -> {
            try {
                String message = new String(delivery.getBody(), "UTF-8");
                handleLoanEvent(message);
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to handle loan event: " + e.getMessage());
            } finally {
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            }
        };
        channel.basicConsume(LOAN_EVENTS_QUEUE, false, loanCallback, consumerTag -> {});

        // Member events listener
        DeliverCallback memberCallback = (consumerTag, delivery) -> {
            try {
                String message = new String(delivery.getBody(), "UTF-8");
                handleMemberEvent(message);
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to handle member event: " + e.getMessage());
            } finally {
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            }
        };
        channel.basicConsume(MEMBER_EVENTS_QUEUE, false, memberCallback, consumerTag -> {});

        System.out.println("[INFO] All event listeners registered with RabbitMQ");
    }

    /**
     * Handle book-related events
     */
    private void handleBookEvent(String message) throws Exception {
        // Parse the JSON to determine event type
        // For now, we'll send a generic notification

        String currentUserEmail = getCurrentUserEmail();
        if (currentUserEmail == null) return;

        // Parse event metadata from JSON
        if (message.contains("\"eventType\":\"CREATED\"")) {
            String subject = "New Book Added to Catalog";
            String body = "A new book has been added to the library catalog.\n\nEvent Details:\n" + message;
            EmailSender.sendEmail(currentUserEmail, subject, body);
        } else if (message.contains("\"eventType\":\"UPDATED\"")) {
            String subject = "Book Updated";
            String body = "A book in the catalog has been updated.\n\nEvent Details:\n" + message;
            EmailSender.sendEmail(currentUserEmail, subject, body);
        } else if (message.contains("\"eventType\":\"DELETED\"")) {
            String subject = "Book Deleted";
            String body = "A book has been deleted from the catalog.\n\nEvent Details:\n" + message;
            EmailSender.sendEmail(currentUserEmail, subject, body);
        }
    }

    /**
     * Handle loan-related events
     */
    private void handleLoanEvent(String message) throws Exception {
        String currentUserEmail = getCurrentUserEmail();
        if (currentUserEmail == null) return;

        if (message.contains("\"eventType\":\"ISSUED\"")) {
            String subject = "Loan Confirmation";
            String body = "Your book loan has been issued.\n\nEvent Details:\n" + message;
            EmailSender.sendEmail(currentUserEmail, subject, body);
        } else if (message.contains("\"eventType\":\"RETURNED\"")) {
            String subject = "Return Confirmation";
            String body = "Your book return has been confirmed.\n\nEvent Details:\n" + message;
            EmailSender.sendEmail(currentUserEmail, subject, body);
        }
    }

    /**
     * Handle member-related events
     */
    private void handleMemberEvent(String message) throws Exception {
        String currentUserEmail = getCurrentUserEmail();
        if (currentUserEmail == null) return;

        if (message.contains("\"eventType\":\"CREATED\"")) {
            String subject = "Welcome to the Library!";
            String body = "A new member has been registered.\n\nEvent Details:\n" + message;
            EmailSender.sendEmail(currentUserEmail, subject, body);
        }
    }

    /**
     * Get the currently authenticated user's email
     */
    private String getCurrentUserEmail() {
        try {
            org.example.model.entity.User currentUser = SessionContext.getInstance().getCurrentUser();
            if (currentUser != null) {
                // Placeholder: In a real system, we'd fetch the user's email from the database
                // For now, return a test email address
                return "admin@library.local";
            }
        } catch (Exception e) {
            System.err.println("[WARN] Could not get current user: " + e.getMessage());
        }
        return null;
    }
}
