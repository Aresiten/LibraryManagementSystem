package org.example.bookservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.bookservice.service.BookService;
import org.example.common.dto.BookDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import javax.validation.Valid;

/**
 * REST Controller for Book Microservice
 *
 * Endpoints:
 * - GET /api/books - Get all books
 * - GET /api/books/{id} - Get book by ID
 * - GET /api/books/search - Search books by keyword
 * - GET /api/books/available - Get available books
 * - POST /api/books - Create new book
 * - PUT /api/books/{id} - Update book
 * - DELETE /api/books/{id} - Delete book
 * - POST /api/books/{id}/decrease - Decrease copies (internal)
 * - POST /api/books/{id}/increase - Increase copies (internal)
 */
@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Book Management API")
@Slf4j
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Get all books")
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        log.info("GET /api/books - Retrieving all books");
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book by ID")
    public ResponseEntity<BookDTO> getBook(@PathVariable Integer id) {
        log.info("GET /api/books/{} - Retrieving book", id);
        return ResponseEntity.ok(bookService.getBook(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search books by keyword")
    public ResponseEntity<List<BookDTO>> searchBooks(@RequestParam String keyword) {
        log.info("GET /api/books/search - Searching for: {}", keyword);
        return ResponseEntity.ok(bookService.searchBooks(keyword));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available books")
    public ResponseEntity<List<BookDTO>> getAvailableBooks() {
        log.info("GET /api/books/available - Retrieving available books");
        return ResponseEntity.ok(bookService.getAvailableBooks());
    }

    @PostMapping
    @Operation(summary = "Create new book")
    public ResponseEntity<BookDTO> createBook(@Valid @RequestBody BookDTO bookDTO) {
        log.info("POST /api/books - Creating new book: {}", bookDTO.getTitle());
        BookDTO created = bookService.addBook(bookDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update existing book")
    public ResponseEntity<BookDTO> updateBook(@PathVariable Integer id, @Valid @RequestBody BookDTO bookDTO) {
        log.info("PUT /api/books/{} - Updating book", id);
        return ResponseEntity.ok(bookService.updateBook(id, bookDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete book")
    public ResponseEntity<Void> deleteBook(@PathVariable Integer id) {
        log.info("DELETE /api/books/{} - Deleting book", id);
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Internal API used by Loan Service to decrease book copies
     */
    @PostMapping("/{id}/decrease")
    @Operation(summary = "Decrease available copies (internal API)")
    public ResponseEntity<Void> decreaseAvailableCopies(@PathVariable Integer id, @RequestParam Integer quantity) {
        log.info("POST /api/books/{}/decrease - Decreasing {} copies", id, quantity);
        bookService.decreaseAvailableCopies(id, quantity);
        return ResponseEntity.ok().build();
    }

    /**
     * Internal API used by Loan Service to increase book copies
     */
    @PostMapping("/{id}/increase")
    @Operation(summary = "Increase available copies (internal API)")
    public ResponseEntity<Void> increaseAvailableCopies(@PathVariable Integer id, @RequestParam Integer quantity) {
        log.info("POST /api/books/{}/increase - Increasing {} copies", id, quantity);
        bookService.increaseAvailableCopies(id, quantity);
        return ResponseEntity.ok().build();
    }
}
