package org.example.controller;

import org.example.model.entity.Book;
import org.example.model.enums.Role;
import org.example.model.service.BookService;
import org.example.model.util.SessionContext;

import java.util.List;

public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    public List<Book> getBooks(String keyword, String sortColumn, boolean ascending) {
        return bookService.searchBooks(keyword, sortColumn, ascending);
    }

    public Book getBook(int id) {
        return bookService.getBookById(id);
    }

    public void addBook(Book book) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        bookService.addBook(book);
    }

    public void updateBook(Book book) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        bookService.updateBook(book);
    }

    public void deleteBook(int id) {
        requireRole(Role.ADMINISTRATOR);
        bookService.deleteBook(id);
    }

    private void requireRole(Role... roles) {
        Role current = SessionContext.getInstance().getCurrentUser() != null
                ? SessionContext.getInstance().getCurrentUser().getRole()
                : null;
        for (Role r : roles) {
            if (r == current) return;
        }
        throw new SecurityException("Access denied: insufficient permissions.");
    }
}
