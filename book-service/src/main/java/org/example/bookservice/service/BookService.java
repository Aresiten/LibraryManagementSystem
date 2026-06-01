package org.example.bookservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bookservice.entity.Book;
import org.example.bookservice.event.BookCreatedEvent;
import org.example.bookservice.event.BookDeletedEvent;
import org.example.bookservice.event.BookUpdatedEvent;
import org.example.bookservice.repository.BookRepository;
import org.example.common.dto.BookDTO;
import org.example.bookservice.event.BookEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing books in the Book Microservice
 *
 * Responsibilities:
 * - Business logic for book operations
 * - Publishing domain events to RabbitMQ
 * - Transactional consistency
 *
 * Design Pattern: Domain-Driven Design (DDD)
 * - Contains aggregates (Book) and business rules
 * - Publishes domain events after operations
 */
@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BookEventPublisher bookEventPublisher;

    /**
     * Add a new book and publish BookCreatedEvent
     */
    public BookDTO addBook(BookDTO bookDTO) {
        log.info("Adding new book: {}", bookDTO.getTitle());

        Book book = Book.builder()
                .title(bookDTO.getTitle())
                .author(bookDTO.getAuthor())
                .isbn(bookDTO.getIsbn())
                .genre(bookDTO.getGenre())
                .publishedDate(bookDTO.getPublishedDate())
                .totalCopies(bookDTO.getTotalCopies())
                .availableCopies(bookDTO.getTotalCopies())
                .build();

        Book savedBook = bookRepository.save(book);

        // Publish event to RabbitMQ
        BookCreatedEvent event = new BookCreatedEvent(savedBook);
        bookEventPublisher.publish(event);

        log.info("Book created with ID: {}", savedBook.getId());
        return toDTO(savedBook);
    }

    /**
     * Update an existing book and publish BookUpdatedEvent
     */
    public BookDTO updateBook(Integer id, BookDTO bookDTO) {
        log.info("Updating book with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + id));

        Book oldBook = Book.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .genre(book.getGenre())
                .publishedDate(book.getPublishedDate())
                .totalCopies(book.getTotalCopies())
                .availableCopies(book.getAvailableCopies())
                .build();

        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setIsbn(bookDTO.getIsbn());
        book.setGenre(bookDTO.getGenre());
        book.setPublishedDate(bookDTO.getPublishedDate());

        if (bookDTO.getTotalCopies() != null && !bookDTO.getTotalCopies().equals(book.getTotalCopies())) {
            int difference = bookDTO.getTotalCopies() - book.getTotalCopies();
            book.setTotalCopies(bookDTO.getTotalCopies());
            book.setAvailableCopies(book.getAvailableCopies() + difference);
        }

        Book updatedBook = bookRepository.save(book);

        // Publish event to RabbitMQ
        BookUpdatedEvent event = new BookUpdatedEvent(oldBook, updatedBook);
        bookEventPublisher.publish(event);

        log.info("Book updated with ID: {}", id);
        return toDTO(updatedBook);
    }

    /**
     * Delete a book and publish BookDeletedEvent
     */
    public void deleteBook(Integer id) {
        log.info("Deleting book with ID: {}", id);

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + id));

        bookRepository.deleteById(id);

        // Publish event to RabbitMQ
        BookDeletedEvent event = new BookDeletedEvent(book);
        bookEventPublisher.publish(event);

        log.info("Book deleted with ID: {}", id);
    }

    /**
     * Get book by ID
     */
    @Transactional(readOnly = true)
    public BookDTO getBook(Integer id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + id));
        return toDTO(book);
    }

    /**
     * Get all books
     */
    @Transactional(readOnly = true)
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Search books by keyword
     */
    @Transactional(readOnly = true)
    public List<BookDTO> searchBooks(String keyword) {
        return bookRepository.searchByKeyword(keyword).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get available books (copies > 0)
     */
    @Transactional(readOnly = true)
    public List<BookDTO> getAvailableBooks() {
        return bookRepository.findAvailableBooks().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Decrease available copies (called by Loan Service)
     */
    public void decreaseAvailableCopies(Integer bookId, Integer quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));

        if (book.getAvailableCopies() < quantity) {
            throw new RuntimeException("Insufficient copies available");
        }

        book.setAvailableCopies(book.getAvailableCopies() - quantity);
        bookRepository.save(book);
    }

    /**
     * Increase available copies (called by Loan Service)
     */
    public void increaseAvailableCopies(Integer bookId, Integer quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));

        book.setAvailableCopies(book.getAvailableCopies() + quantity);
        bookRepository.save(book);
    }

    private BookDTO toDTO(Book book) {
        return BookDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .genre(book.getGenre())
                .publishedDate(book.getPublishedDate())
                .availableCopies(book.getAvailableCopies())
                .totalCopies(book.getTotalCopies())
                .build();
    }
}
