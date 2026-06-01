package org.example.model.service.impl;

import org.example.model.entity.Book;
import org.example.model.event.BookCommandEvent;
import org.example.model.event.EventPublisher;
import org.example.model.repository.BookRepository;
import org.example.model.service.BookService;

import java.util.List;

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

        eventPublisher.publish(
                new BookCommandEvent(BookCommandEvent.CommandType.CREATE, book)
        );
    }

    @Override
    public void updateBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank())
            throw new IllegalArgumentException("Book title cannot be empty.");

        if (book.getAvailableCopies() > book.getTotalCopies())
            throw new IllegalArgumentException("Available copies cannot exceed total copies.");

        eventPublisher.publish(
                new BookCommandEvent(BookCommandEvent.CommandType.UPDATE, book)
        );
    }

    @Override
    public void deleteBook(int id) {
        eventPublisher.publish(
                new BookCommandEvent(BookCommandEvent.CommandType.DELETE, id)
        );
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