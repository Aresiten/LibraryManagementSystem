package org.example.model.service.impl;

import org.example.model.entity.Book;
import org.example.model.event.*;
import org.example.model.repository.BookRepository;
import org.example.model.service.BookService;
import org.example.model.util.SessionContext;

import java.util.List;

/**
 * Service implementation for book management with event-driven capabilities.
 *
 * Design Pattern: Observer (Event-Driven Architecture)
 * - Fires domain events after CRUD operations
 * - Events are published to RabbitMQ for listeners (NotificationService, logging, etc.)
 * - Service doesn't need to know about subscribers
 *
 * This refactoring supports Assignment 2 requirements:
 * - Emits BookCreatedEvent, BookUpdatedEvent, BookDeletedEvent
 * - NotificationService listens to these events and sends email notifications
 */
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final EventPublisher eventPublisher;

    public BookServiceImpl(BookRepository bookRepository, EventPublisher eventPublisher) {
        this.bookRepository = bookRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void addBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank())
            throw new IllegalArgumentException("Book title cannot be empty.");
        if (book.getAuthor() == null || book.getAuthor().isBlank())
            throw new IllegalArgumentException("Book author cannot be empty.");
        if (book.getTotalCopies() < 0)
            throw new IllegalArgumentException("Total copies cannot be negative.");
        book.setAvailableCopies(book.getTotalCopies());

        // Persist the book
        bookRepository.save(book);

        // Publish event for subscribers (notifications, logging, etc.)
        if (eventPublisher != null) {
            DomainEvent event = new BookCreatedEvent(book);
            eventPublisher.publish(event);
        }
    }

    @Override
    public void updateBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank())
            throw new IllegalArgumentException("Book title cannot be empty.");
        if (book.getAvailableCopies() > book.getTotalCopies())
            throw new IllegalArgumentException("Available copies cannot exceed total copies.");

        // Fetch the old book state for comparison in the event
        Book oldBook = bookRepository.findById(book.getId());

        // Persist the updated book
        bookRepository.update(book);

        // Publish event for subscribers
        if (eventPublisher != null) {
            DomainEvent event = new BookUpdatedEvent(oldBook, book);
            eventPublisher.publish(event);
        }
    }

    @Override
    public void deleteBook(int id) {
        // Get book before deletion to include info in event
        Book deletedBook = bookRepository.findById(id);
        int deletedById = SessionContext.getInstance().getCurrentUser() != null
            ? SessionContext.getInstance().getCurrentUser().getId()
            : 0;

        // Delete the book
        bookRepository.delete(id);

        // Publish event for subscribers
        if (eventPublisher != null && deletedBook != null) {
            DomainEvent event = new BookDeletedEvent(id, deletedBook.getTitle(), deletedById);
            eventPublisher.publish(event);
        }
    }

    @Override
    public Book getBookById(int id) {
        return bookRepository.findById(id);
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public List<Book> searchBooks(String keyword, String sortColumn, boolean ascending) {
        return bookRepository.search(keyword, sortColumn, ascending);
    }
}
