package org.example.model.event;

import org.example.model.entity.Book;

/**
 * Event fired when a new book is created in the library catalog.
 * Listeners can respond by sending notifications, logging, updating search indexes, etc.
 */
public class BookCreatedEvent extends DomainEvent {

    private final Book book;

    public BookCreatedEvent(Book book) {
        super("Book", book.getId(), "CREATED");
        this.book = book;
    }

    public Book getBook() {
        return book;
    }
}
