package org.example.controller;

import org.example.model.entity.Book;
import org.example.model.enums.Role;
import org.example.model.service.BookService;
import org.example.model.service.ExportService;
import org.example.model.service.export.*;
import org.example.model.util.SessionContext;

import java.util.List;

/**
 * Controller for book management operations.
 * Enforces role-based access control as per Assignment 2 requirements.
 *
 * Role permissions:
 * - VISITOR: Can view books only (browse catalog)
 * - LIBRARIAN: Can add, edit, search, and export books
 * - ADMINISTRATOR: Full access including deletion
 *
 * Design Pattern: Strategy (for export formats)
 * - Allows selecting export format (JSON, XML, CSV) at runtime
 */
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * Get books with optional search and sorting
     * Accessible by all roles (Visitor, Librarian, Administrator)
     */
    public List<Book> getBooks(String keyword, String sortColumn, boolean ascending) {
        return bookService.searchBooks(keyword, sortColumn, ascending);
    }

    /**
     * Get a single book by ID
     * Accessible by all roles
     */
    public Book getBook(int id) {
        return bookService.getBookById(id);
    }

    /**
     * Add a new book to the catalog
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public void addBook(Book book) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        bookService.addBook(book);
    }

    /**
     * Update an existing book
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public void updateBook(Book book) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        bookService.updateBook(book);
    }

    /**
     * Delete a book from the catalog
     * Requires: ADMINISTRATOR role only
     */
    public void deleteBook(int id) {
        requireRole(Role.ADMINISTRATOR);
        bookService.deleteBook(id);
    }

    /**
     * Export books to JSON format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param keyword optional search filter
     * @param sortColumn optional sort column
     * @param ascending sort direction
     * @return path to exported file
     */
    public String exportBooksAsJson(String keyword, String sortColumn, boolean ascending) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Book> books = bookService.searchBooks(keyword, sortColumn, ascending);
        return ExportService.exportToFile(books, new JsonExportStrategy<>(), "books_export");
    }

    /**
     * Export books to XML format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param keyword optional search filter
     * @param sortColumn optional sort column
     * @param ascending sort direction
     * @return path to exported file
     */
    public String exportBooksAsXml(String keyword, String sortColumn, boolean ascending) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Book> books = bookService.searchBooks(keyword, sortColumn, ascending);
        return ExportService.exportToFile(books, new XmlExportStrategy<>(), "books_export");
    }

    /**
     * Export books to CSV format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param keyword optional search filter
     * @param sortColumn optional sort column
     * @param ascending sort direction
     * @return path to exported file
     */
    public String exportBooksAsCsv(String keyword, String sortColumn, boolean ascending) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Book> books = bookService.searchBooks(keyword, sortColumn, ascending);
        return ExportService.exportToFile(books, new CsvExportStrategy<>(), "books_export");
    }

    /**
     * Verify that the current user has one of the required roles
     * @param roles allowed roles for the operation
     * @throws SecurityException if user lacks required role
     */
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
