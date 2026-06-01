package org.example.model.service;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.model.entity.Book;

import java.util.List;

@Tag(name = "Books", description = "Operations for managing the library book catalog")
public interface BookService {

    @Operation(summary = "Add a new book", description = "Validates and persists a new book. Title and author are required.")
    void addBook(@Parameter(description = "Book to add") Book book);

    @Operation(summary = "Update an existing book", description = "Updates all fields of an existing book record.")
    void updateBook(@Parameter(description = "Book with updated fields") Book book);

    @Operation(summary = "Delete a book by ID")
    void deleteBook(@Parameter(description = "ID of the book to delete") int id);

    @Operation(summary = "Get a book by ID")
    Book getBookById(@Parameter(description = "Book ID") int id);

    @Operation(summary = "Get all books", description = "Returns the full catalog sorted by title ascending.")
    List<Book> getAllBooks();

    @Operation(summary = "Search and sort books",
               description = "Filters books by keyword matching title or author, and sorts by the given column.")
    List<Book> searchBooks(
            @Parameter(description = "Search keyword (empty = all)") String keyword,
            @Parameter(description = "Sort column: title | author | published_date | genre") String sortColumn,
            @Parameter(description = "True for ascending, false for descending") boolean ascending);
}
