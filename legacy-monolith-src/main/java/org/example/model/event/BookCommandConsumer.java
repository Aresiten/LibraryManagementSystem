package org.example.model.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.*;
import org.example.model.entity.Book;
import org.example.model.repository.BookRepository;
import org.example.model.util.SessionContext;

import java.nio.charset.StandardCharsets;

public class BookCommandConsumer {

    private final BookRepository bookRepository;
    private final EventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    private Connection connection;
    private Channel channel;

    public BookCommandConsumer(BookRepository bookRepository, EventPublisher eventPublisher) {
        this.bookRepository = bookRepository;
        this.eventPublisher = eventPublisher;

        this.objectMapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }

    public void start() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("guest");
        factory.setPassword("guest");
        factory.setAutomaticRecoveryEnabled(true);

        this.connection = factory.newConnection();
        this.channel = connection.createChannel();

        channel.queueDeclare(RabbitMQPublisher.BOOK_COMMAND_QUEUE, true, false, false, null);
        channel.basicQos(1);

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            try {
                String json = new String(delivery.getBody(), StandardCharsets.UTF_8);
                BookCommandEvent command = objectMapper.readValue(json, BookCommandEvent.class);

                handleCommand(command);

                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);

            } catch (Exception e) {
                System.err.println("[ERROR] Failed to handle book command: " + e.getMessage());
                e.printStackTrace();

                channel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, false);
            }
        };

        channel.basicConsume(
                RabbitMQPublisher.BOOK_COMMAND_QUEUE,
                false,
                deliverCallback,
                consumerTag -> { }
        );

        System.out.println("[CONSUMER] BookCommandConsumer started.");
    }

    private void handleCommand(BookCommandEvent command) {
        switch (command.getCommandType()) {
            case CREATE:
                handleCreate(command.getBook());
                break;

            case UPDATE:
                handleUpdate(command.getBook());
                break;

            case DELETE:
                handleDelete(command.getBookId());
                break;

            default:
                throw new IllegalArgumentException("Unknown command: " + command.getCommandType());
        }
    }

    private void handleCreate(Book book) {
        bookRepository.save(book);

        if (eventPublisher != null) {
            eventPublisher.publish(new BookCreatedEvent(book));
        }

        System.out.println("[BOOK COMMAND] Created book: " + book.getTitle());
    }

    private void handleUpdate(Book updatedBook) {
        Book oldBook = bookRepository.findById(updatedBook.getId());

        bookRepository.update(updatedBook);

        if (eventPublisher != null) {
            eventPublisher.publish(new BookUpdatedEvent(oldBook, updatedBook));
        }

        System.out.println("[BOOK COMMAND] Updated book: " + updatedBook.getTitle());
    }

    private void handleDelete(int bookId) {
        Book deletedBook = bookRepository.findById(bookId);

        int deletedById = SessionContext.getInstance().getCurrentUser() != null
                ? SessionContext.getInstance().getCurrentUser().getId()
                : 0;

        bookRepository.delete(bookId);

        if (eventPublisher != null && deletedBook != null) {
            eventPublisher.publish(
                    new BookDeletedEvent(bookId, deletedBook.getTitle(), deletedById)
            );
        }

        System.out.println("[BOOK COMMAND] Deleted book ID: " + bookId);
    }

    public void close() {
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }

            if (connection != null && connection.isOpen()) {
                connection.close();
            }

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to close BookCommandConsumer: " + e.getMessage());
        }
    }
}