package org.example.model.service.impl;

import org.example.model.entity.Book;
import org.example.model.repository.BookRepository;
import org.example.model.service.BookService;

import java.util.List;

public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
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
        bookRepository.save(book);
    }

    @Override
    public void updateBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank())
            throw new IllegalArgumentException("Book title cannot be empty.");
        if (book.getAvailableCopies() > book.getTotalCopies())
            throw new IllegalArgumentException("Available copies cannot exceed total copies.");
        bookRepository.update(book);
    }

    @Override
    public void deleteBook(int id) {
        bookRepository.delete(id);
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
